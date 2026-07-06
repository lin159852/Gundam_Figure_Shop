package uuu.gfs.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import uuu.gfs.entity.Color;
import uuu.gfs.entity.Product;
import uuu.gfs.entity.ShoppingCart;
import uuu.gfs.entity.Spec;
import uuu.gfs.exception.VGBException;
import uuu.gfs.service.ProductService;

/**
 * Servlet implementation class AddToCartServlet
 */
@WebServlet("/add_to_cart.do")
public class AddToCartServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public AddToCartServlet() {
        super();
        // Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		List<String> errors = new ArrayList<>();
		HttpSession session = request.getSession();
		
		// 1.取得request的form data
		String productId = request.getParameter("productId");
		String specName = request.getParameter("spec");
		String colorName = request.getParameter("color");
		String quantity = request.getParameter("quantity");
		
		// 2.呼叫商業邏輯
		if(productId!=null) {
			ProductService pService = new ProductService();
			try {
				Product p = pService.getProductsById(productId);
				if(p!=null) {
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
						//從session取回cart或建立cart
						ShoppingCart cart = (ShoppingCart)session.getAttribute("cart");
						if(cart==null) {
							cart = new ShoppingCart();
							session.setAttribute("cart", cart);
						}
						cart.add(p, spec, color, qty);
					}
				}else {
					errors.add("加入購物車失敗，查無指定的商品(" + productId + ")");
				}
			} catch (RuntimeException e) {
				this.log("加入購物車執行失敗",e); //for admin
				errors.add("加入購物車執行失敗-"+e);
			} catch (VGBException e) {
				this.log("加入購物車失敗",e); //for admin
				errors.add("加入購物車失敗-"+e);
			}
		}else {
			errors.add("無產品編號，無法加入購物車");
		}
		
		//3.外部轉址到member/cart.jsp
		if(!errors.isEmpty())
			this.log(String.format("加入購物車發生錯誤: %s\n", errors));
		String ajax = request.getParameter("ajax");
		if(ajax==null) {
			response.sendRedirect("member/cart.jsp"); //這是同步請求要的回應
		}else {
			response.sendRedirect("small_cart.jsp"); //這是同步請求要的回應
		}
		
	}

}
