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
	//忘記密碼: 申請重設密碼功能，驗證通過後產生token並回傳，供寄送重設密碼信使用
	public String requestResetPassword(String account, String email) throws VGBException {
		if(account==null || email==null)
			throw new IllegalArgumentException("申請重設密碼時，account或email不得為null");

		Customer customer = dao.selectCustomerById(account.trim());
		//同時檢查帳號是否存在、Email是否相符、會員是否已退會
		if(customer==null || customer.getEmail()==null
				|| !customer.getEmail().equalsIgnoreCase(email.trim()) || customer.getStatus()==0) {
			throw new VGBDataInvalidException("申請失敗, 帳號或Email不正確或不存在"); //為防範探測會員帳號因此失敗訊息要帳號Email兩個都寫
		}

		String token = UUID.randomUUID().toString().replace("-", ""); //產生32碼亂數token作為重設密碼憑證
		dao.insertResetToken(token, customer.getId(), RESET_TOKEN_VALID_MINUTES);
		return token;
	}
	//忘記密碼: 檢查重設密碼連結(token)是否有效功能
	public void verifyResetToken(String token) throws VGBException {
		if(token==null || token.trim().length()==0)
			throw new VGBDataInvalidException("重設密碼連結無效或已過期, 請重新申請");

		String customerId = dao.selectCustomerIdByValidResetToken(token.trim());
		if(customerId==null)
			throw new VGBDataInvalidException("重設密碼連結無效或已過期, 請重新申請");
	}
	//忘記密碼: 以有效連結(token)重設新密碼功能
	public Customer resetPassword(String token, String newPassword) throws VGBException {
		if(token==null || newPassword==null)
			throw new IllegalArgumentException("重設密碼時，token或newPassword不得為null");

		String customerId = dao.selectCustomerIdByValidResetToken(token.trim());
		if(customerId==null)
			throw new VGBDataInvalidException("重設密碼連結無效或已過期, 請重新申請");

		dao.updatePasswordByResetToken(customerId, newPassword, token.trim());
		return dao.selectCustomerById(customerId);
	}
}
