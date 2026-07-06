package uuu.gfs.exception;

import uuu.gfs.entity.OrderItem;

public class StockShortageException extends VGBException {
	private final OrderItem orderItem;
	private static final String errMsg="庫存不足";

	public OrderItem getOrderItem() {
		return orderItem;
	}

	public StockShortageException(OrderItem orderItem) {
		super(errMsg);
		this.orderItem = orderItem;
	}
	
	public StockShortageException(String message, OrderItem orderItem, Throwable cause) {
		super(message, cause);
		this.orderItem = orderItem;
	}
	
	public StockShortageException(String message, OrderItem orderItem) {
		super(message);
		this.orderItem = orderItem;
	}

	@Override
	public String toString() {
		return errMsg +":"+ (orderItem!=null?orderItem.getProductId()+"-"+orderItem.getSpecName()+"-"+orderItem.getColorName():"");
	}
	
}
