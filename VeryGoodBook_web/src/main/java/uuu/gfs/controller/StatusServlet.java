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
import uuu.gfs.entity.Customer.Status;
import uuu.gfs.exception.VGBDataInvalidException;
import uuu.gfs.exception.VGBException;
import uuu.gfs.service.CustomerService;

/**
 * Servlet implementation class RegisterServlet
 */
@WebServlet(urlPatterns = "/member/status.do") // 字串代入組成URL http://localhost:8080/gfs/member/abort.do 因此/不可省略，urlPatterns可以省略
public class StatusServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public StatusServlet() {
        super();
        // Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
    @Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		List<String> errors = new ArrayList<>(); //錯誤清單
		HttpSession session = request.getSession();
		Customer member = (Customer)session.getAttribute("member");
    	//1. 取得request中的form data具有name屬性的輸入項: id, email, phone, password, name, gender, birthday, address, subscribed, captcha，並檢查required欄位
    	request.setCharacterEncoding("utf-8"); //修改功能必備編碼設定，否則易出現亂碼
		String id = member.getId();
		String statusString = request.getParameter("status");
    	
    	if(id==null || member==null || !member.getId().equals(id)) {
    		errors.add("不可更改身分證字號");
    	}
    	if(statusString==null) {
    		errors.add("狀態類型未獲取");
    	}
    	
    	//2. 若無誤，呼叫商業邏輯
    	if(errors.isEmpty()) {
	    	try {
	    		CustomerService cService = new CustomerService();
	    		Customer.Status status = Customer.Status.valueOf(statusString);
	    		
	    		member = cService.statusModify(status, id);
	    		
	    		//3-1. 外部轉址成功的jsp回應
	    		session.setAttribute("member", member);
	    		switch(statusString) {
		    		case "disable":
		    			response.sendRedirect("abort_logout.do");
						break;
					case "suspend":
						response.sendRedirect("suspend_ok.jsp");
						break;
					case "active":
						response.sendRedirect("active_ok.jsp");
						break;
	    		}
	    		return;
	    	}catch(VGBException e) { 
	    		this.log(e.getMessage(), e); //For admin
	    		errors.add(e.getMessage()+", 請聯絡管理員");
	    	}catch(VGBDataInvalidException e) {
	    		errors.add(e.getMessage()); //For user
	    	}catch(Exception e) {
	    		this.log("修改會員失敗，發生非預期錯誤:", e);
	    		errors.add("修改會員失敗，發生系統錯誤:" + e + "請聯絡管理員"); //將錯誤訊息加入錯誤清單
	    	}
    	}
    		//3-2. 轉交(forward)失敗的jsp回應
    		request.setAttribute("errors", errors);
    		RequestDispatcher dispatcher = request.getRequestDispatcher("profile.jsp");
    		dispatcher.forward(request, response);
	}

}
