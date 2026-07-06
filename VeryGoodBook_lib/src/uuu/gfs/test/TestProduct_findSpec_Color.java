package uuu.gfs.test;

import java.util.logging.Level;
import java.util.logging.Logger;

import uuu.gfs.entity.Color;
import uuu.gfs.entity.Product;
import uuu.gfs.entity.Spec;
import uuu.gfs.exception.VGBException;
import uuu.gfs.service.ProductService;

public class TestProduct_findSpec_Color {

	public static void main(String[] args) {
		ProductService pService = new ProductService();
		
		try {
			String productId = null;
			String specName = null;
			String colorName = null;
			
			Product p = pService.getProductsById(productId);
			Spec spec = null;
			Color color = null;
			System.out.printf("p : %s\n", p);
			if(p.sizeOfSpecs()>0)
				spec = p.findSpec(specName);
			System.out.printf("spec : %s\n", spec);
			if(p.getColorCount()>0) {
				if(specName==null) specName = "";
				color = pService.getColorByIdAndSpecNameAndColorName(productId, specName, colorName);
			}
			System.out.printf("color : %s\n", color);
			
			//加入購物車
			
		} catch (VGBException e) {
			Logger.getLogger("").log(Level.SEVERE, e.getMessage(), e);
		}
	}

}
