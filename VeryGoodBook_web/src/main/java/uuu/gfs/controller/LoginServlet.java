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
 * Servlet implementation class LoginServlet
 */
@WebServlet(urlPatterns = "/login.do") // 字串代入組成URL http://localhost:8080/gfs/login.do 因此/不可省略，urlPatterns可以省略，(urlPatterns = {"/login.do"}, loadOnStartup=10)若這樣設定則會在系統啟動就建立物件
public class LoginServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public LoginServlet() {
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
    	//1. 取得request中的form data具有name屬性的輸入項: id, password, captcha，並檢查required欄位
    	request.setCharacterEncoding("utf-8"); //其實寫不寫沒差，在註冊功能才會有作用
		String id = request.getParameter("id");
    	String password = request.getParameter("password");
    	//request.setCharacterEncoding("utf-8"); //穿插在上面三個之間也沒用，因為getParameter是request抓成一包
    	String captcha = request.getParameter("captcha");
    	//request.setCharacterEncoding("utf-8"); //放在getParameter後面就沒用了
    	//System.out.println(captcha); //for testing
    	if(id==null || (id=id.trim()).length()==0) {
    		errors.add("必須輸入帳號");
    	}
    	if(password==null || (password=password.trim()).length()==0) {
    		errors.add("必須輸入密碼");
    	}
    	if(captcha==null || (captcha=captcha.trim()).length()==0) {
    		errors.add("必須輸入驗證碼");
    	} else {
    		//比對輸入的驗證碼和生成的驗證碼
    		String createdCaptcha = (String)session.getAttribute("captcha");
    		if(!captcha.equalsIgnoreCase(createdCaptcha)) {
    			errors.add("驗證碼不正確");
    		}
    	}
    	
    	session.removeAttribute("captcha"); //必須移除以免被暴力破解
    	
    	//2. 若無誤，呼叫商業邏輯
    	if(errors.isEmpty()) {
	    	try {
	    		CustomerService cService = new CustomerService();
	    		Customer member = cService.login(id, password);
	    		
	    		//3-1. 轉交(forward)成功的jsp回應，登入成功的Customer物件要記錄在session
	    		session.setAttribute("member", member);
	    		//session.setMaxInactiveInterval(5); //單獨對這個session設定TimeOut時間(秒)
	    		RequestDispatcher dispatcher = request.getRequestDispatcher("login_ok.jsp");
	    		dispatcher.forward(request, response);
	    		return;
	    	}catch(VGBException e) { 
	    		this.log(e.getMessage(), e); //For admin
	    		errors.add(e.getMessage());
	    	}catch(VGBDataInvalidException e) {
	    		errors.add(e.getMessage());
	    	}catch(Exception e) {
	    		this.log("登入失敗，發生非預期錯誤:", e);
	    		errors.add("登入失敗，發生系統錯誤:" + e + "請聯絡管理員"); //將錯誤訊息加入錯誤清單
	    	}
    	}
    		//3-2. 轉交(forward)失敗的jsp回應
    		request.setAttribute("errors", errors);
    		RequestDispatcher dispatcher = request.getRequestDispatcher("login.jsp");
    		dispatcher.forward(request, response);
	}

}
