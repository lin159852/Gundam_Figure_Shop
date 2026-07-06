package uuu.gfs.entity;

public class Seller extends Customer {
	private boolean seller; //required
	
/*-------------------------------------------------------------------------------------------------------------------*/
	
	public Seller() {
		super();
		// Auto-generated constructor stub
	}

	public boolean isSeller() {
		return seller;
	}

	public void setSeller(boolean seller) {
		this.seller = seller;
	}

}
