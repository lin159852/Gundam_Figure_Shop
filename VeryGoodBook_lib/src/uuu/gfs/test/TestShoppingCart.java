package uuu.gfs.test;

import java.util.logging.Level;
import java.util.logging.Logger;

import uuu.gfs.entity.Color;
import uuu.gfs.entity.Customer;
import uuu.gfs.entity.Product;
import uuu.gfs.entity.ShoppingCart;
import uuu.gfs.entity.Spec;
import uuu.gfs.exception.VGBException;
import uuu.gfs.service.CustomerService;
import uuu.gfs.service.ProductService;

public class TestShoppingCart {

	public static void main(String[] args) {
		CustomerService cService = new CustomerService();
		ProductService pService = new ProductService();
		
		try {
			Customer member = cService.login("A123123123", "12345;Lkj");
			ShoppingCart cart = new ShoppingCart();
			cart.setMember(member);
				//第1次加入購物車
				{
					String productId = "9";
					String specName = "一般型";
					String colorName = "綠";
					String quantity = "1";
					
					Product p = pService.getProductsById(productId);
					Spec spec = null;
					Color color = null;
					//System.out.printf("p : %s\n", p);
					
					if(p.sizeOfSpecs()>0)
						spec = p.findSpec(specName);
					//System.out.printf("spec : %s\n", spec);
					
					if(p.getColorCount()>0) {
						color = pService.getColorByIdAndSpecNameAndColorName(productId, specName, colorName);
					}
					//System.out.printf("color : %s\n", color);
					//加入購物車
					if(quantity!=null && quantity.matches("\\d+")) {
						int qty = Integer.parseInt(quantity);
						cart.add(p, spec, color, qty);
					}
					System.out.println(cart);
				}
			
		} catch (VGBException e) {
			Logger.getLogger("").log(Level.SEVERE, e.getMessage(), e);
		}
	}

}
