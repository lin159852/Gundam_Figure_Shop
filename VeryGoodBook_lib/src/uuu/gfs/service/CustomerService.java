package uuu.gfs.service;

import java.util.UUID;

import uuu.gfs.entity.Customer;
import uuu.gfs.entity.Customer.Status;
import uuu.gfs.exception.VGBDataInvalidException;
import uuu.gfs.exception.VGBException;

public class CustomerService {
	public static final int RESET_TOKEN_VALID_MINUTES = 30; //重設密碼連結的有效時間(分鐘)

	private CustomersDAO dao = new CustomersDAO();
	
	/**
	 * 
	 * @param id
	 * @param password
	 * @return
	 * @throws VGBException
	 * @throws VGBDataInvalidException
	 */
	//Login功能
	public Customer login(String id, String password) throws VGBException {
		Customer customer = dao.selectCustomerById(id);
		if(customer!=null && customer.getPassword().equals(password) && customer.getStatus()!=0) { //同時檢查帳號是否正確以及密碼是否正確
			return customer;
		}else 
			throw new VGBDataInvalidException("登入失敗, 帳號密碼不正確或不存在"); //為防範暴力破解帳號因此失敗訊息要帳號密碼兩個都寫
	}
	//新增客戶功能
	public void register(Customer c) throws VGBException {
		if(c==null)
			throw new IllegalArgumentException("註冊會員時，Customer物件不得為null");
		dao.insert(c);
	}
	//修改客戶功能
	public void modify(Customer c) throws VGBException {
		if(c==null)
			throw new IllegalArgumentException("修改會員時，Customer物件不得為null");
		dao.update(c);
	}
	//會員退會、會員暫停、會員啟用功能
	public Customer statusModify(Status status, String id) throws VGBException {
		if(status==null || id==null)
			throw new IllegalArgumentException("會員退會時，status或id不得為null");
		Customer c = new Customer();
		c.setStatus(status);
		int intStatus = c.getStatus();
		c = dao.statusChange(intStatus, id);
		return c;
	}
	//上傳大頭貼功能
	public Customer profilePhotoChange(String id, String profilePicture) throws VGBException {
		if(id==null)
			throw new IllegalArgumentException("變更大頭貼時，id不得為null");
		Customer customer = dao.updateProfilePhoto(id, profilePicture);
		if(customer!=null) {
			return customer;
		}else 
			throw new VGBDataInvalidException("變更大頭貼失敗");
	}
	//BAN黃牛功能
	public Customer banScalper(int status, int ban, int cancelStatus, int cancelBan, String id) throws VGBException {
		if(id==null)
			throw new IllegalArgumentException("BAN黃牛時，id不得為null");

		Customer c = new Customer();
		c = dao.banban(status, ban, cancelStatus, cancelBan, id);
		return c;
	}
	//忘記密碼: 申請重設密碼功能，驗證通過後產生token並回傳，供ForgotPasswordServlet寄送重設密碼信使用
	public String requestResetPassword(String account, String email) throws VGBException {
		if(account==null || email==null)
			throw new IllegalArgumentException("申請重設密碼時，account或email不得為null"); //程式寫錯才會發生，直接丟unchecked exception

		Customer customer = dao.selectCustomerById(account.trim()); //account可為id/email/手機號碼三擇一(SQL用OR查詢)
		//同時檢查帳號是否存在(customer!=null)、Email是否與該會員註冊的Email相符(不分大小寫)、會員是否已退會(status==0不可申請，比照login的規則)
		if(customer==null || customer.getEmail()==null
				|| !customer.getEmail().equalsIgnoreCase(email.trim()) || customer.getStatus()==0) {
			throw new VGBDataInvalidException("申請失敗, 帳號或Email不正確或不存在"); //為防範探測會員帳號因此失敗訊息要帳號Email兩個都寫(比照login功能的做法)
		}

		String token = UUID.randomUUID().toString().replace("-", ""); //產生UUID並去掉"-"成為32碼亂數token作為重設密碼憑證(UUID內部使用SecureRandom，無法被預測)
		dao.insertResetToken(token, customer.getId(), RESET_TOKEN_VALID_MINUTES); //寫入DB: 舊token作廢+新token生效，有效期30分鐘
		return token; //回傳token給Servlet，由Servlet呼叫MailService把含token的連結寄給會員
	}
	//忘記密碼: 檢查重設密碼連結(token)是否有效功能，ResetPasswordServlet的doGet()在顯示重設表單前先呼叫，避免使用者填完表單才發現連結失效
	public void verifyResetToken(String token) throws VGBException {
		if(token==null || token.trim().length()==0)
			throw new VGBDataInvalidException("重設密碼連結無效或已過期, 請重新申請"); //連結上沒帶token(例如直接輸入網址進入)

		String customerId = dao.selectCustomerIdByValidResetToken(token.trim()); //用token查會員id，同時檢查未使用且未過期
		if(customerId==null)
			throw new VGBDataInvalidException("重設密碼連結無效或已過期, 請重新申請"); //查無資料: token是假的、已用過、或超過30分鐘
	}
	//忘記密碼: 以有效連結(token)重設新密碼功能，成功後回傳該會員物件供成功頁顯示姓名
	public Customer resetPassword(String token, String newPassword) throws VGBException {
		if(token==null || newPassword==null)
			throw new IllegalArgumentException("重設密碼時，token或newPassword不得為null"); //程式寫錯才會發生，直接丟unchecked exception

		String customerId = dao.selectCustomerIdByValidResetToken(token.trim()); //送出表單時再查驗一次token，避免使用者停留在表單太久token已過期
		if(customerId==null)
			throw new VGBDataInvalidException("重設密碼連結無效或已過期, 請重新申請");

		dao.updatePasswordByResetToken(customerId, newPassword, token.trim()); //更新密碼並把token標記為已使用(同一連結不能重設第二次)
		return dao.selectCustomerById(customerId); //重新查詢會員最新資料回傳
	}
}
