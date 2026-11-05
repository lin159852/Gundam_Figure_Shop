package uuu.gfs.entity;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.Set;

import uuu.gfs.exception.VGBDataInvalidException;

public class Order {
	private int id;                //PKey, AutoIncrement
	private Customer member;       //required
	private int tradeStatus;       //required, 0:新訂單, 1:已轉帳, 2:已付款, 3:已出貨, 4:已送達, 5:已簽收, 6:已完成
	private static final String[] TRADE_STATUS_STRINGS = {"新訂單", "已轉帳", "已付款", "已出貨", "已送達", "已簽收", "已完成"}; //tradeStatus 0~6的中文說明(順序同上一行)，getTradeStatusString()使用
	private LocalDate createdDate; //required
	private LocalTime createdTime; //required
	
	private PaymentType paymentType;
	private double paymentFee;     //交易時手續費
	private String paymentNote;    //0:新訂單時此欄位為null
	
	private ShippingType shippingType;
	private double shippingFee;    //交易時手續費
	private String shippingNote;   //3:已出貨後此欄位必須有值
	
	private String recipientName;   //required
	private String recipientEmail;  //required
	private String recipientPhone;  //required
	private String shippingAddress; //required
	
	private Set<OrderItem> orderItemsSet = new HashSet<>();
	
/*-------------------------------------------------------------------------------------------------------------------*/
	
	//orderItemsSet's getter
	public Set<OrderItem> getOrderItemsSet() {
		return new HashSet<>(orderItemsSet); //必須回傳複本
	}
	public int size() {
		return orderItemsSet.size();
	}
	//orderItemsSet's setter: add (update, remove:這裡不需要)
	/**
	 * for DAO 查詢訂單明細時，將完成的訂單明細物件加入訂單中
	 * @param e 完成的訂單明細物件
	 * @return void
	 */
	public void add(OrderItem e) {
		orderItemsSet.add(e);
	}
	/**
	 * for Controller結帳時，將購物車的購物明細變成訂單明細物件後加入訂單中
	 * @param cart 完成的訂單明細物件
	 */
	public void add(ShoppingCart cart) {
		if(cart==null || cart.isEmpty())
			throw new IllegalArgumentException("建立訂單時，購物車不得是空的");
		for(CartItem cartItem:cart.getCartItemSet()) {
			OrderItem orderItem = new OrderItem();
			
			orderItem.setTheProduct(cartItem.getTheProduct());
			orderItem.setSpecName(cartItem.getSpecName());
			orderItem.setColorName(cartItem.getColorName());
			orderItem.setTradePrice(cartItem.getUnitPrice());
			orderItem.setQuantity(cart.getQuantity(cartItem));
			
			orderItemsSet.add(orderItem);
		}
	}
	
	
	
	public int getId() {
		return id;
	}
	public String getIdString(String contextPath) {
		String prefix = contextPath.replace("/", "").toUpperCase(); //contextPath是"/gfs"，先去掉斜線再轉大寫，訂單編號才會是GFS開頭，而不是/GFS開頭
		return String.format("%s%s%02d%06d", prefix, createdDate.getYear(), createdDate.getMonthValue(), this.id); //字首+年+2位數月份+6位數訂單id，例如GFS202611000023
	}
	public void setId(int id) {
		this.id = id;
	}
	public Customer getMember() {
		return member;
	}
	public void setMember(Customer member) {
		this.member = member;
	}
	public int getTradeStatus() {
		return tradeStatus;
	}
	public void setTradeStatus(int tradeStatus) {
		this.tradeStatus = tradeStatus;
	}
	/**
	 * 取得交易狀態的中文說明，給order.jsp與orders_history.jsp顯示用
	 * @return 例如tradeStatus為0時回傳"新訂單"、2時回傳"已付款"；不在0~6範圍內時回傳"未知狀態(代碼)"
	 */
	public String getTradeStatusString() {
		if(tradeStatus>=0 && tradeStatus<TRADE_STATUS_STRINGS.length) { //狀態代碼在已定義的0~6範圍內
			return TRADE_STATUS_STRINGS[tradeStatus]; //用代碼當索引取出對應的中文說明
		}
		return "未知狀態(" + tradeStatus + ")"; //資料庫出現沒有定義的代碼時，至少把代碼顯示出來方便追查
	}
	public LocalDate getCreatedDate() {
		return createdDate;
	}
	public void setCreatedDate(LocalDate createdDate) {
		this.createdDate = createdDate;
	}
	//Overloading
	public void setCreatedDate(String dateString) {
		try {
			LocalDate date = LocalDate.parse(dateString);
			this.setCreatedDate(date);
		} catch (DateTimeParseException | NullPointerException e) {
			String errMsg = String.format("日期%s格式需符合ISO-8601且不為null", dateString);
			throw new VGBDataInvalidException(errMsg);
		}
	}
	public LocalTime getCreatedTime() {
		return createdTime;
	}
	public void setCreatedTime(LocalTime createdTime) {
		this.createdTime = createdTime;
	}
	//Overloading
	public void setCreatedTime(String timeString) {
		try {
			LocalTime time = LocalTime.parse(timeString);
			this.setCreatedTime(time);
		} catch (DateTimeParseException | NullPointerException e) {
			String errMsg = String.format("日期%s格式需符合ISO-8601且不為null", timeString);
			throw new VGBDataInvalidException(errMsg);
		}
	}
	public PaymentType getPaymentType() {
		return paymentType;
	}
	public void setPaymentType(PaymentType paymentType) {
		this.paymentType = paymentType;
	}
	//Overloading
	public void setPaymentType(String paymentType) {
		try {
			this.paymentType = PaymentType.valueOf(paymentType);
		}catch(RuntimeException e) {
			throw new VGBDataInvalidException("訂單付款方式資料不正確" + paymentType);
		}
	}
	public double getPaymentFee() {
		return paymentFee;
	}
	public void setPaymentFee(double paymentFee) {
		this.paymentFee = paymentFee;
	}
	public String getPaymentNote() {
		return paymentNote;
	}
	public void setPaymentNote(String paymentNote) {
		this.paymentNote = paymentNote;
	}
	public ShippingType getShippingType() {
		return shippingType;
	}
	public void setShippingType(ShippingType shippingType) {
		this.shippingType = shippingType;
	}
	//Overloading
	public void setShippingType(String shippingType) {
		try {
			this.shippingType = ShippingType.valueOf(shippingType);
		}catch(RuntimeException e) {
			throw new VGBDataInvalidException("訂單貨運方式資料不正確" + shippingType);
		}
	}
	public double getShippingFee() {
		return shippingFee;
	}
	public void setShippingFee(double shippingFee) {
		this.shippingFee = shippingFee;
	}
	public String getShippingNote() {
		return shippingNote;
	}
	public void setShippingNote(String shippingNote) {
		this.shippingNote = shippingNote;
	}
	public String getRecipientName() {
		return recipientName;
	}
	public void setRecipientName(String recipientName) {
		this.recipientName = recipientName;
	}
	public String getRecipientEmail() {
		return recipientEmail;
	}
	public void setRecipientEmail(String recipientEmail) {
		this.recipientEmail = recipientEmail;
	}
	public String getRecipientPhone() {
		return recipientPhone;
	}
	public void setRecipientPhone(String recipientPhone) {
		this.recipientPhone = recipientPhone;
	}
	public String getShippingAddress() {
		return shippingAddress;
	}
	public void setShippingAddress(String shippingAddress) {
		this.shippingAddress = shippingAddress;
	}
	
	//business method
	public int getTotalQuantity() {
		int sum = 0;
		for(OrderItem orderItem:orderItemsSet) {
			sum = sum + orderItem.getQuantity();
		}
		return sum;
	}
	public double getTotalAmount() {
		double sum = 0;
		if(orderItemsSet==null || orderItemsSet.size()==0) {
			sum = totalAmount;
		}else {
			for(OrderItem orderItem:orderItemsSet) {
				sum = sum + orderItem.getAmount();
			}
		}
		return Math.round(sum);
	}
	private double totalAmount;
	public void setTotalAmount(double totalAmount) {
		this.totalAmount = totalAmount;
	}
	public static final double MIN_TOTAL_AMOUNT = 1200;
	public double getTotalAmountWithFee() {
		double totalAmount = getTotalAmount();		
		return totalAmount + paymentFee + shippingFee;
	}
	
	@Override
	public String toString() {
		return this.getClass().getSimpleName() 
				+ "訂單[訂單編號=" + id 
				+ ",\n 訂購人=" + member 
				+ ",\n 交易狀態=" + tradeStatus 
				+ ",\n 訂購日期=" + createdDate 
				+ ",\n 訂購時間=" + createdTime 
				+ ",\n 付款方式=" + paymentType 
				+ ",\n 手續費=" + paymentFee 
				+ ",\n 付款備註=" + paymentNote 
				+ ",\n 貨運方式=" + shippingType 
				+ ",\n 運費=" + shippingFee 
				+ ",\n 貨運備註=" + shippingNote 
				+ ",\n 收件人姓名=" + recipientName 
				+ ",\n 收件人Email=" + recipientEmail 
				+ ",\n 收件人手機=" + recipientPhone 
				+ ",\n 運送地址=" + shippingAddress 
				+ ",\n 訂單明細=" + orderItemsSet 
				+ ",\n 共" + size() + "項" 
				+ ",\n 共" + getTotalQuantity() + "件" 
				+ ",\n 總金額" + getTotalAmount() + "元" 
				+ "]";
	}
	
}
