package uuu.gfs.entity;

public class Color {
	private int productId;     //PKey
	private String specName;   //PKey
	private String colorName;  //PKey
	private int stock; 		   //required
	private String photoUrl;   //optional
	private double listPrice;
	private double price;
	private int ordinal;       //optional
	
/*-------------------------------------------------------------------------------------------------------------------*/
	
	public int getProductId() {
		return productId;
	}
	public void setProductId(int productId) {
		this.productId = productId;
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
	public int getStock() {
		return stock;
	}
	public void setStock(int stock) {
		this.stock = stock;
	}
	public String getPhotoUrl() {
		return photoUrl;
	}
	public void setPhotoUrl(String photoUrl) {
		this.photoUrl = photoUrl;
	}
	public double getListPrice() {
		return listPrice;
	}
	public void setListPrice(double listPrice) {
		this.listPrice = listPrice;
	}
	public double getPrice() {
		return price;
	}
	public void setPrice(double price) {
		this.price = price;
	}
	public int getOrdinal() {
		return ordinal;
	}
	public void setOrdinal(int ordinal) {
		this.ordinal = ordinal;
	}
	
	
	//另外做方便檢測的功能以及購物車需要的hashCode, equals
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((colorName == null) ? 0 : colorName.hashCode());
		result = prime * result + productId;
		result = prime * result + ((specName == null) ? 0 : specName.hashCode());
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
		Color other = (Color) obj;
		if (colorName == null) {
			if (other.colorName != null)
				return false;
		} else if (!colorName.equals(other.colorName))
			return false;
		if (productId != other.productId)
			return false;
		if (specName == null) {
			if (other.specName != null)
				return false;
		} else if (!specName.equals(other.specName))
			return false;
		return true;
	}
	@Override
	public String toString() {
		return this.getClass().getSimpleName()
				+ "顏色資訊[產品Id=" + productId 
				+ ",\n 規格名稱=" + specName 
				+ ",\n 顏色名稱=" + colorName 
				+ ",\n 顏色stock=" + stock 
				+ ",\n 顏色photoUrl=" + photoUrl 
				+ ",\n 定價=" + listPrice 
				+ ",\n 售價=" + price 
				+ ",\n 排序=" + ordinal + "]";
	}
	
}
