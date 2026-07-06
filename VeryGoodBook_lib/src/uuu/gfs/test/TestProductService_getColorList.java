package uuu.gfs.test;

import java.util.List;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

import uuu.gfs.entity.Color;
import uuu.gfs.exception.VGBException;
import uuu.gfs.service.ProductService;

public class TestProductService_getColorList {

	public static void main(String[] args) {
		ProductService pService = new ProductService();
		
		Scanner scanner = new Scanner(System.in);
		String search1 = scanner.next();
		String search2 = scanner.next();
		scanner.close();
		
		try {
			List<Color> list = pService.getColorsListByIdAndSpecName(search1, search2); //輸入
			System.out.println(list);
		} catch (VGBException e) {
			Logger.getLogger("").log(Level.SEVERE, e.getMessage(), e);
			System.out.println("指定分類不存在");
		}
		
		
	}

}
