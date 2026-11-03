package uuu.gfs.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ResourceBundle;

import uuu.gfs.entity.Customer;
import uuu.gfs.entity.VIP;
import uuu.gfs.entity.Customer.Status;
import uuu.gfs.exception.VGBDataInvalidException;
import uuu.gfs.exception.VGBException;

class CustomersDAO {
	private static final String SELECT_CUSTOMER_BY_ID;
	private static final String INSERT_CUSTOMER;
	private static final String UPDATE_CUSTOMER;
	private static final String UPDATE_PROFILE_PHOTO;
	private static final String UPDATE_STATUS;
	private static final String BAN_STATUS;
	private static final String EVENT_SCHEDULER_ON;
	private static final String CANCEL_BAN_TIMER;
	private static final String EXPIRE_OLD_RESET_TOKENS;   //忘記密碼: 讓同一會員先前的token全部失效
	private static final String INSERT_RESET_TOKEN;        //忘記密碼: 新增一筆重設密碼憑證(token)
	private static final String SELECT_VALID_RESET_TOKEN;  //忘記密碼: 用token查出會員id(同時檢查未使用且未過期)
	private static final String UPDATE_PASSWORD_BY_TOKEN;  //忘記密碼: 更新會員密碼
	private static final String UPDATE_RESET_TOKEN_USED;   //忘記密碼: 將token標記為已使用

	static {
			ResourceBundle bundle = ResourceBundle.getBundle("uuu.gfs.service.mysql_jdbc");
			SELECT_CUSTOMER_BY_ID = bundle.getString("jdbc.select_customer_by_id"); //密碼在CustomerService中確認
			INSERT_CUSTOMER = bundle.getString("jdbc.insert_customer");
			UPDATE_CUSTOMER = bundle.getString("jdbc.update_customer");
			UPDATE_PROFILE_PHOTO = bundle.getString("jdbc.update_profile_photo");
			UPDATE_STATUS = bundle.getString("jdbc.update_status");
			BAN_STATUS = bundle.getString("jdbc.ban_status");
			EVENT_SCHEDULER_ON = bundle.getString("jdbc.event_scheduler_on");
			CANCEL_BAN_TIMER = bundle.getString("jdbc.cancel_ban_timer");
			EXPIRE_OLD_RESET_TOKENS = bundle.getString("jdbc.expire_old_reset_tokens");
			INSERT_RESET_TOKEN = bundle.getString("jdbc.insert_reset_token");
			SELECT_VALID_RESET_TOKEN = bundle.getString("jdbc.select_valid_reset_token");
			UPDATE_PASSWORD_BY_TOKEN = bundle.getString("jdbc.update_password_by_token");
			UPDATE_RESET_TOKEN_USED = bundle.getString("jdbc.update_reset_token_used");
	}
	
	Customer selectCustomerById(String id_email_phone) throws VGBException {
		
//		try {
//			Class.forName(DRIVER); //1. 改放在RDBConnection
			
			//2. 建立連線Connection
			try(
					Connection connection = RDBConnection.getConnection(); //建立連線的代入值改到RDBConnection中代入
					//System.out.printf("connection: %s\n", connection.getCatalog()); //顯示connection的資料庫名稱
					//3. 建立Statement指令物件，改用PreparedStatement以避免SQL Injection攻擊
					PreparedStatement pstmt = connection.prepareStatement(SELECT_CUSTOMER_BY_ID);
			) {
					//3.1 傳入?的值
					pstmt.setString(1, id_email_phone);
					pstmt.setString(2, id_email_phone);
					pstmt.setString(3, id_email_phone);
					try(
						//4. 執行SELECT指令
						ResultSet rs = pstmt.executeQuery();
					){
						Customer c = null;
						//5. 處理rs中得到的結果
						while(rs.next()) {
							int discount = rs.getInt("discount");
							if(discount>0) {
								c = new VIP();
								((VIP)c).setDiscount(discount);
							}else {
								c = new Customer();
							}
							
							c.setId(rs.getString("id"));
							c.setEmail(rs.getString("email"));
							c.setPhone(rs.getString("phone"));
							c.setPassword(rs.getString("password"));
							c.setName(rs.getString("name"));
							c.setGender(rs.getString("gender").charAt(0));
							c.setBirthday(rs.getString("birthday"));
							c.setAddress(rs.getString("address"));
							c.setSubscribed(rs.getBoolean("subscribed"));
							
							c.setStatus(rs.getInt("status"));
							c.setProfilePicture(rs.getString("profile_picture"));
							c.setBanned(rs.getInt("banned"));
							//System.out.println(c); //for testing
						}
						
						//6. close各物件，回傳c
						//rs.close();         //靠try-with-resources的自動finally子句關閉
						//pstmt.close();      //靠try-with-resources的自動finally子句關閉
						//connection.close(); //靠try-with-resources的自動finally子句關閉
						return c;
					 }
				} catch (SQLException e) {
				throw new VGBException("登入失敗, id或email或電話不正確", e);
			}
			
//		} catch (ClassNotFoundException e) {
//			System.err.println("無法載入JDBC Driver: " + DRIVER);
//			Logger.getLogger("").log(Level.SEVERE, "無法載入JDBC Driver", e);
//		}
			
	}
	
	
	
	void insert(Customer c) throws VGBException{
		try(
				//1. 載入JDBC   2. 建立連線
				Connection connection = RDBConnection.getConnection();
				//3. 建立Statement指令物件，改用PreparedStatement以避免SQL Injection攻擊
				PreparedStatement pstmt = connection.prepareStatement(INSERT_CUSTOMER);
		) {
				//3.1 傳入?的值
				pstmt.setString(1, c.getId());
				pstmt.setString(2, c.getEmail());
				pstmt.setString(3, c.getPhone());
				pstmt.setString(4, c.getPassword());
				pstmt.setString(5, c.getName());
				pstmt.setString(6, String.valueOf(c.getGender()));
				pstmt.setString(7, String.valueOf(c.getBirthday()));
				
				pstmt.setString(8, c.getAddress());
				pstmt.setBoolean(9, c.isSubscribed());
				
				//4. 執行INSERT指令
				pstmt.executeUpdate();
			} catch (SQLIntegrityConstraintViolationException e) {
				if (e.getMessage().lastIndexOf("PRIMARY")>0) {
					throw new VGBDataInvalidException("身份證號已重複或為空值", e);
				} else if (e.getMessage().lastIndexOf("email_UNIQUE")>0) {
					throw new VGBDataInvalidException("Email已重複或為空值", e);
				} else if (e.getMessage().lastIndexOf("phone_UNIQUE")>0) {
					throw new VGBDataInvalidException("手機號碼已重複或為空值", e);
				} else
					throw new VGBException("新增客戶失敗", e);
			} catch (SQLException e) {
				throw new VGBException("新增客戶失敗", e);
			}
	}
	
	
	
	void update(Customer c) throws VGBException {
		try(
				//1. 載入JDBC   2. 建立連線
				Connection connection = RDBConnection.getConnection();
				//3. 建立Statement指令物件，改用PreparedStatement以避免SQL Injection攻擊
				PreparedStatement pstmt = connection.prepareStatement(UPDATE_CUSTOMER);
		) {
				//3.1 傳入?的值
				pstmt.setString(9, c.getId());
				pstmt.setString(1, c.getEmail());
				pstmt.setString(2, c.getPhone());
				pstmt.setString(3, c.getPassword());
				pstmt.setString(4, c.getName());
				pstmt.setString(5, String.valueOf(c.getGender()));
				pstmt.setString(6, String.valueOf(c.getBirthday()));
				
				pstmt.setString(7, c.getAddress());
				pstmt.setBoolean(8, c.isSubscribed());
				
				//4. 執行UPDATE指令
				pstmt.executeUpdate();
			} catch (SQLIntegrityConstraintViolationException e) {
				if (e.getMessage().lastIndexOf("email_UNIQUE")>0) {
					throw new VGBDataInvalidException("修改客戶失敗，Email不得與其他會員重複:" + e.getErrorCode());
				} else if (e.getMessage().lastIndexOf("phone_UNIQUE")>0) {
					throw new VGBDataInvalidException("修改客戶失敗，手機號碼不得與其他會員重複:" + e.getErrorCode());
				} else
					throw new VGBException("修改客戶失敗", e);
			} catch (SQLException e) {
				throw new VGBException("修改客戶失敗", e);
			}
	}
	
	
	
	Customer statusChange(int status, String id) throws VGBException {
		try(
				//1. 載入JDBC   2. 建立連線
				Connection connection = RDBConnection.getConnection();
				//3. 建立Statement指令物件，改用PreparedStatement以避免SQL Injection攻擊
				PreparedStatement pstmt1 = connection.prepareStatement(UPDATE_STATUS);         //更新會籍狀態
				PreparedStatement pstmt2 = connection.prepareStatement(SELECT_CUSTOMER_BY_ID); //更新session
		) {
				//3.1 傳入?的值至pstmt1
				pstmt1.setInt(1, status);
				pstmt1.setString(2, id);
				
				//4.1 執行UPDATE指令
				pstmt1.executeUpdate();
				
				//3.2 傳入?的值至pstmt2
				pstmt2.setString(1, id);
				pstmt2.setString(2, id);
				pstmt2.setString(3, id);
				
				//4.2 執行SELECT指令
				try(ResultSet rs = pstmt2.executeQuery();){
						Customer c = new Customer();
						//5. 處理rs中得到的結果
						while(rs.next()) {
							int discount = rs.getInt("discount");
							if(discount>0) {
								c = new VIP();
								((VIP)c).setDiscount(discount);
							}else {
								c = new Customer();
							}
							
							c.setId(rs.getString("id"));
							c.setEmail(rs.getString("email"));
							c.setPhone(rs.getString("phone"));
							c.setPassword(rs.getString("password"));
							c.setName(rs.getString("name"));
							c.setGender(rs.getString("gender").charAt(0));
							c.setBirthday(rs.getString("birthday"));
							c.setAddress(rs.getString("address"));
							c.setSubscribed(rs.getBoolean("subscribed"));
							
							c.setStatus(rs.getInt("status"));
							c.setProfilePicture(rs.getString("profile_picture"));
							c.setBanned(rs.getInt("banned"));
							//System.out.println(c); //for testing
						}
						return c;
					 }
				
			} catch (SQLException e) {
				throw new VGBException("會員狀態變更失敗", e);
			}
	}



	Customer updateProfilePhoto(String id, String profilePicture) throws VGBException {
		try(
				//1. 載入JDBC   2. 建立連線
				Connection connection = RDBConnection.getConnection();
				//3. 建立Statement指令物件，改用PreparedStatement以避免SQL Injection攻擊
				PreparedStatement pstmt1 = connection.prepareStatement(UPDATE_PROFILE_PHOTO);  //更新大頭貼位址為最新狀態
				PreparedStatement pstmt2 = connection.prepareStatement(SELECT_CUSTOMER_BY_ID); //更新session
		) {
				//3.1 傳入?的值至pstmt1
				pstmt1.setString(1, profilePicture);
				pstmt1.setString(2, id);
				
				//4.1 執行UPDATE指令
				pstmt1.executeUpdate();
				
				//3.2 傳入?的值至pstmt2
				pstmt2.setString(1, id);
				pstmt2.setString(2, id);
				pstmt2.setString(3, id);
				
				//4.2 執行SELECT指令
				try(ResultSet rs = pstmt2.executeQuery();){
						Customer c = new Customer();
						//5. 處理rs中得到的結果
						while(rs.next()) {
							int discount = rs.getInt("discount");
							if(discount>0) {
								c = new VIP();
								((VIP)c).setDiscount(discount);
							}else {
								c = new Customer();
							}
							
							c.setId(rs.getString("id"));
							c.setEmail(rs.getString("email"));
							c.setPhone(rs.getString("phone"));
							c.setPassword(rs.getString("password"));
							c.setName(rs.getString("name"));
							c.setGender(rs.getString("gender").charAt(0));
							c.setBirthday(rs.getString("birthday"));
							c.setAddress(rs.getString("address"));
							c.setSubscribed(rs.getBoolean("subscribed"));
							
							c.setStatus(rs.getInt("status"));
							c.setProfilePicture(rs.getString("profile_picture"));
							c.setBanned(rs.getInt("banned"));
							//System.out.println(c); //for testing
						}
						return c;
					 }
				
			} catch (SQLException e) {
				throw new VGBException("大頭貼上傳失敗", e);
			}
	}
	
	
	
	Customer banban(int status, int ban, int cancelStatus, int cancelBan, String id) throws VGBException {
		try(
				//1. 載入JDBC   2. 建立連線
				Connection connection = RDBConnection.getConnection();
				//3. 建立Statement指令物件，改用PreparedStatement以避免SQL Injection攻擊
				PreparedStatement pstmt1 = connection.prepareStatement(BAN_STATUS);            //先變更status和啟動banned
				PreparedStatement pstmt2 = connection.prepareStatement(EVENT_SCHEDULER_ON);    //確保事件排程器處在ON狀態
				PreparedStatement pstmt3 = connection.prepareStatement(CANCEL_BAN_TIMER);      //設定解BAN時間
				PreparedStatement pstmt4 = connection.prepareStatement(SELECT_CUSTOMER_BY_ID); //更新session
		) {
				//3.1 傳入?的值至pstmt1
				pstmt1.setInt(1, status);
				pstmt1.setInt(2, ban);
				pstmt1.setString(3, id);
				
				//4.1 執行UPDATE指令
				pstmt1.executeUpdate();
				
				//4.2 無?輸入項, 直接執行UPDATE指令
				pstmt2.executeUpdate();
				
				//3.3 傳入?的值至pstmt3
				int second = 50; //在此設定BAN的時間
				pstmt3.setInt(1, second);
				pstmt3.setInt(2, cancelStatus);
				pstmt3.setInt(3, cancelBan);
				pstmt3.setString(4, id);
				
				//4.3 執行UPDATE指令
				pstmt3.executeUpdate();
				
				//3.4 傳入?的值至pstmt4
				pstmt4.setString(1, id);
				pstmt4.setString(2, id);
				pstmt4.setString(3, id);
				
				//4.4 執行SELECT指令
				try(ResultSet rs = pstmt4.executeQuery();){
						Customer c = new Customer();
						//5.4 處理rs中得到的結果
						while(rs.next()) {
							int discount = rs.getInt("discount");
							if(discount>0) {
								c = new VIP();
								((VIP)c).setDiscount(discount);
							}else {
								c = new Customer();
							}
							
							c.setId(rs.getString("id"));
							c.setEmail(rs.getString("email"));
							c.setPhone(rs.getString("phone"));
							c.setPassword(rs.getString("password"));
							c.setName(rs.getString("name"));
							c.setGender(rs.getString("gender").charAt(0));
							c.setBirthday(rs.getString("birthday"));
							c.setAddress(rs.getString("address"));
							c.setSubscribed(rs.getBoolean("subscribed"));
							
							c.setStatus(rs.getInt("status"));
							c.setProfilePicture(rs.getString("profile_picture"));
							c.setBanned(rs.getInt("banned"));
							//System.out.println(c); //for testing
						}
						return c;
					 }
				
			} catch (SQLException e) {
				throw new VGBException("會員狀態變更失敗", e);
			}
	}



	//忘記密碼功能: 將會員這次申請的token寫入password_reset_tokens資料表，由CustomerService.requestResetPassword()呼叫
	void insertResetToken(String token, String customerId, int validMinutes) throws VGBException {
		try(
				//1. 載入JDBC   2. 建立連線
				Connection connection = RDBConnection.getConnection();
				//3. 建立Statement指令物件，改用PreparedStatement以避免SQL Injection攻擊
				PreparedStatement pstmt1 = connection.prepareStatement(EXPIRE_OLD_RESET_TOKENS); //讓同一會員先前申請的token全部失效，確保一個會員同時只有最新的連結有效
				PreparedStatement pstmt2 = connection.prepareStatement(INSERT_RESET_TOKEN);      //新增這次申請的token
		) {
				//3.1 傳入?的值至pstmt1
				pstmt1.setString(1, customerId); //第1個?: 會員id，這位會員先前申請的token都要失效

				//4.1 執行UPDATE指令，把該會員舊的token全部標記為used=1
				pstmt1.executeUpdate();

				//3.2 傳入?的值至pstmt2
				pstmt2.setString(1, token);      //第1個?: 32碼亂數token(由CustomerService產生)
				pstmt2.setString(2, customerId); //第2個?: 申請重設密碼的會員id
				pstmt2.setInt(3, validMinutes);  //第3個?: 有效分鐘數，由資料庫以DATE_ADD(NOW(), INTERVAL ? MINUTE)算出到期時間expires_at

				//4.2 執行INSERT指令，寫入這筆新的重設密碼憑證
				pstmt2.executeUpdate();
			} catch (SQLException e) {
				throw new VGBException("新增重設密碼憑證失敗", e); //包成自訂的checked exception往上丟給Service層處理
			}
	}



	//忘記密碼功能: 用token查出會員id，SQL的WHERE同時過濾used=0(未使用)且expires_at>NOW()(未過期)，查無資料回傳null代表連結無效
	String selectCustomerIdByValidResetToken(String token) throws VGBException {
		try(
				//1. 載入JDBC   2. 建立連線
				Connection connection = RDBConnection.getConnection();
				//3. 建立Statement指令物件，改用PreparedStatement以避免SQL Injection攻擊
				PreparedStatement pstmt = connection.prepareStatement(SELECT_VALID_RESET_TOKEN); //查詢未使用且未過期的token
		) {
				//3.1 傳入?的值
				pstmt.setString(1, token); //第1個?: 使用者從信中連結帶來的token
				try(
					//4. 執行SELECT指令
					ResultSet rs = pstmt.executeQuery();
				){
					String customerId = null; //預設null，代表token無效或已過期
					//5. 處理rs中得到的結果(token是主鍵，最多只會有一筆)
					while(rs.next()) {
						customerId = rs.getString("customer_id"); //取出這個token所屬的會員id
					}
					//6. close各物件靠try-with-resources的自動finally子句關閉，回傳會員id(查無資料則為null)
					return customerId;
				}
			} catch (SQLException e) {
				throw new VGBException("查詢重設密碼憑證失敗", e); //包成自訂的checked exception往上丟給Service層處理
			}
	}



	//忘記密碼功能: 更新會員新密碼並讓token作廢(一個連結只能重設一次)，由CustomerService.resetPassword()呼叫
	void updatePasswordByResetToken(String customerId, String newPassword, String token) throws VGBException {
		try(
				//1. 載入JDBC   2. 建立連線
				Connection connection = RDBConnection.getConnection();
				//3. 建立Statement指令物件，改用PreparedStatement以避免SQL Injection攻擊
				PreparedStatement pstmt1 = connection.prepareStatement(UPDATE_PASSWORD_BY_TOKEN); //更新會員密碼
				PreparedStatement pstmt2 = connection.prepareStatement(UPDATE_RESET_TOKEN_USED);  //將token標記為已使用
		) {
				//3.1 傳入?的值至pstmt1
				pstmt1.setString(1, newPassword); //第1個?: 使用者輸入的新密碼
				pstmt1.setString(2, customerId);  //第2個?: 會員id(由selectCustomerIdByValidResetToken()以token查出，不信任使用者輸入)

				//4.1 執行UPDATE指令，把customers資料表的密碼改成新密碼
				pstmt1.executeUpdate();

				//3.2 傳入?的值至pstmt2
				pstmt2.setString(1, token); //第1個?: 這次使用的token

				//4.2 執行UPDATE指令，把token標記為used=1，之後同一連結再點就會被selectCustomerIdByValidResetToken()判定無效
				pstmt2.executeUpdate();
			} catch (SQLException e) {
				throw new VGBException("重設密碼失敗", e); //包成自訂的checked exception往上丟給Service層處理
			}
	}



}
