package uuu.gfs.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import uuu.gfs.entity.Customer;
import uuu.gfs.entity.Order;
import uuu.gfs.exception.VGBException;

public class OrderService {
	private OrdersDAO dao = new OrdersDAO();
	
	//結帳功能
	public void checkOut(Order order) throws VGBException {
		if(order==null || order.size()==0) {
			throw new IllegalArgumentException("結帳時，order物件不得為null");
		}
		dao.insert(order);
	}
	//查詢歷史訂單
	public List<Order> getOrdersHistory(Customer member)throws VGBException{
		if(member==null || member.getId()==null)
				throw new IllegalArgumentException("查詢歷史訂單必須有會員資料");
		
		return dao.selectOrdersHistory(member.getId(), 1);
	}
	//查詢歷史訂單(使用二元樹搜尋法)
	private final int[] rangeArray = {1, 3, 6, 12, 24};
	public List<Order> getOrdersHistory(Customer member, int range) throws VGBException{
		if(Arrays.binarySearch(rangeArray, range)<0) {
			range=1;
		}
		if(member==null || member.getId()==null)
			throw new IllegalArgumentException("查詢歷史訂單必須有會員資料");
		 return dao.selectOrdersHistory(member.getId(), range);
	}
	//查詢特定訂單
	public Order getOrderById(Customer member,String orderId) throws VGBException{		
		return dao.selectOrderById(member.getId(),orderId); //member的Id在帶入參數()內才從member中取出，可防止惡意人員直接從前端輸入被害客戶的Id
	}
	//信用卡功能
	public void updateOrderStatusToPAID(Customer member,String orderId, String cardF6, String cardL4,
          String auth, String paymentDate, String amount) throws VGBException {

	      StringBuilder paymentNote = new StringBuilder("信用卡號:");
	      paymentNote.append(cardF6==null?"4311-95":cardF6).append("**-****").append(cardL4==null?2222:cardL4);
	      paymentNote.append(",授權碼:").append(auth==null?"777777":auth);
	      paymentNote.append(",交易時間:").append(paymentDate==null?LocalDateTime.now():paymentDate); //必須import java.time.LocalDateTime
	
	      //paymentNote.append(",刷卡金額:").append(amount);
	      System.out.println("orderId = " + orderId);
	      System.out.println("customerId = " + member.getId());
	      System.out.println("paymentNote = " + paymentNote);

	      dao.updateOrderStatusToPAID(member.getId(), Integer.parseInt(orderId), paymentNote.toString());
	}
	//轉帳後變更訂單狀態功能
	public void updateStatusToTransfered(Customer member, String orderId, //記得要 [alt+/] import LocalDate
	           String bank, String last5, double amount,LocalDate TransferedDate, String TransferedTime) throws VGBException {

	        if(member==null || orderId==null || !orderId.matches("\\d+")) {
	           throw new IllegalArgumentException("通知轉帳時，member|orderId不得為null");
	        }
	        
	        StringBuilder paymentNote = new StringBuilder();
	        paymentNote.append(bank).append(", ").append(last5);
	        paymentNote.append(",轉帳金額:").append(amount);
	        paymentNote.append(",轉帳時間約:").append(TransferedDate).append(" ").append(TransferedTime);
	        
	        dao.updateStatusToTransfered(member.getId(),Integer.parseInt(orderId), paymentNote.toString());
	    }
}
