package uuu.gfs.service;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

import uuu.gfs.entity.Color;
import uuu.gfs.entity.Product;
import uuu.gfs.entity.Spec;
import uuu.gfs.entity.SpecialOffer;
import uuu.gfs.exception.VGBDataInvalidException;
import uuu.gfs.exception.VGBException;

class ProductsDAO {
	private static final String SELECT_ALL_PRODUCTS;
	private static final String SELECT_PRODUCTS_BY_ID;
	private static final String SELECT_PRODUCTS_BY_KEYWORD;
	private static final String SELECT_PRODUCTS_BY_CATEGORY;
	private static final String SELECT_LATEST_ARRIVAL_PRODUCTS;
	private static final String SELECT_PRODUCTS_BY_PRICE;
	private static final String SELECT_COLORS_LIST_BY_ID_AND_SPEC_NAME;
	private static final String SELECT_STOCK_BY_PRODUCTID_SPECNAME_COLORNAME;
	
	static {
			ResourceBundle bundle = ResourceBundle.getBundle("uuu.gfs.service.mysql_jdbc");
			SELECT_ALL_PRODUCTS = bundle.getString("jdbc.select_all_products");
			SELECT_PRODUCTS_BY_ID = bundle.getString("jdbc.select_products_by_id");
			SELECT_PRODUCTS_BY_KEYWORD = bundle.getString("jdbc.select_products_by_keyword");
			SELECT_PRODUCTS_BY_CATEGORY = bundle.getString("jdbc.select_products_by_category");
			SELECT_LATEST_ARRIVAL_PRODUCTS = bundle.getString("jdbc.select_latest_arrival_products");
			SELECT_PRODUCTS_BY_PRICE = bundle.getString("jdbc.select_products_by_price");
			SELECT_COLORS_LIST_BY_ID_AND_SPEC_NAME = bundle.getString("jdbc.select_colors_list_by_id_and_spec_name");
			SELECT_STOCK_BY_PRODUCTID_SPECNAME_COLORNAME = bundle.getString("jdbc.select_stock_by_productId_specName_colorName");
	}
	
	List<Product> selectAllProducts() throws VGBException{
		List<Product> list = new ArrayList<>(); //建立集合的時候如果元素型別相同則右邊可省略
		
		try (
				Connection connection = RDBConnection.getConnection(); //1. 載入JDBC 2. 取得連線
				PreparedStatement pstmt = connection.prepareStatement(SELECT_ALL_PRODUCTS); //3. 準備SQL指令
		){
			try(ResultSet rs = pstmt.executeQuery();){ //4. 執行SQL指令
				// 5. 處理rs
				while(rs.next()) {
					Product p;
					int discount = rs.getInt("discount");
					if(discount>0) {
						p = new SpecialOffer();
						((SpecialOffer)p).setDiscount(discount);
					}else {
						p = new Product();
					}
					p.setId(rs.getInt("id"));
					p.setName(rs.getString("name"));
					p.setUnitPrice(rs.getDouble("unit_price"));
					p.setStock(rs.getInt("stock"));
					p.setPhotoUrl(rs.getString("photo_url"));
					p.setCategory(rs.getString("category"));
					p.setDescription(rs.getString("description"));
					p.setReleaseDate(rs.getString("release_date"));
					
					list.add(p);
				}
			}
			
		} catch (SQLException e) {
			throw new VGBException("[查詢全部商品]失敗", e);
		}
		
		return list;
	}
	
	Product selectProductsById(String id) throws VGBException{
		Product p = null; //只會查到一筆所以不需要用到List集合
		
		try (
				Connection connection = RDBConnection.getConnection(); //1. 載入JDBC 2. 取得連線
				PreparedStatement pstmt = connection.prepareStatement(SELECT_PRODUCTS_BY_ID); //3. 準備SQL指令
		){
			//3.1 傳入?的值
			pstmt.setString(1, id);
			
			try(ResultSet rs = pstmt.executeQuery();){ //4. 執行SQL指令
				// 5. 處理rs
				while(rs.next()) {
					if(p==null) {
						int discount = rs.getInt("discount");
						if(discount>0) {
							p = new SpecialOffer();
							((SpecialOffer)p).setDiscount(discount);
						}else {
							p = new Product();
						}
						p.setId(rs.getInt("id"));
						p.setName(rs.getString("name"));
						p.setUnitPrice(rs.getDouble("unit_price"));
						p.setStock(rs.getInt("stock"));
						p.setPhotoUrl(rs.getString("photo_url"));
						p.setCategory(rs.getString("category"));
						p.setDescription(rs.getString("description"));
						p.setReleaseDate(rs.getString("release_date"));
						p.setColorCount(rs.getInt("color_count"));
					}
					//讀取spec資料
					String specName = rs.getString("spec_name");
					if(specName!=null) {
						Spec spec = new Spec();
						spec.setSpecName(specName);
						spec.setStock(rs.getInt("spec_stock"));
						spec.setIconUrl(rs.getString("icon_url"));
						spec.setPhotoUrl(rs.getString("spec_photo"));
						spec.setOrdinal(rs.getInt("ordinal"));
						
						p.addSpec(spec);
					}
					
					//System.out.println(p);
				}
			}
			
		} catch (SQLException e) {
			throw new VGBException("[查詢商品ID]失敗", e);
		}
		return p;
	}
	
	List<Product> selectProductsByKeyword(String keyword) throws VGBException{
		List<Product> list = new ArrayList<>(); //建立集合的時候如果元素型別相同則右邊可省略
		
		try (
				Connection connection = RDBConnection.getConnection(); //1. 載入JDBC 2. 取得連線
				PreparedStatement pstmt = connection.prepareStatement(SELECT_PRODUCTS_BY_KEYWORD); //3. 準備SQL指令
		){
			//3.1 傳入?的值
			keyword = "%"+keyword+"%";
			pstmt.setString(1, keyword);
			
			try(ResultSet rs = pstmt.executeQuery();){ //4. 執行SQL指令
				// 5. 處理rs
				while(rs.next()) {
					Product p;
					int discount = rs.getInt("discount");
					if(discount>0) {
						p = new SpecialOffer();
						((SpecialOffer)p).setDiscount(discount);
					}else {
						p = new Product();
					}
					p.setId(rs.getInt("id"));
					p.setName(rs.getString("name"));
					p.setUnitPrice(rs.getDouble("unit_price"));
					p.setStock(rs.getInt("stock"));
					p.setPhotoUrl(rs.getString("photo_url"));
					p.setCategory(rs.getString("category"));
					p.setDescription(rs.getString("description"));
					p.setReleaseDate(rs.getString("release_date"));
					
					list.add(p);
				}
			}
			
		} catch (SQLException e) {
			throw new VGBException("[查詢指定商品]失敗", e);
		}
		
		return list;
	}
	
	List<Product> selectProductsByCategory(String category) throws VGBException{
		List<Product> list = new ArrayList<>(); //建立集合的時候如果元素型別相同則右邊可省略
		
		try (
				Connection connection = RDBConnection.getConnection(); //1. 載入JDBC 2. 取得連線
				PreparedStatement pstmt = connection.prepareStatement(SELECT_PRODUCTS_BY_CATEGORY); //3. 準備SQL指令
		){
			//3.1 傳入?的值
			pstmt.setString(1, category);
			
			try(ResultSet rs = pstmt.executeQuery();){ //4. 執行SQL指令
				// 5. 處理rs
				while(rs.next()) {
					Product p;
					int discount = rs.getInt("discount");
					if(discount>0) {
						p = new SpecialOffer();
						((SpecialOffer)p).setDiscount(discount);
					}else {
						p = new Product();
					}
					p.setId(rs.getInt("id"));
					p.setName(rs.getString("name"));
					p.setUnitPrice(rs.getDouble("unit_price"));
					p.setStock(rs.getInt("stock"));
					p.setPhotoUrl(rs.getString("photo_url"));
					p.setCategory(rs.getString("category"));
					p.setDescription(rs.getString("description"));
					p.setReleaseDate(rs.getString("release_date"));
					
					list.add(p);
				}
			}
			
		} catch (SQLException e) {
			throw new VGBException("[查詢分類商品]失敗", e);
		}
		
		return list;
	}
	
	List<Product> selectLatestArrivalProducts() throws VGBException{
		List<Product> list = new ArrayList<>(); //建立集合的時候如果元素型別相同則右邊可省略
		
		try (
				Connection connection = RDBConnection.getConnection(); //1. 載入JDBC 2. 取得連線
				PreparedStatement pstmt = connection.prepareStatement(SELECT_LATEST_ARRIVAL_PRODUCTS); //3. 準備SQL指令
		){
			try(ResultSet rs = pstmt.executeQuery();){ //4. 執行SQL指令
				// 5. 處理rs
				while(rs.next()) {
					Product p;
					int discount = rs.getInt("discount");
					if(discount>0) {
						p = new SpecialOffer();
						((SpecialOffer)p).setDiscount(discount);
					}else {
						p = new Product();
					}
					p.setId(rs.getInt("id"));
					p.setName(rs.getString("name"));
					p.setUnitPrice(rs.getDouble("unit_price"));
					p.setStock(rs.getInt("stock"));
					p.setPhotoUrl(rs.getString("photo_url"));
					p.setCategory(rs.getString("category"));
					p.setDescription(rs.getString("description"));
					p.setReleaseDate(rs.getString("release_date"));
					
					list.add(p);
				}
			}
			
		} catch (SQLException e) {
			throw new VGBException("無最新上架商品", e);
		}
		
		return list;
	}
	
	List<Product> selectPriceRange(int pF, int pT) throws VGBException{
		List<Product> list = new ArrayList<>(); //建立集合的時候如果元素型別相同則右邊可省略
		
		try (
				Connection connection = RDBConnection.getConnection(); //1. 載入JDBC 2. 取得連線
				PreparedStatement pstmt = connection.prepareStatement(SELECT_PRODUCTS_BY_PRICE); //3. 準備SQL指令
		){
			//3.1 傳入?的值
			pstmt.setInt(1, pF);
			pstmt.setInt(2, pT);
			
			try(ResultSet rs = pstmt.executeQuery();){ //4. 執行SQL指令
				// 5. 處理rs
				while(rs.next()) {
					Product p;
					int discount = rs.getInt("discount");
					if(discount>0) {
						p = new SpecialOffer();
						((SpecialOffer)p).setDiscount(discount);
					}else {
						p = new Product();
					}
					p.setId(rs.getInt("id"));
					p.setName(rs.getString("name"));
					p.setUnitPrice(rs.getDouble("unit_price"));
					p.setStock(rs.getInt("stock"));
					p.setPhotoUrl(rs.getString("photo_url"));
					p.setCategory(rs.getString("category"));
					p.setDescription(rs.getString("description"));
					p.setReleaseDate(rs.getString("release_date"));
					
					list.add(p);
				}
			}
			
		} catch (SQLException e) {
			throw new VGBException("[查詢商品價格區間]失敗", e);
		}
		
		return list;
	}

	List<Color> selectColorsListByIdAndSpecName(String productId, String specName) throws VGBException{
		List<Color> list = new ArrayList<>(); //一開始就建立集合物件，惡漢模式
		
		try (
				Connection connection = RDBConnection.getConnection(); //1. 載入JDBC 2. 取得連線
				PreparedStatement pstmt = connection.prepareStatement(SELECT_COLORS_LIST_BY_ID_AND_SPEC_NAME); //3. 準備SQL指令
		){
			//3.1 傳入?的值
			pstmt.setString(1, productId);
			pstmt.setString(2, specName);
			
			try(ResultSet rs = pstmt.executeQuery();){ //4. 執行SQL指令
				// 5. 處理rs
				while(rs.next()) {
					Color color = new Color();
					color.setProductId(rs.getInt("product_id"));
					color.setSpecName(rs.getString("spec_name"));
					color.setColorName(rs.getString("color_name"));
					color.setStock(rs.getInt("spec_color_stock"));
					color.setPhotoUrl(rs.getString("photo_url"));
					color.setListPrice(rs.getDouble("list_price"));
					color.setPrice(rs.getDouble("price"));
					color.setOrdinal(rs.getInt("ordinal"));
					
					list.add(color);
				}
			}
			
		} catch (SQLException e) {
			String errMsg = String.format("產品編號:%s, 規格名稱:%s, 查詢失敗", productId, specName);
			throw new VGBException(errMsg, e);
		}
		
		return list;
	}
	
	int selectStockByProductIdSpecNameColorName(int productId, String specName, String colorName) throws VGBException {
		Integer stock = null; //只會查到一筆所以不需要用到List集合
		
		try (
				Connection connection = RDBConnection.getConnection(); //1. 載入JDBC 2. 取得連線
				PreparedStatement pstmt = connection.prepareStatement(SELECT_STOCK_BY_PRODUCTID_SPECNAME_COLORNAME); //3. 準備SQL指令
		){
			//3.1 傳入?的值
			pstmt.setInt(1, productId);
			pstmt.setString(2, specName==null?"":specName);
			pstmt.setString(3, colorName==null?"":colorName);
			
			try(ResultSet rs = pstmt.executeQuery();){ //4. 執行SQL指令
				// 5. 處理rs
				while(rs.next()) {
					stock = rs.getInt("stock");
				}
			}
			
			if(stock==null) {
				String errMsg = String.format("查無指定產品[%s-%s-%s]的即時庫存!", productId, specName, colorName);
				throw new VGBDataInvalidException(errMsg);
			}
			
		} catch (SQLException e) {
			String errMsg = String.format("查詢指定產品[%s-%s-%s]即時庫存失敗!", productId, specName, colorName);
			throw new VGBException(errMsg, e);
		}
		return stock;
	}
}
