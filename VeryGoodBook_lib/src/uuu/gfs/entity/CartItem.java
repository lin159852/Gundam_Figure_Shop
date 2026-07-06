package uuu.gfs.entity;

public class CartItem {
	private Product theProduct; //PKey
	private Spec theSpec;       //PKey
	private Color theColor;     //PKey
	
	//int quantity; //改放在ShoppingCart類別
	
/*-------------------------------------------------------------------------------------------------------------------*/
	
	public Product getTheProduct() {
		return theProduct;
	}
	public void setTheProduct(Product theProduct) {
		this.theProduct = theProduct;
	}
	public Spec getTheSpec() {
		return theSpec;
	}
	public void setTheSpec(Spec theSpec) {
		this.theSpec = theSpec;
	}
	public Color getTheColor() {
		return theColor;
	}
	public void setTheColor(Color theColor) {
		this.theColor = theColor;
	}
	
	//依據畫面欄位設計getter
	public int getProductId() {
		return theProduct.getId();
	}
	public String getProductName() {
		return theProduct.getName();
	}
	public String getSpecName() {
		if(theSpec!=null) {
			return theSpec.getSpecName();
		}else {
			return "";
		}
	}
	public String getColorName() {
		if(theColor!=null) {
			return theColor.getColorName();
		}else {
			return "";
		}
	}
	public String getPhotoUrl() {
		if(theColor!=null && theColor.getPhotoUrl()!=null && theColor.getPhotoUrl().length()>0) {
			return theColor.getPhotoUrl();
		}else if(theSpec!=null && theSpec.getPhotoUrl()!=null && theSpec.getPhotoUrl().length()>0) {
			return theSpec.getPhotoUrl();
		}else {
			return theProduct.getPhotoUrl();
		}
	}
	public boolean isAbsUrl() {
		String url = getPhotoUrl();
		return (url!=null && ((url.indexOf("://")>0) || (url.indexOf("//")==0) || (url.indexOf("/")==0)));
	}
	public int getStock() {
		if(theColor!=null) {
			return theColor.getStock();
		}else if(theSpec!=null) {
			return theSpec.getStock();
		}else {
			return theProduct.getStock();
		}
	}
	/**
	 * 為記錄即時庫存加入的方法
	 * @param stock
	 */
	public void setStock(int stock) {
		if(theColor!=null) {
			theColor.setStock(stock);
			return;
		}
		if(theSpec!=null) {
			theSpec.setStock(stock);
			return;
		}
		theProduct.setStock(stock);
	}
	public double getListPrice() {
		if(theColor!=null) {
			return theColor.getListPrice();
		}else {
			return (theProduct instanceof SpecialOffer)?((SpecialOffer)theProduct).getListPrice():theProduct.getUnitPrice();
		}
	}
	public String getDiscountString() {
		return (theProduct instanceof SpecialOffer)?((SpecialOffer)theProduct).getDiscountString():"";
	}
	public double getUnitPrice() {
		if(theColor!=null) {
			return theColor.getPrice();
		}else {
			return theProduct.getUnitPrice();
		}
	}
	public String getProductCategory() {
		return theProduct.getCategory();
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((theColor == null) ? 0 : theColor.hashCode());
		result = prime * result + ((theProduct == null) ? 0 : theProduct.hashCode());
		result = prime * result + ((theSpec == null) ? 0 : theSpec.hashCode());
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
		CartItem other = (CartItem) obj;
		if (theColor == null) {
			if (other.theColor != null)
				return false;
		} else if (!theColor.equals(other.theColor))
			return false;
		if (theProduct == null) {
			if (other.theProduct != null)
				return false;
		} else if (!theProduct.equals(other.theProduct))
			return false;
		if (theSpec == null) {
			if (other.theSpec != null)
				return false;
		} else if (!theSpec.equals(other.theSpec))
			return false;
		return true;
	}
	@Override
	public String toString() {
		return this.getClass().getSimpleName() + "已選購[已選商品=" + theProduct 
												+ ", 已選規格=" + theSpec 
												+ ", 已選顏色=" + theColor + "]";
	}
	
}
