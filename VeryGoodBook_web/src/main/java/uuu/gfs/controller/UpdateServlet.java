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
 * Servlet implementation class RegisterServlet
 */
@WebServlet(urlPatterns = "/member/update.do") // 字串代入組成URL http://localhost:8080/gfs/member/update.do 因此/不可省略，urlPatterns可以省略，(urlPatterns = {"/member/update.do"}, loadOnStartup=10)若這樣設定則會在系統啟動就建立物件
public class UpdateServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public UpdateServlet() {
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
		String id = request.getParameter("id");
    	String email = request.getParameter("email");
    	String phone = request.getParameter("phone");
    	String passwordOld = request.getParameter("oldpassword");
    	String passwordNew = request.getParameter("newpassword");
    	String name = request.getParameter("name");
    	String gender = request.getParameter("gender");
    	String birthday = request.getParameter("birthday");
    	String address = request.getParameter("address");
    	String subscribed = request.getParameter("subscribed");
    	
    	String captcha = request.getParameter("captcha");
    	//System.out.println(captcha); //for testing
    	if(id==null || member==null || !member.getId().equals(id)) {
    		errors.add("不可更改身分證字號");
    	}
    	if(email==null || (email=email.trim()).length()==0) {
    		errors.add("必須輸入電子郵箱");
    	}
    	if(phone==null || (phone=phone.trim()).length()==0) {
    		errors.add("必須輸入手機號碼");
    	}
    	if(name==null || (name=name.trim()).length()==0) {
    		errors.add("必須輸入姓名");
    	}
    	if(gender==null || (gender=gender.trim()).length()==0) {
    		errors.add("必須選取性別");
    	}
    	if(birthday==null || (birthday=birthday.trim()).length()==0) {
    		errors.add("必須輸入生日");
    	}
    	if(captcha==null || (captcha=captcha.trim()).length()==0) {
    		errors.add("必須輸入驗證碼");
    	} else {
    		//比對輸入的驗證碼和生成的驗證碼
    		String oldCaptcha = (String)session.getAttribute("captcha");
    		if(!captcha.equalsIgnoreCase(oldCaptcha)) {
    			errors.add("驗證碼不正確");
    		}
    	}
    	
    	session.removeAttribute("captcha"); //必須移除以免被暴力破解
    	
    	//2. 若無誤，呼叫商業邏輯
    	if(errors.isEmpty()) {
	    	try {
	    		CustomerService cService = new CustomerService();
	    		
	    		member.setId(member.getId()); //id選項應從member取得較為安全
				member.setEmail(email);
				member.setPhone(phone);
				if(passwordOld==null || (passwordOld=passwordOld.trim()).length()==0) {
					member.setPassword(member.getPassword());
				}else if(passwordOld!=null && (passwordOld=passwordOld.trim()).length()>0 && !(passwordOld=passwordOld.trim()).equals(member.getPassword())){
					member.setPassword(member.getPassword());
					throw new VGBDataInvalidException("若希望改密碼請輸入正確的舊密碼");
				}else {
					member.setPassword(passwordNew);
				}
				member.setName(name);
				member.setGender(gender.charAt(0));
				member.setBirthday(birthday);
				
				member.setAddress(address);
				member.setSubscribed(subscribed!=null);
	    		
	    		cService.modify(member);
	    		
	    		//3-1. 轉交(forward)成功的jsp回應
	    		session.setAttribute("member", member);
	    		RequestDispatcher dispatcher = request.getRequestDispatcher("update_ok.jsp");
	    		dispatcher.forward(request, response);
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
    		RequestDispatcher dispatcher = request.getRequestDispatcher("update.jsp");
    		dispatcher.forward(request, response);
	}

}
