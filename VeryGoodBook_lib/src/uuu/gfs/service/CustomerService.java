package uuu.gfs.service;

import uuu.gfs.entity.Customer;
import uuu.gfs.entity.Customer.Status;
import uuu.gfs.exception.VGBDataInvalidException;
import uuu.gfs.exception.VGBException;

public class CustomerService {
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
}
