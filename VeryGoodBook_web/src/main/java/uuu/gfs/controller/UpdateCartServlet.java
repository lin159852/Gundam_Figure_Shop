package uuu.gfs.controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import uuu.gfs.entity.CartItem;
import uuu.gfs.entity.ShoppingCart;

/**
 * Servlet implementation class UpdateCartServlet
 */
@WebServlet("/member/update_cart.do")
public class UpdateCartServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public UpdateCartServlet() {
        super();
        // Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		HttpSession session = request.getSession();
		
		ShoppingCart cart = (ShoppingCart)session.getAttribute("cart");
		if(cart!=null && cart.size()>0) {
			for(CartItem cartItem:cart.getCartItemSet()) {
				//1. 取得該cartItem的Form Data
				String quantity = request.getParameter("quantity"+cartItem.hashCode());
				String delete = request.getParameter("delete"+cartItem.hashCode());
				//System.out.printf("quantity: %s", quantity);
				//2. 呼叫商業邏輯
				if(delete==null) { //不刪除，要修改數量
					if(quantity!=null && quantity.matches("\\d+")) {
						int qty = Integer.parseInt(quantity);
						if(qty>0) {
							cart.update(cartItem, qty); //修改該cartItem物件的購物數量
						} else {
							cart.remove(cartItem);
							if(cart.size()==0) {
								session.removeAttribute("cart");
							}
						}
					}
				}else {
					cart.remove(cartItem); //刪除該cartItem物件
					if(cart.size()==0) {
						session.removeAttribute("cart");
					}
					
				}
			}
		}
		//3. 外部轉址
		response.sendRedirect("cart.jsp");
	}

}
