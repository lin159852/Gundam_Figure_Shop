package uuu.gfs.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import uuu.gfs.entity.Customer;
import uuu.gfs.exception.VGBDataInvalidException;
import uuu.gfs.exception.VGBException;
import uuu.gfs.service.CustomerService;

/**
 * Servlet implementation class AnswerServlet
 */
@WebServlet(urlPatterns = "/member/answer.do")
public class AnswerServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public AnswerServlet() {
        super();
        // Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		HttpSession session = request.getSession();
		String select = request.getParameter("select");
		String answer = (String)session.getAttribute("answer");
		//System.out.printf("select: %s\n", select);
		//System.out.printf("answer: %s\n", answer);
		
		if(select!=null && select.equals(answer)) {
			String key = "You have obtained the purchase eligibility";
			session.setAttribute("key", key);
			response.sendRedirect("check_out.jsp");
			//RequestDispatcher dispatcher = request.getRequestDispatcher("check_out.jsp");
			//dispatcher.forward(request, response);
			return;
		}else {
			List<String> errors = new ArrayList<>(); //錯誤清單
			Customer member = (Customer)session.getAttribute("member");
	    	//1. 取得request中的form data具有name屬性的輸入項: id, email, phone, password, name, gender, birthday, address, subscribed, captcha，並檢查required欄位
	    	request.setCharacterEncoding("utf-8");
	    	int status = 1;
	    	int ban = 1;
	    	int cancelStatus = 2;
	    	int cancelBan = 0;
			String id = member.getId();
			
	    	if(id==null || member==null) {
	    		errors.add("身分證字號不可為空");
	    	}
	    	
	    	//2. 若無誤，呼叫商業邏輯
	    	if(errors.isEmpty()) {
		    	try {
		    		CustomerService cService = new CustomerService();
					
		    		member = cService.banScalper(status, ban, cancelStatus, cancelBan, id);
		    		
		    		//3-1. 轉交(forward)成功的jsp回應
		    		session.removeAttribute("cart");
		    		session.setAttribute("member", member);
		    		RequestDispatcher dispatcher = request.getRequestDispatcher("banned_ok.jsp");
		    		dispatcher.forward(request, response);
		    		return;
		    	}catch(VGBException e) { 
		    		this.log(e.getMessage(), e); //For admin
		    		errors.add(e.getMessage()+", 請聯絡管理員");
		    	}catch(VGBDataInvalidException e) {
		    		errors.add(e.getMessage()); //For user
		    	}catch(Exception e) {
		    		this.log("圍堵黃牛失敗，發生非預期錯誤:", e);
		    		errors.add("圍堵黃牛失敗，發生系統錯誤:" + e + "請聯絡管理員"); //將錯誤訊息加入錯誤清單
		    	}
	    	}
	    		//3-2. 轉交(forward)失敗的jsp回應
	    		request.setAttribute("errors", errors);
	    		RequestDispatcher dispatcher = request.getRequestDispatcher("cart.jsp");
	    		dispatcher.forward(request, response);
		}
	}

}
