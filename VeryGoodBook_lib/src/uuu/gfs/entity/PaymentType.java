package uuu.gfs.entity;

public enum PaymentType {
	SHOP("門市付款"),
	ATM("ATM轉帳"),
	HOME("貨到付款",80),
	STORE("超商付款"),
	CARD("信用卡");
	
	private final String description;
	private final double fee;
	
/*-------------------------------------------------------------------------------------------------------------------*/
	
	private PaymentType(String description, double fee) {
		this.description = description;
		this.fee = fee;
	}
	private PaymentType(String description) {
		this(description,0);
	}
	public String getDescription() {
		return description;
	}
	public double getFee() {
		return fee;
	}
	
	@Override
	public String toString() {
		return description + (fee>0?","+Math.round(fee)+"元":"");
	}
}
