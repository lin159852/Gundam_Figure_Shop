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
	
	
	
}
