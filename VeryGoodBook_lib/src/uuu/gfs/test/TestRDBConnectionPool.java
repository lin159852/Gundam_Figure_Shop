package uuu.gfs.test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import uuu.gfs.service.ProductService;
import uuu.gfs.service.RDBConnection;

/**
 * 資料庫連線池的回歸測試(需要連上gfs資料庫才能執行)
 * 在Eclipse執行時，若classpath沒有Tomcat的連線池元件，RDBConnection會改用每次新建連線，
 * 這時只會執行不需要連線池的測試(第4項)，其餘標示為略過。
 * 預期結果: 最後一行印出 RESULT: ... fail=0
 */
public class TestRDBConnectionPool {
	static int pass = 0, fail = 0, skip = 0;                                      //通過、失敗、略過的測試數量

	static void check(boolean ok, String name) {                                  //記錄並印出一項測試結果
		if (ok) { pass++; System.out.println("PASS " + name); }
		else { fail++; System.out.println("FAIL " + name); }
	}

	static long status(String name) throws Exception {                            //查詢MySQL的狀態計數器(例如Connections=累計建立過的連線數)
		try (Connection c = RDBConnection.getConnection(); Statement st = c.createStatement();
				ResultSet rs = st.executeQuery("SHOW GLOBAL STATUS LIKE '" + name + "'")) {
			rs.next();
			return rs.getLong(2);                                                 //第2欄是數值
		}
	}

	public static void main(String[] args) throws Exception {
		boolean pooled = RDBConnection.isPooled();                                //目前是否使用連線池
		System.out.println("目前模式: " + (pooled ? "連線池" : "每次新建連線(找不到Tomcat連線池元件)"));

		// 1. 連線重用: 借出再歸還200次，MySQL實際建立的新連線應該很少(最多就是池子裡的那幾條)
		if (pooled) {
			long before = status("Connections");                                  //測試前MySQL累計建立過的連線數
			for (int i = 0; i < 200; i++) {
				try (Connection c = RDBConnection.getConnection()) { c.isValid(1); } //借出、使用、歸還
			}
			long created = status("Connections") - before;                        //這段期間實際新建的連線數
			check(created <= 15, "1. 借還200次只新建了 " + created + " 條連線(沒有連線池時會是200條)");
		} else { skip++; System.out.println("SKIP 1. 連線重用(沒有連線池)"); }

		// 2. 狀態自動還原: 把一條連線的autoCommit改成false後歸還，之後借出的連線都應該是autoCommit=true
		if (pooled) {
			try (Connection c = RDBConnection.getConnection()) { c.setAutoCommit(false); c.commit(); } //模擬交易做完卻忘了改回autoCommit
			boolean allTrue = true;
			for (int i = 0; i < 20; i++) {                                        //池子裡連線不多，連續借20次一定會拿到剛才那條
				try (Connection c = RDBConnection.getConnection()) { allTrue &= c.getAutoCommit(); }
			}
			check(allTrue, "2. 連線借出時autoCommit都已自動還原為true");
		} else { skip++; System.out.println("SKIP 2. 狀態自動還原(沒有連線池)"); }

		// 3. 沒commit的交易在歸還時會rollback: 改了庫存卻沒commit就歸還，庫存應該維持原值
		if (pooled) {
			long stock;
			try (Connection c = RDBConnection.getConnection(); Statement st = c.createStatement();
					ResultSet rs = st.executeQuery("SELECT stock FROM products WHERE id=1")) {
				rs.next(); stock = rs.getLong(1);                                 //測試前的庫存
			}
			try (Connection c = RDBConnection.getConnection(); Statement st = c.createStatement()) {
				c.setAutoCommit(false);                                           //開始交易
				st.executeUpdate("UPDATE products SET stock=stock+1 WHERE id=1"); //改了資料
			}                                                                     //沒有commit就歸還(close)
			long after;
			try (Connection c = RDBConnection.getConnection(); Statement st = c.createStatement();
					ResultSet rs = st.executeQuery("SELECT stock FROM products WHERE id=1")) {
				rs.next(); after = rs.getLong(1);                                 //歸還後再查一次
			}
			check(after == stock, "3. 沒有commit的修改在歸還時已rollback(庫存 " + stock + " → " + after + ")");
		} else { skip++; System.out.println("SKIP 3. 歸還時rollback(沒有連線池)"); }

		// 4. 併發: 100個執行緒同時各查詢20次商品列表，不應出現任何錯誤
		AtomicInteger errors = new AtomicInteger();                               //多執行緒共用的錯誤計數
		ExecutorService pool = Executors.newFixedThreadPool(100);                 //100個執行緒同時執行
		for (int t = 0; t < 100; t++) {
			pool.submit(() -> {
				ProductService service = new ProductService();
				for (int i = 0; i < 20; i++) {
					try { service.getAllProducts(); } catch (Exception e) { errors.incrementAndGet(); } //查詢失敗就計數
				}
			});
		}
		pool.shutdown();                                                          //不再接受新工作
		pool.awaitTermination(2, TimeUnit.MINUTES);                               //等全部做完
		check(errors.get() == 0, "4. 100個執行緒同時查詢2,000次，錯誤 " + errors.get() + " 次");
		if (pooled) {
			long connected = status("Threads_connected");                         //目前MySQL上的連線數
			check(connected <= 55, "5. 併發後MySQL連線數 " + connected + " 條，沒有超過連線池上限50(+監控用連線)");
		} else { skip++; System.out.println("SKIP 5. 連線數上限(沒有連線池)"); }

		RDBConnection.closePool();                                                //關閉連線池，程式才能正常結束
		System.out.println("==========");
		System.out.println("RESULT: pass=" + pass + " fail=" + fail + " skip=" + skip);
		if (fail > 0) System.exit(1);                                             //有失敗時以非0結束碼離開
	}
}
