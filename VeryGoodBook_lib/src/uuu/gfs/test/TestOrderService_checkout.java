package uuu.gfs.test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.logging.Level;
import java.util.logging.Logger;

import uuu.gfs.entity.Color;
import uuu.gfs.entity.Customer;
import uuu.gfs.entity.Order;
import uuu.gfs.entity.PaymentType;
import uuu.gfs.entity.Product;
import uuu.gfs.entity.ShippingType;
import uuu.gfs.entity.ShoppingCart;
import uuu.gfs.entity.Spec;
import uuu.gfs.exception.VGBException;
import uuu.gfs.service.CustomerService;
import uuu.gfs.service.OrderService;
import uuu.gfs.service.ProductService;

public class TestOrderService_checkout {

	public static void main(String[] args) {
		CustomerService cService = new CustomerService();
		ProductService pService = new ProductService();
		
		// 呼叫商業邏輯
		try {
			Customer member = cService.login("A123123123", "12345;Lkj");
			ShoppingCart cart = new ShoppingCart();
			cart.setMember(member);
			
			{ //第一次購物
				String productId = "2";
				String specName = "";
				String colorName = "";
				String quantity = "1";
				
				Product p = pService.getProductsById(productId);
				Spec spec = null;
				Color color = null;
				
				if(p.sizeOfSpecs()>0) {
					spec = p.findSpec(specName);
				}
				
				if(p.getColorCount()>0) {
					color = pService.getColorByIdAndSpecNameAndColorName(productId, specName, colorName);
				}
				
				//加入購物車
				if(quantity!=null && quantity.matches("\\d+")) {
					int qty = Integer.parseInt(quantity);
					cart.add(p, spec, color, qty);
				}
				
			}
			{ //第二次購物
				String productId = "7";
				String specName = "巨劍型";
				String colorName = "";
				String quantity = "2";
				
				Product p = pService.getProductsById(productId);
				Spec spec = null;
				Color color = null;
				
				if(p.sizeOfSpecs()>0) {
					spec = p.findSpec(specName);
				}
				
				if(p.getColorCount()>0) {
					color = pService.getColorByIdAndSpecNameAndColorName(productId, specName, colorName);
				}
				
				//加入購物車
				if(quantity!=null && quantity.matches("\\d+")) {
					int qty = Integer.parseInt(quantity);
					cart.add(p, spec, color, qty);
				}
				
			}
			{ //第三次購物
				String productId = "9";
				String specName = "一般型";
				String colorName = "白";
				String quantity = "3";
				
				Product p = pService.getProductsById(productId);
				Spec spec = null;
				Color color = null;
				
				if(p.sizeOfSpecs()>0) {
					spec = p.findSpec(specName);
				}
				
				if(p.getColorCount()>0) {
					color = pService.getColorByIdAndSpecNameAndColorName(productId, specName, colorName);
				}
				
				//加入購物車
				if(quantity!=null && quantity.matches("\\d+")) {
					int qty = Integer.parseInt(quantity);
					cart.add(p, spec, color, qty);
				}
				
			}
			{ //第四次購物
				String productId = "10";
				String specName = "";
				String colorName = "紅";
				String quantity = "4";
				
				Product p = pService.getProductsById(productId);
				Spec spec = null;
				Color color = null;
				
				if(p.sizeOfSpecs()>0) {
					spec = p.findSpec(specName);
				}
				
				if(p.getColorCount()>0) {
					color = pService.getColorByIdAndSpecNameAndColorName(productId, specName, colorName);
				}
				
				//加入購物車
				if(quantity!=null && quantity.matches("\\d+")) {
					int qty = Integer.parseInt(quantity);
					cart.add(p, spec, color, qty);
				}
				
			}
			//System.out.printf("購物車:%s\n", cart);
			
			//cart->order
			String pType = "ATM";
			String shType = "HOME";
			String rName = member.getName();
			String rEmail = member.getEmail();
			String rPhone = member.getPhone();
			String shAddr = member.getAddress();
			
			Order order = new Order();
			order.setMember(member);
			order.setCreatedDate(LocalDate.now());
			order.setCreatedTime(LocalTime.now());
			
			//paymentype
			PaymentType paymentype = PaymentType.valueOf(pType);
			order.setPaymentType(paymentype);
			order.setPaymentFee(paymentype.getFee());
			
			//shippingType
			ShippingType shippingType = ShippingType.valueOf(shType);
			order.setShippingType(shippingType);
			order.setShippingFee(shippingType.getFee());
			
			order.setRecipientName(rName);
			order.setRecipientEmail(rEmail);
			order.setRecipientPhone(rPhone);
			order.setShippingAddress(shAddr);
			
			order.add(cart);			
			System.out.printf("訂單:%s\n", order);
			
			OrderService oService = new OrderService();
			oService.checkOut(order);
			
		} catch (VGBException e) {
			Logger.getLogger("").log(Level.SEVERE, e.getMessage(), e);
		}
		
	}

}
