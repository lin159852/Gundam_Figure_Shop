package uuu.gfs.service;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

import uuu.gfs.entity.Order;
import uuu.gfs.entity.OrderItem;
import uuu.gfs.entity.Product;
import uuu.gfs.exception.StockShortageException;
import uuu.gfs.exception.VGBException;

class OrdersDAO {
	private static final String UPDATE_PRODUCTS;
	private static final String UPDATE_PRODUCT_SPECS;
	private static final String UPDATE_PRODUCT_SPECS_COLORS;
	private static final String INSERT_ORDERS;
	private static final String INSERT_ORDER_ITEMS;
	private static final String SELECT_ORDERS_HISTORY;
	private static final String SELECT_ORDER_BY_ID;
	private static final String UPDATE_STATUS_TO_PAID;
	private static final String UPDATE_STATUS_TO_TRANSFERED;
	
	static {
			ResourceBundle bundle = ResourceBundle.getBundle("uuu.gfs.service.mysql_jdbc");
			UPDATE_PRODUCTS = bundle.getString("jdbc.update_products");
			UPDATE_PRODUCT_SPECS = bundle.getString("jdbc.update_product_specs");
			UPDATE_PRODUCT_SPECS_COLORS = bundle.getString("jdbc.update_product_specs_colors");
			INSERT_ORDERS = bundle.getString("jdbc.insert_orders");
			INSERT_ORDER_ITEMS = bundle.getString("jdbc.insert_order_items");
			SELECT_ORDERS_HISTORY = bundle.getString("jdbc.select_orders_history");
			SELECT_ORDER_BY_ID = bundle.getString("jdbc.select_order_by_id");
			UPDATE_STATUS_TO_PAID = bundle.getString("jdbc.update_status_to_paid");
			UPDATE_STATUS_TO_TRANSFERED = bundle.getString("jdbc.update_status_to_transfered");
	}
	
	void insert(Order order) throws VGBException{
		try(
				//1.載入JDBC   2.建立連線
				Connection connection = RDBConnection.getConnection();
				//3-a.準備指令1, 因為要取回自動生成的id所以必須在後面加上Statement.RETURN_GENERATED_KEYS //3-b.準備指令2
					PreparedStatement pstmt01 = connection.prepareStatement(UPDATE_PRODUCTS);
					PreparedStatement pstmt02 = connection.prepareStatement(UPDATE_PRODUCT_SPECS);
					PreparedStatement pstmt03 = connection.prepareStatement(UPDATE_PRODUCT_SPECS_COLORS);
				PreparedStatement pstmt1 = connection.prepareStatement(INSERT_ORDERS, Statement.RETURN_GENERATED_KEYS);
				PreparedStatement pstmt2 = connection.prepareStatement(INSERT_ORDER_ITEMS);
		) {
				connection.setAutoCommit(false); //begin transaction
				try {
					//3.0(修改庫存)
					for(OrderItem orderItem:order.getOrderItemsSet()) {
						PreparedStatement pstmt = null;
						if(orderItem.getColorName().length()>0){
							pstmt=pstmt03;
							pstmt.setString(4, orderItem.getSpecName());
							pstmt.setString(5, orderItem.getColorName());
						}else if(orderItem.getSpecName().length()>0) {
							pstmt=pstmt02;
							pstmt.setString(4, orderItem.getSpecName());
						}else {
							pstmt=pstmt01;
						}
						pstmt.setInt(1, orderItem.getQuantity());
						pstmt.setInt(2, orderItem.getQuantity());
						pstmt.setInt(3, orderItem.getProductId());
						
						int rows = pstmt.executeUpdate();
						if(rows==0) {
							throw new StockShortageException(orderItem);
						}
					}
					//3-a(建立訂單).1 傳入?的值
					pstmt1.setInt(1, order.getId());
					pstmt1.setString(2, order.getMember().getId());
					pstmt1.setString(3, String.valueOf(order.getCreatedDate()));
					pstmt1.setString(4, String.valueOf(order.getCreatedTime()));
					pstmt1.setString(5, order.getPaymentType().name());
					pstmt1.setDouble(6, order.getPaymentType().getFee());
					
					pstmt1.setString(7, order.getShippingType().name());
					pstmt1.setDouble(8, order.getShippingType().getFee());
					
					pstmt1.setString(9, order.getRecipientName());
					pstmt1.setString(10, order.getRecipientEmail());
					pstmt1.setString(11, order.getRecipientPhone());
					pstmt1.setString(12, order.getShippingAddress());
					
					//4-a. 執行指令1
					pstmt1.executeUpdate();
					
					//取回AutoIncrement給號的id(在ResultSet中)
					try(ResultSet rs = pstmt1.getGeneratedKeys();){
						while(rs.next()) {
							int id = rs.getInt(1);
							order.setId(id);
						}
					}
					
					for(OrderItem orderItem:order.getOrderItemsSet()) {
						//3-b(建立訂單明細).1 傳入?的值
						pstmt2.setInt(1, order.getId());
						pstmt2.setInt(2, orderItem.getProductId());
						pstmt2.setString(3, orderItem.getSpecName());
						pstmt2.setString(4, orderItem.getColorName());
						pstmt2.setDouble(5, orderItem.getTradePrice());
						pstmt2.setInt(6, orderItem.getQuantity());
						
						//4-b. 執行指令2
						pstmt2.executeUpdate();
					}
				//commit
				connection.commit();
				}catch(Exception e) {
					//rollback
					connection.rollback();
					throw e;
				}finally {
					connection.setAutoCommit(true); //for connection pool 回收connection前，還原default value
				}
			} catch (SQLException e) {
				throw new VGBException("建立訂單失敗", e);
			}
	}
	
	
	
	List<Order> selectOrdersHistory(String id, int range) throws VGBException{
		List<Order> list = new ArrayList<>();
		
		try(
				//1.載入JDBC   2.建立連線
				Connection connection = RDBConnection.getConnection();
				//3.準備指令
				PreparedStatement pstmt = connection.prepareStatement(SELECT_ORDERS_HISTORY);
		) {
				//3.1 傳入?的值
				pstmt.setString(1, id);
				pstmt.setInt(2, range);
				//4. 執行指令
				try(ResultSet rs = pstmt.executeQuery();){
					//5.處理rs
					while(rs.next()) {
						Order order = new Order();
						order.setId(rs.getInt("id"));
						order.setTradeStatus(rs.getInt("trade_status"));
						
						//以下方法可以改由overloading method提供轉換與檢查
//						order.setCreatedDate(LocalDate.parse(rs.getString("created_date")));
//						order.setCreatedTime(LocalTime.parse(rs.getString("created_time")));
//						order.setPaymentType(PaymentType.valueOf(rs.getString("payment_type")));
//						order.setShippingType(ShippingType.valueOf(rs.getString("shipping_type")));
						order.setCreatedDate(rs.getString("created_date"));
						order.setCreatedTime(rs.getString("created_time"));
						order.setPaymentType(rs.getString("payment_type"));
						order.setShippingType(rs.getString("shipping_type"));
						
						order.setPaymentFee(rs.getDouble("payment_fee"));
						order.setShippingFee(rs.getDouble("shipping_fee"));
						
						order.setTotalAmount(rs.getDouble("total_amount"));					
						list.add(order);
					}
				}
				
			} catch (SQLException e) {
				throw new VGBException("查詢歷史訂單失敗", e);
			}
		
		return list;
	}



	Order selectOrderById(String memberId, String orderId) throws VGBException {
		Order order = null;
		try(
				Connection connection = RDBConnection.getConnection(); //1,2. 取得連線				
				PreparedStatement pstmt = connection.prepareStatement(SELECT_ORDER_BY_ID);
			){
			//3.1 傳入?的值
			pstmt.setString(1, memberId);
			pstmt.setString(2, orderId);
			
			try(ResultSet rs = pstmt.executeQuery();){ //4.執行指令				
				//5.處理rs
				while(rs.next()) {
					if(order==null) {
						order = new Order();
						order.setId(rs.getInt("id"));
						order.setTradeStatus(rs.getInt("trade_status"));
						//以下方法可以改由overloading method提供轉換與檢查
	//					order.setCreatedDate(LocalDate.parse(rs.getString("created_date")));
	//					order.setCreatedTime(LocalTime.parse(rs.getString("created_time")));
	//					order.setPaymentType(PaymentType.valueOf(rs.getString("payment_type")));
	//					order.setShippingType(ShippingType.valueOf(rs.getString("shipping_type")));
						order.setCreatedDate(rs.getString("created_date"));
						order.setCreatedTime(rs.getString("created_time"));
						order.setPaymentType(rs.getString("payment_type"));
						order.setShippingType(rs.getString("shipping_type"));
						
						order.setPaymentFee(rs.getDouble("payment_fee"));
						order.setShippingFee(rs.getDouble("shipping_fee"));						
						order.setPaymentNote(rs.getString("payment_note"));
						order.setShippingNote(rs.getString("shipping_note"));
						
						order.setRecipientName(rs.getString("recipient_name"));
						order.setRecipientEmail(rs.getString("recipient_email"));
						order.setRecipientPhone(rs.getString("recipient_phone"));
						order.setShippingAddress(rs.getString("shipping_address"));
					}
					
					//讀取orderItem
					Integer tmpId = (Integer)rs.getObject("order_id");
					if(tmpId!=null) {
						OrderItem orderItem = new OrderItem();
						orderItem.setOrderId(tmpId);
						
						Product p = new Product();
						p.setId(rs.getInt("product_id"));
						p.setName(rs.getString("name"));
						p.setPhotoUrl(rs.getString("photo_url"));						
						orderItem.setTheProduct(p);
						
						orderItem.setColorName(rs.getString("color_name"));
						orderItem.setSpecName(rs.getString("spec_name"));
						
						orderItem.setTradePrice(rs.getDouble("trade_price"));
						orderItem.setQuantity(rs.getInt("quantity"));
						order.add(orderItem);
					}
				}
			}
			
		}catch(SQLException e) {
			throw new VGBException("查詢歷史訂單失敗",e);
		}
		
		return order;
		
	}



	/**
	 * 紀錄信用卡付款相關資料
	 * @param customerId: 訂購人
	 * @param orderId: 訂單編號
	 * @param paymentNote: 紀錄信用卡付款相關資料(信用卡號，有效年月、授權碼等)
	 * @throws VGBException
	 */
	void updateOrderStatusToPAID(String customerId, int orderId, String paymentNote) throws VGBException {
        try (
        	Connection connection = RDBConnection.getConnection(); //2. 建立連線
            PreparedStatement pstmt = connection.prepareStatement(UPDATE_STATUS_TO_PAID); //3. 準備指令
        ) {
            //3.1 傳入?的值
            pstmt.setString(1, paymentNote);
            pstmt.setString(2, customerId);
            pstmt.setInt(3, orderId);

            //4. 執行指令
            pstmt.executeUpdate();

        } catch (SQLException ex) {
            System.out.println("修改信用卡付款入帳狀態失敗-" + ex);
            throw new VGBException("修改信用卡付款入帳狀態失敗!", ex);
        }
    }
	
	
	
	void updateStatusToTransfered(String customerId, int orderId, String paymentNote) throws VGBException {
        try (
        	 Connection connection = RDBConnection.getConnection(); //2. 建立連線
        	 PreparedStatement pstmt = connection.prepareStatement(UPDATE_STATUS_TO_TRANSFERED) //3. 準備指令
            ){
              //3.1 傳入?的值
              pstmt.setString(1, paymentNote);
              pstmt.setString(2, customerId);
              pstmt.setInt(3, orderId);
              
              //4. 執行指令
              pstmt.executeUpdate();
            } catch (SQLException ex) {
            throw new VGBException("[通知轉帳]失敗!", ex);
        }

    }
}
