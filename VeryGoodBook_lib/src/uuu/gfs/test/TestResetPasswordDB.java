package uuu.gfs.test;

import uuu.gfs.entity.Customer;
import uuu.gfs.exception.VGBDataInvalidException;
import uuu.gfs.service.CustomerService;

/**
 * 忘記密碼功能的資料庫整合測試(需要連上gfs資料庫才能執行)
 * 執行前置條件:
 *   1. 已匯入dumps/Dump20250116/gfs_customers.sql(測試帳號A123456789來自這裡)
 *   2. 已執行sql/ALTER_customers_add_profile_picture_banned.sql(補上dump缺的兩個欄位)
 *   3. 已執行sql/CREATE_password_reset_tokens.sql(建立token資料表)
 * 測試資料: A123456789 / test123@gmail.com (密碼原為12345;Lkj，測試後會被改成newPwd999)
 * 預期結果: 最後一行印出 RESULT: pass=12 fail=0
 */
public class TestResetPasswordDB {
	public static void main(String[] args) throws Exception {
		CustomerService cs = new CustomerService();    //被測試的商業邏輯物件
		String account = "A123456789";                 //測試用會員id(來自dump)
		String email = "test123@gmail.com";            //該會員註冊的email(來自dump)
		int pass = 0, fail = 0;                        //通過/失敗的測試數量統計

		// 1. Email與帳號不符 → 應被拒絕(防止拿別人帳號+自己email把重設信寄到自己信箱)
		try {
			cs.requestResetPassword(account, "wrong@example.com");
			System.out.println("FAIL 1: 錯誤Email竟然通過驗證"); fail++;      //沒丟例外代表驗證有漏洞
		} catch (VGBDataInvalidException e) {
			System.out.println("PASS 1: 錯誤Email被拒絕 -> " + e.getMessage()); pass++; //正確: 要被拒絕
		}

		// 2. 不存在的帳號 → 應被拒絕
		try {
			cs.requestResetPassword("Z999999999", email);
			System.out.println("FAIL 2: 不存在帳號竟然通過驗證"); fail++;
		} catch (VGBDataInvalidException e) {
			System.out.println("PASS 2: 不存在帳號被拒絕"); pass++;
		}

		// 3. 正確帳號+Email → 產生token並寫入DB
		String token1 = cs.requestResetPassword(account, email);
		if (token1 != null && token1.length() == 32) { //UUID去掉"-"後固定是32碼
			System.out.println("PASS 3: 產生32碼token = " + token1); pass++;
		} else {
			System.out.println("FAIL 3: token異常 = " + token1); fail++;
		}

		// 4. token檢查 → 剛產生的token應為有效(verifyResetToken無效時會丟例外)
		cs.verifyResetToken(token1);
		System.out.println("PASS 4: token查驗有效"); pass++;

		// 5. 重新申請 → 舊token應自動失效(insertResetToken會先把同會員舊token標記為used=1)
		String token2 = cs.requestResetPassword(account, email);
		try {
			cs.verifyResetToken(token1); //再查舊的token1
			System.out.println("FAIL 5: 重新申請後舊token仍有效"); fail++;
		} catch (VGBDataInvalidException e) {
			System.out.println("PASS 5: 重新申請後舊token已失效"); pass++;
		}

		// 6. 以email當帳號申請 → 也應可用(selectCustomerById的SQL支援id/email/手機三擇一)
		//此次申請也會讓上面的token2作廢，後續測試改用這裡拿到的token3
		String token3 = cs.requestResetPassword(email, email);
		System.out.println("PASS 6: 以email當帳號申請成功, token = " + token3); pass++;

		// 7. 用有效token重設密碼 → 回傳的會員物件密碼應為新密碼
		Customer c = cs.resetPassword(token3, "newPwd999");
		if (c != null && "newPwd999".equals(c.getPassword())) {
			System.out.println("PASS 7: 重設密碼成功, 會員 = " + c.getName()); pass++;
		} else {
			System.out.println("FAIL 7: 重設後查回的密碼不正確"); fail++;
		}

		// 8. 新密碼可登入(走原本的login商業邏輯驗證)
		Customer l = cs.login(account, "newPwd999");
		System.out.println("PASS 8: 新密碼登入成功: " + l.getName()); pass++;

		// 9. 舊密碼不可登入(密碼真的被換掉了)
		try {
			cs.login(account, "12345;Lkj"); //dump中的原始密碼
			System.out.println("FAIL 9: 舊密碼仍可登入"); fail++;
		} catch (VGBDataInvalidException e) {
			System.out.println("PASS 9: 舊密碼已失效"); pass++;
		}

		// 10. 已使用的token不可重複使用(resetPassword成功後token被標記為used=1)
		try {
			cs.verifyResetToken(token3);
			System.out.println("FAIL 10: 已使用token仍有效"); fail++;
		} catch (VGBDataInvalidException e) {
			System.out.println("PASS 10: 已使用token不可重複使用"); pass++;
		}

		// 11. 亂猜的token → 無效(32碼亂數實際上猜不到，這裡驗證查無資料的處理)
		try {
			cs.verifyResetToken("deadbeefdeadbeefdeadbeefdeadbeef");
			System.out.println("FAIL 11: 亂猜token竟然有效"); fail++;
		} catch (VGBDataInvalidException e) {
			System.out.println("PASS 11: 亂猜token被拒絕"); pass++;
		}

		// 12. 過期token → 無效(直接用JDBC把expires_at改成1小時前模擬超過30分鐘，不必真的等30分鐘)
		String token4 = cs.requestResetPassword(account, "test123@gmail.com".toUpperCase()); //順便驗證Email比對不分大小寫
		try (java.sql.Connection conn = java.sql.DriverManager.getConnection("jdbc:mysql://localhost:3306/gfs", "root", "1234"); //連線資訊同mysql_jdbc.properties
			 java.sql.PreparedStatement ps = conn.prepareStatement("UPDATE password_reset_tokens SET expires_at = NOW() - INTERVAL 1 HOUR WHERE token=?")) {
			ps.setString(1, token4);  //把剛申請的token4改成1小時前就過期
			ps.executeUpdate();
		}
		try {
			cs.verifyResetToken(token4);
			System.out.println("FAIL 12: 過期token仍有效"); fail++;
		} catch (VGBDataInvalidException e) {
			System.out.println("PASS 12: 過期token被拒絕（Email大小寫不同也可申請）"); pass++;
		}

		//輸出總結果: 12項全過代表忘記密碼功能的資料庫層運作正常
		System.out.println("==========");
		System.out.println("RESULT: pass=" + pass + " fail=" + fail);
		if (fail > 0) System.exit(1); //有失敗時以非0結束碼離開，方便指令稿判斷
	}
}
