package uuu.gfs.service;

import java.util.List;

import uuu.gfs.entity.Color;
import uuu.gfs.entity.Product;
import uuu.gfs.entity.Spec;
import uuu.gfs.exception.VGBException;

public class ProductService {
	private ProductsDAO dao = new ProductsDAO();
	
	public List<Product> getAllProducts() throws VGBException{
		return dao.selectAllProducts();
	}
	
	public Product getProductsById(String productId) throws VGBException{
		return dao.selectProductsById(productId);
	}
	
	public List<Product> getProductsByKeyword(String keyword) throws VGBException{
		return dao.selectProductsByKeyword(keyword);
	}
	
	public List<Product> getProductsByCategory(String category) throws VGBException{
		return dao.selectProductsByCategory(category);
	}
	
	public List<Product> getLatestArrivalProducts() throws VGBException{
		return dao.selectLatestArrivalProducts();
	}
	
	public List<Product> getPriceRange(int pF, int pT) throws VGBException{
		return dao.selectPriceRange(pF, pT);
	}
	
	public List<Color> getColorsListByIdAndSpecName(String productId, String specName) throws VGBException{
		if(productId==null || productId.length()==0)
			throw new IllegalArgumentException("查詢顏色清單，productId不得為null或空字串");
		if(specName==null)
			throw new IllegalArgumentException("查詢顏色清單，specName不得為null");
		return dao.selectColorsListByIdAndSpecName(productId, specName);
	}
	
	public Color getColorByIdAndSpecNameAndColorName(String productId, String specName, String colorName) throws VGBException{
		if(specName==null) specName = "";
		List<Color> list = getColorsListByIdAndSpecName(productId, specName);
		Color color = null;
		for(int i=0 ; i<list.size() ; i++) {
			Color theColor = list.get(i);
			if(theColor.getColorName().equals(colorName)) {
				color = theColor;
				break;
			}
		}
		return color;
	}
	
	public int getStockByProductIdSpecNameColorName(int productId, String specName, String colorName) throws VGBException {
		if(productId<=0)
			throw new IllegalArgumentException("查詢庫存必須有productId");
		if(colorName==null)
			colorName = "";
		if(specName==null)
			specName = "";
		
		return dao.selectStockByProductIdSpecNameColorName(productId, specName, colorName);
	}
}
