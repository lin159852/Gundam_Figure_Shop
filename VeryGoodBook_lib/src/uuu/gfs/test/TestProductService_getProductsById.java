package uuu.gfs.test;

import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

import uuu.gfs.entity.Product;
import uuu.gfs.exception.VGBException;
import uuu.gfs.service.ProductService;

public class TestProductService_getProductsById {

	public static void main(String[] args) {
		ProductService pService = new ProductService();
		
		Scanner scanner = new Scanner(System.in);
		String search = scanner.next();
		scanner.close();
		
		try {
			Product p = pService.getProductsById(search); //輸入
			System.out.println(p);
		} catch (VGBException e) {
			Logger.getLogger("").log(Level.SEVERE, e.getMessage(), e);
			System.out.println("指定分類不存在");
		}
		
		
	}

}
