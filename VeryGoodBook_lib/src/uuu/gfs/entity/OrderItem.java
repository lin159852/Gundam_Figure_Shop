package uuu.gfs.entity;

public class OrderItem {
	private int orderId;         //PKey
	private Product theProduct;  //PKey
	private String specName="";  //PKey
	private String colorName=""; //PKey
	private double tradePrice;   //必要，交易價格
	private int quantity;        //必要，購買數量
	//private String priceNote;    //用來記錄listPrice, discountString
	
/*-------------------------------------------------------------------------------------------------------------------*/
	
	public int getOrderId() {
		return orderId;
	}
	public void setOrderId(int orderId) {
		this.orderId = orderId;
	}
	public Product getTheProduct() {
		return theProduct;
	}
	public void setTheProduct(Product theProduct) {
		this.theProduct = theProduct;
	}
	public String getSpecName() {
		return specName;
	}
	public void setSpecName(String specName) {
		this.specName = specName;
	}
	public String getColorName() {
		return colorName;
	}
	public void setColorName(String colorName) {
		this.colorName = colorName;
	}
	public double getTradePrice() {
		return tradePrice;
	}
	public void setTradePrice(double tradePrice) {
		this.tradePrice = tradePrice;
	}
	public int getQuantity() {
		return quantity;
	}
	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}
	
	//依據check_out.jsp, order.jsp畫面設計getter
	public int getProductId() {
		return theProduct.getId();
	}
	public String getProductName() {
		return theProduct.getName();
	}
	public String getPhotoUrl() {
		return theProduct.getPhotoUrl();
	}
	//產品照片網址是否為絕對路徑，判斷規則同CartItem.isAbsUrl()
	//order.jsp在/member/底下，相對路徑的照片(如images/xxx.png)要在前面加"../"才找得到，絕對路徑則直接使用
	public boolean isAbsUrl() {
		String url = getPhotoUrl(); //產品照片網址
		return (url!=null && ((url.indexOf("://")>0) || (url.indexOf("//")==0) || (url.indexOf("/")==0))); //含有://(如https://...)、//開頭或/開頭都算絕對路徑
	}
	public double getAmount() {
		return tradePrice * quantity;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((colorName == null) ? 0 : colorName.hashCode());
		result = prime * result + orderId;
		result = prime * result + ((specName == null) ? 0 : specName.hashCode());
		result = prime * result + ((theProduct == null) ? 0 : theProduct.hashCode());
		return result;
	}
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		OrderItem other = (OrderItem) obj;
		if (colorName == null) {
			if (other.colorName != null)
				return false;
		} else if (!colorName.equals(other.colorName))
			return false;
		if (orderId != other.orderId)
			return false;
		if (specName == null) {
			if (other.specName != null)
				return false;
		} else if (!specName.equals(other.specName))
			return false;
		if (theProduct == null) {
			if (other.theProduct != null)
				return false;
		} else if (!theProduct.equals(other.theProduct))
			return false;
		return true;
	}
	@Override
	public String toString() {
		return this.getClass().getSimpleName() 
				+ "購買項目[訂單編號=" + getOrderId() 
				+ ",\n 產品編號=" + getProductId() 
				+ ",\n 產品名稱=" + getProductName() 
				+ ",\n 產品照片=" + getPhotoUrl() 
				+ ",\n 規格名稱=" + specName 
				+ ",\n 顏色名稱=" + colorName 
				+ ",\n 交易價格=" + tradePrice 
				+ ",\n 購買數量=" + quantity 
				+ "]";
	}
	
}
