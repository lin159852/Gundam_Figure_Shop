package uuu.gfs.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import uuu.gfs.entity.Customer;
import uuu.gfs.entity.Order;
import uuu.gfs.entity.PaymentType;
import uuu.gfs.entity.ShippingType;
import uuu.gfs.entity.ShoppingCart;
import uuu.gfs.exception.StockShortageException;
import uuu.gfs.exception.VGBDataInvalidException;
import uuu.gfs.exception.VGBException;
import uuu.gfs.service.OrderService;

/**
 * Servlet implementation class CheckOutServlet
 */
@WebServlet(urlPatterns = "/member/check_out.do")
public class CheckOutServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public CheckOutServlet() {
        super();
        // Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		List<String> errors = new ArrayList<>();
		
		HttpSession session = request.getSession();
		Customer member = (Customer)session.getAttribute("member");
		ShoppingCart cart = (ShoppingCart)session.getAttribute("cart");
		if(cart==null || cart.isEmpty()) {
			response.sendRedirect("cart.jsp"); //但其實session失效後被導入member下的購物車會被filter導回login畫面
			return;
		}
		
		// 1.取得request中的form data
		String pType = request.getParameter("paymentType");
		String shType = request.getParameter("shippingType");
		String rName = request.getParameter("recipientName");
		String rEmail = request.getParameter("recipientEmail");
		String rPhone = request.getParameter("recipientPhone");
		String shAddress = request.getParameter("shippingAddress");
		
		PaymentType paymentType = null;
		try {
			paymentType = PaymentType.valueOf(pType);
		}catch(RuntimeException e){
			errors.add("付款方式資料不正確:"+pType);
		}
		ShippingType shippingType = null;
		try {
			shippingType = ShippingType.valueOf(shType);
		}catch(RuntimeException e){
			errors.add("貨運方式資料不正確:"+shType);
		}
		
		if(rName==null || (rName=rName.trim()).length()==0) {
			errors.add("必須輸入收件人姓名");
		}
		if(rEmail==null || (rEmail=rEmail.trim()).length()==0) {
			errors.add("必須輸入收件人Email");
		}
		if(rPhone==null || (rPhone=rPhone.trim()).length()==0) {
			errors.add("必須輸入收件人手機");
		}
		if(shAddress==null || (shAddress=shAddress.trim()).length()==0) {
			errors.add("必須輸入收貨地址");
		}
		
		//2.若無誤則呼叫商業邏輯
		if(errors.isEmpty()) {
			Order order = new Order();
			OrderService oService = new OrderService();
			
			try {
				order.setMember(member);
				order.setCreatedDate(LocalDate.now());
				order.setCreatedTime(LocalTime.now());
				
				order.setPaymentType(paymentType);
				order.setPaymentFee(paymentType.getFee());
				
				order.setShippingType(shippingType);
				order.setShippingFee(shippingType.getFee());
				
				order.setRecipientName(rName);
				order.setRecipientEmail(rEmail);
				order.setRecipientPhone(rPhone);
				order.setShippingAddress(shAddress);
				
				order.add(cart);
				oService.checkOut(order);
				
				//3.1 forward TO check_out_ok.jsp
				session.removeAttribute("cart"); //結帳完成將購物車移除以免使用者重複結帳
				session.removeAttribute("key");  //結帳完成將資格認證移除以免使用者憑一把key多次購買
				session.setAttribute("order", order);
				request.setAttribute("order", order);
				//信用卡(若paymentType.equals("CARD"))則轉交/WEB-INF/credit_card.jsp來送出對於第三方支付的請求
				if(order.getPaymentType()==PaymentType.CARD) {
					request.getRequestDispatcher("/WEB-INF/credit_card.jsp").forward(request, response);
					return;
				}
				//信用卡處理程式結束
				request.getRequestDispatcher("check_out_ok.jsp").forward(request, response);
				return;
			} catch (VGBDataInvalidException e) {
				errors.add(e.getMessage());
			} catch (StockShortageException e) {
				this.log("結帳失敗", e);
				errors.add(e.getMessage() + ", 請從購物車移除此產品");
				session.setAttribute("stock_shortage_error", e);
				response.sendRedirect("cart.jsp");
			} catch (VGBException e) {
				this.log("結帳失敗", e);
				errors.add(e.getMessage() + ", 請聯絡管理人員");
			} catch (Exception e) {
				this.log("結帳失敗, 發生非預期錯誤", e);
				errors.add("結帳失敗, 發生系統錯誤" + e + ", 請聯絡管理人員");
			}
		}
		
		//3.2 forward回check_out.jsp
		request.setAttribute("errors", errors);
		request.getRequestDispatcher("check_out.jsp").forward(request, response);
	}

}
