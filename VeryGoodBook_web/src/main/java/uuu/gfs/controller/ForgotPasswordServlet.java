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

import uuu.gfs.exception.VGBDataInvalidException;
import uuu.gfs.exception.VGBException;
import uuu.gfs.service.CustomerService;
import uuu.gfs.service.MailService;

/**
 * Servlet implementation class ForgotPasswordServlet
 */
@WebServlet(urlPatterns = "/forgot_password.do") // 字串代入組成URL http://localhost:8080/gfs/forgot_password.do 因此/不可省略
public class ForgotPasswordServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	/**
	 * @see HttpServlet#HttpServlet()
	 */
	public ForgotPasswordServlet() {
		super();
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		List<String> errors = new ArrayList<>(); //錯誤清單
		HttpSession session = request.getSession();
		//1. 取得request中的form data具有name屬性的輸入項: id, email, captcha，並檢查required欄位
		request.setCharacterEncoding("utf-8");
		String id = request.getParameter("id");
		String email = request.getParameter("email");
		String captcha = request.getParameter("captcha");

		if(id==null || (id=id.trim()).length()==0) {
			errors.add("必須輸入帳號");
		}
		if(email==null || (email=email.trim()).length()==0) {
			errors.add("必須輸入電子郵箱");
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

				//驗證帳號與Email相符後，產生重設密碼憑證(token)
				String token = cService.requestResetPassword(id, email);

				//寄送重設密碼信
				MailService.sendResetPasswordMail(email, token);

				//3-1. 轉交(forward)成功的jsp回應
				request.setAttribute("email", email);
				RequestDispatcher dispatcher = request.getRequestDispatcher("forgot_password_ok.jsp");
				dispatcher.forward(request, response);
				return;
			}catch(VGBException e) {
				this.log(e.getMessage(), e); //For admin
				errors.add(e.getMessage()+", 請聯絡管理員");
			}catch(VGBDataInvalidException e) {
				errors.add(e.getMessage()); //For user
			}catch(Exception e) {
				this.log("申請重設密碼失敗，發生非預期錯誤:", e);
				errors.add("申請重設密碼失敗，發生系統錯誤:" + e + "請聯絡管理員"); //將錯誤訊息加入錯誤清單
			}
		}
		//3-2. 轉交(forward)失敗的jsp回應
		request.setAttribute("errors", errors);
		RequestDispatcher dispatcher = request.getRequestDispatcher("forgot_password.jsp");
		dispatcher.forward(request, response);
	}

}
