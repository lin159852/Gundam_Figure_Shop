package uuu.gfs.entity;

public class Spec {
	private String specName; //PKey
	private int stock;
	private String iconUrl;
	private String photoUrl;
	private int ordinal;
	
/*-------------------------------------------------------------------------------------------------------------------*/
	
	public String getSpecName() {
		return specName;
	}
	public void setSpecName(String specName) {
		this.specName = specName;
	}
	public int getStock() {
		return stock;
	}
	public void setStock(int stock) {
		this.stock = stock;
	}
	public String getIconUrl() {
		return iconUrl;
	}
	public void setIconUrl(String iconUrl) {
		this.iconUrl = iconUrl;
	}
	public String getPhotoUrl() {
		return photoUrl;
	}
	public void setPhotoUrl(String photoUrl) {
		this.photoUrl = photoUrl;
	}
	public int getOrdinal() {
		return ordinal;
	}
	public void setOrdinal(int ordinal) {
		this.ordinal = ordinal;
	}
	
	
	//另外做方便檢測的功能以及購物車需要的hashCode, equals
	@Override
	public String toString() {
		return this.getClass().getSimpleName() 
				+ "規格資訊[規格名稱=" + specName 
				+ ",\n 規格stock=" + stock 
				+ ",\n 規格iconUrl=" + iconUrl 
				+ ",\n 規格photoUrl=" + photoUrl
				+ ",\n 排序=" + ordinal + "]";
	}
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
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
		Spec other = (Spec) obj;
		if (specName == null) {
			if (other.specName != null)
				return false;
		} else if (!specName.equals(other.specName))
			return false;
		return true;
	}
	
	
}
