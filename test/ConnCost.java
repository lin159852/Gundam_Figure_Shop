import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * 量測「每次查詢都新開一條連線」與「重複使用同一條連線(連線池的做法)」的成本差異。
 * 各執行 N 次相同的商品查詢，印出平均每次的耗時，以及 MySQL 與這支 Java 程式各用掉多少 CPU 時間。
 * 編譯: javac -d test/.work test/ConnCost.java
 * 執行: java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp test/.work:VeryGoodBook_lib/lib/mysql-connector-j-8.0.33.jar ConnCost $(pidof mysqld)
 * 只能在 Linux 上量 MySQL 的 CPU(讀 /proc)；沒有給 mysqld 行程編號時只量 Java 端。
 */
public class ConnCost {
	static final String URL = System.getenv().getOrDefault("DB_URL", "jdbc:mysql://localhost:3306/gfs"); //與 mysql_jdbc.properties 相同的連線網址
	static final String USER = System.getenv().getOrDefault("DB_USER", "root");    //資料庫帳號
	static final String PWD = System.getenv().getOrDefault("DB_PWD", "1234");      //資料庫密碼
	static final String SQL = "SELECT id, name, unit_price, stock, photo_url, category, description, release_date, discount FROM products"; //與商品列表頁相同的查詢
	static final int N = 1000;                                                    //每種做法各執行幾次
	static long mysqldPid = -1;                                                   //MySQL 伺服器的行程編號(-1 代表不量)

	static long mysqldCpuMs() throws Exception {                                  //讀取 MySQL 到目前為止用掉的 CPU 時間(毫秒)
		if (mysqldPid < 0) return 0;
		String s = new String(Files.readAllBytes(Paths.get("/proc/" + mysqldPid + "/stat")));
		String[] f = s.substring(s.lastIndexOf(')') + 2).split(" ");             //跳過行程名稱後切欄位
		return (Long.parseLong(f[11]) + Long.parseLong(f[12])) * 1000 / 100;     //utime + stime，單位是 1/100 秒，換算成毫秒
	}

	static long jvmCpuMs() {                                                      //這支 Java 程式到目前為止用掉的 CPU 時間(毫秒)
		return ((com.sun.management.OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean()).getProcessCpuTime() / 1_000_000;
	}

	static void query(Connection c) throws Exception {                            //執行一次商品查詢並讀完所有資料
		try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(SQL)) {
			while (rs.next()) { rs.getString("name"); }
		}
	}

	static void report(String label, long t0, long db0, long jvm0) throws Exception { //印出平均每次的耗時與 CPU 成本
		double wall = (System.nanoTime() - t0) / 1e6 / N;                         //平均每次經過的時間
		double db = (mysqldCpuMs() - db0) / (double) N, jvm = (jvmCpuMs() - jvm0) / (double) N; //平均每次 MySQL 與 Java 的 CPU 時間
		System.out.printf("%-12s 每次 %.2f ms，CPU：MySQL %.2f ms + Java %.2f ms = %.2f ms%n", label, wall, db, jvm, db + jvm);
	}

	public static void main(String[] args) throws Exception {
		if (args.length > 0) mysqldPid = Long.parseLong(args[0]);                 //第一個參數：mysqld 的行程編號
		for (int i = 0; i < 200; i++) {                                           //1. 暖機：讓 JVM 先把程式編譯最佳化
			try (Connection c = DriverManager.getConnection(URL, USER, PWD)) { query(c); }
		}
		long t0 = System.nanoTime(), db0 = mysqldCpuMs(), j0 = jvmCpuMs();        //2. 量測「每次新開連線」(目前網站的做法)
		for (int i = 0; i < N; i++) {
			try (Connection c = DriverManager.getConnection(URL, USER, PWD)) { query(c); } //每次都建立新連線、查詢、關閉
		}
		report("每次新開連線", t0, db0, j0);
		try (Connection c = DriverManager.getConnection(URL, USER, PWD)) {        //3. 量測「重複使用同一條連線」(連線池的做法)
			for (int i = 0; i < 200; i++) query(c);                              //   暖機
			t0 = System.nanoTime(); db0 = mysqldCpuMs(); j0 = jvmCpuMs();
			for (int i = 0; i < N; i++) query(c);                                //   同一條連線連續查詢
			report("重用同一條連線", t0, db0, j0);
		}
	}
}
