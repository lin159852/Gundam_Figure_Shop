package uuu.gfs.service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.sql.DataSource;

import uuu.gfs.exception.VGBException;

public class RDBConnection {
	private static final String DRIVER;  //"com.mysql.cj.jdbc.Driver"; //MySQL 8.0.x
	private static final String URL;     //"jdbc:mysql://localhost:3306/targetDB";
	private static final String USER_ID; //"root";
	private static final String PWD;     //"1234";
	private static final DataSource POOL; //連線池: 預先建立一批資料庫連線重複使用，避免每次查詢都重新連線(重新連線要做TCP連線+TLS加密握手+帳密驗證，成本是查詢本身的40倍以上)

	static {
		// From properties file
		ResourceBundle bundle = ResourceBundle.getBundle("uuu.gfs.service.mysql_jdbc");
		DRIVER = bundle.getString("jdbc.driver");
		URL = bundle.getString("jdbc.url");
		USER_ID = bundle.getString("jdbc.userid");
		PWD = bundle.getString("jdbc.pwd");
		// For test
//		System.out.printf("DRIVER : %s\n", DRIVER);
//		System.out.printf("URL : %s\n", URL);
//		System.out.printf("USER_ID : %s\n", USER_ID);
//		System.out.printf("PWD : %s\n", PWD);

		//建立連線池(此時還不會真的連線，第一次getConnection()時才會建立initialSize條連線)
		DataSource pool = null;
		try {
			pool = TomcatPool.create(bundle, DRIVER, URL, USER_ID, PWD); //使用Tomcat內建的DBCP2連線池(tomcat-dbcp.jar)，不需要另外加jar
		} catch (LinkageError e) { //找不到連線池元件的class: 例如在Eclipse直接執行main方法的測試程式時，classpath可能沒有tomcat-juli.jar
			Logger.getLogger(RDBConnection.class.getName()).log(Level.WARNING,
					"找不到Tomcat連線池元件(" + e + ")，改用每次新建連線(只適合單機測試，不適合正式環境)");
		}
		POOL = pool; //null代表沒有連線池，getConnection()會改用原本的做法
	}

	public static Connection getConnection() throws VGBException{
		try {
			//1. 有連線池: 從池子借一條連線，DAO用完close()時會自動還回池子(不是真的關閉)
			if(POOL!=null) {
				return POOL.getConnection(); //池子裡的連線都在使用中時，會排隊等待(最多等jdbc.pool.maxWait毫秒)，不會像以前一樣直接因為Too many connections失敗
			}
			//2. 沒有連線池: 原本的做法，載入JDBC Driver後建立一條新連線
			Class.forName(DRIVER);
			Connection connection = DriverManager.getConnection(URL, USER_ID, PWD);
			return connection;
		} catch (SQLException e) {
			throw new VGBException("建立連線失敗", e);
		} catch (ClassNotFoundException e) {
			throw new VGBException("無法載入JDBC Driver", e);
		}
	}

	//是否正在使用連線池(測試程式用來確認目前的模式)
	public static boolean isPooled() {
		return POOL!=null;
	}

	//網站關閉時呼叫(由web專案的DBConnectionPoolListener呼叫)：關閉池子裡所有連線與背景執行緒，避免Tomcat重新部署時資源外洩
	public static void closePool() {
		if(POOL!=null) {
			TomcatPool.close(POOL);
		}
	}

	//用到Tomcat連線池class的程式碼獨立成內部類別：內部類別要等第一次用到時才會載入，
	//所以找不到class時丟出的錯誤會發生在上面static區塊的try裡面，才能被catch接住改用原本的做法
	private static class TomcatPool {
		@SuppressWarnings("deprecation") //setMaxWaitMillis在較新的Tomcat被標為過時(deprecated)，但仍可正常使用，理由見下方setMaxWaitMillis那一行
		static DataSource create(ResourceBundle bundle, String driver, String url, String user, String pwd) {
			org.apache.tomcat.dbcp.dbcp2.BasicDataSource ds = new org.apache.tomcat.dbcp.dbcp2.BasicDataSource(); //Tomcat內建的DBCP2連線池
			ds.setDriverClassName(driver);                                         //JDBC Driver，與原本相同
			ds.setDriverClassLoader(RDBConnection.class.getClassLoader());         //用網站自己的classloader載入Driver(MySQL的jar放在WEB-INF/lib，Tomcat的classloader看不到)
			ds.setUrl(url);                                                        //連線網址，與原本相同
			ds.setUsername(user);                                                  //資料庫帳號，與原本相同
			ds.setPassword(pwd);                                                   //資料庫密碼，與原本相同
			int maxTotal = intValue(bundle, "jdbc.pool.maxActive", 50);            //最多同時借出幾條連線(要比MySQL的max_connections=151小，留空間給其他程式)
			int initialSize = intValue(bundle, "jdbc.pool.initialSize", 10);       //一開始先建立幾條連線
			ds.setMaxTotal(maxTotal);
			ds.setInitialSize(initialSize);
			ds.setMinIdle(initialSize);                                            //閒置時至少保留幾條連線，尖峰來時不用重新建立
			ds.setMaxIdle(maxTotal);                                               //閒置時最多保留幾條連線
			ds.setMaxWaitMillis(intValue(bundle, "jdbc.pool.maxWait", 10000));    //連線都被借走時最多等幾毫秒，逾時才丟出錯誤
			//用setMaxWaitMillis而不用setMaxWait(Duration)：Duration版要Tomcat 9.0.53以上才有，比較舊的Tomcat 9在Eclipse會編譯失敗；millis版每一版Tomcat 9都有
			ds.setTestOnBorrow(true);                                              //借出前先檢查連線還能不能用(例如MySQL重開過、連線閒置太久被切斷)；沒設定檢查用SQL時會用JDBC的isValid()，對MySQL就是送一個ping
			ds.setDefaultAutoCommit(true);                                         //連線借出時的預設狀態: 自動commit
			ds.setRollbackOnReturn(true);                                          //歸還時若還有沒commit的交易就rollback(跟以前直接關閉連線一樣，未完成的交易不會被存進資料庫)
			ds.setAutoCommitOnReturn(true);                                        //歸還時把autoCommit改回true(例如交易中途出錯沒還原時，下一個人不會拿到交易模式的連線)
			return ds;
		}

		static void close(DataSource ds) {
			try {
				((org.apache.tomcat.dbcp.dbcp2.BasicDataSource) ds).close();      //關閉所有閒置連線，之後歸還的連線也會直接關閉
			} catch (SQLException e) {
				Logger.getLogger(RDBConnection.class.getName()).log(Level.WARNING, "關閉連線池失敗", e);
			}
		}

		//從mysql_jdbc.properties讀取整數設定，沒有設定就用預設值
		private static int intValue(ResourceBundle bundle, String key, int defaultValue) {
			return bundle.containsKey(key) ? Integer.parseInt(bundle.getString(key).trim()) : defaultValue;
		}
	}

}
