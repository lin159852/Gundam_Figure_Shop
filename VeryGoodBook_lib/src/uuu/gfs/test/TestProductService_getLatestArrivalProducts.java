package uuu.gfs.test;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import uuu.gfs.entity.Product;
import uuu.gfs.exception.VGBException;
import uuu.gfs.service.ProductService;

public class TestProductService_getLatestArrivalProducts {

	public static void main(String[] args) {
		ProductService pService = new ProductService();
		try {
			List<Product> list = pService.getLatestArrivalProducts();
			System.out.println(list);
		} catch (VGBException e) {
			Logger.getLogger("").log(Level.SEVERE, e.getMessage(), e);
		}
		
		
	}

}
