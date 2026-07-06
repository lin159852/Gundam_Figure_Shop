package uuu.gfs.entity;

public enum ShippingType {
	SHOP("門市取貨",0),
	HOME("宅配到府",120),
	STORE("超商取貨",50);
	
	private final String description;
	private final double fee;
	
/*-------------------------------------------------------------------------------------------------------------------*/
	
	private ShippingType(String description, double fee) {
		this.description = description;
		this.fee = fee;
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
