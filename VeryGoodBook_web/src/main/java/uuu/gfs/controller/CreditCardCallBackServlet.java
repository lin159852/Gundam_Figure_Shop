package uuu.gfs.controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import uuu.gfs.entity.Customer;
import uuu.gfs.exception.VGBException;
import uuu.gfs.service.MailService;
import uuu.gfs.service.OrderService;

/**
 * Servlet implementation class CreditCardCallBackServlet
 */
@WebServlet(urlPatterns = "/member/credit_card_back.do")
public class CreditCardCallBackServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public CreditCardCallBackServlet() {
        super();
        // Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		Customer member = (Customer) request.getSession().getAttribute("member");

	    // 1. 取得request中的parameter
	    String amount = request.getParameter("amount");
	    String auth_code = request.getParameter("auth_code");
	    String card4no = request.getParameter("card4no");
	    String card6no = request.getParameter("card6no");
	    String merchantTradeNo = request.getParameter("MerchantTradeNo");
	    String process_date = request.getParameter("process_date");
	    String paymentTypeChargeFee = request.getParameter("PaymentTypeChargeFee");
	    String orderId = (String) request.getSession().getAttribute("credit_card_order_id");
	    request.getSession().removeAttribute("credit_card_order_id");
	    if (orderId == null) { //session裡沒有等待付款的訂單: 付款完成後又回到這個網址(例如按上一頁或重新開啟)，這筆訂單已經處理過了
	        response.sendRedirect(request.getContextPath() + "/member/check_out_ok.jsp"); //直接顯示結帳成功頁，不再更新訂單也不再寄信(以前會執行Integer.parseInt(null)而發生500錯誤)
	        return;
	    }

	    // 2. 呼叫商業邏輯
	    OrderService service = new OrderService();
	    try {
	        service.updateOrderStatusToPAID(member, orderId, card6no, card4no, auth_code, process_date, amount);// 呼叫前面步驟一完成的修改訂單狀態為已付款的程式
	    } catch (VGBException ex) {
	        this.log("信用卡授權發生錯誤", ex);
	    }

	    // 寄出訂購成功通知信: 信用卡訂單在付款流程回到這裡後才寄(一般付款由CheckOutServlet寄出)
	    // orderId在步驟1已從session移除，重複回到這個網址會在上面直接轉址，所以同一筆訂單只會寄一次
	    try {
	        MailService.sendCheckOutSuccess(member.getEmail(), Integer.parseInt(orderId)); //寄到會員的email，信中附查詢這筆訂單的連結
	    } catch (RuntimeException e) {
	        this.log("訂購成功通知信寄送失敗, 訂單編號:" + orderId, e); //寄信失敗不影響已成立的訂單，只記錄到server log
	    }

	    // 3. redirect to /member/orders_history.jsp (或"/member/order.jsp?orderId=" + orderId)
	    response.sendRedirect(request.getContextPath() + "/member/check_out_ok.jsp"); //注意要有[歷史訂單]，而且要改成你的[歷史訂單]檔名，但我改成完成結帳畫面
	}
}
