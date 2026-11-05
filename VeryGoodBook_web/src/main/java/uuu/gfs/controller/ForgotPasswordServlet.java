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
 * 忘記密碼功能第1步: 接收forgot_password.jsp送出的帳號+Email+驗證碼，
 * 驗證通過後產生重設密碼憑證(token)並寄送重設密碼信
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
		HttpSession session = request.getSession(); //取得session以便讀取CaptchaServlet產生的驗證碼
		//1. 取得request中的form data具有name屬性的輸入項: id, email, captcha，並檢查required欄位
		request.setCharacterEncoding("utf-8"); //設定編碼避免中文變亂碼
		String id = request.getParameter("id");           //帳號(可輸入id/email/手機號碼三擇一)
		String email = request.getParameter("email");     //會員註冊時的電子郵箱(重設密碼信會寄到這裡)
		String captcha = request.getParameter("captcha"); //使用者輸入的圖形驗證碼

		if(id==null || (id=id.trim()).length()==0) {          //未輸入或全是空白(trim()去頭尾空白後長度0)
			errors.add("必須輸入帳號");
		}
		if(email==null || (email=email.trim()).length()==0) { //未輸入或全是空白
			errors.add("必須輸入電子郵箱");
		}
		if(captcha==null || (captcha=captcha.trim()).length()==0) { //未輸入或全是空白
			errors.add("必須輸入驗證碼");
		} else {
			//比對輸入的驗證碼和生成的驗證碼(CaptchaServlet產生圖片時存入session的"captcha")
			String oldCaptcha = (String)session.getAttribute("captcha");
			if(!captcha.equalsIgnoreCase(oldCaptcha)) { //不分大小寫比對
				errors.add("驗證碼不正確");
			}
		}

		session.removeAttribute("captcha"); //必須移除以免被暴力破解

		//2. 若無誤，呼叫商業邏輯
		if(errors.isEmpty()) {
			try {
				CustomerService cService = new CustomerService();

				//驗證帳號與Email相符後，產生重設密碼憑證(token)並寫入資料庫(舊token同時作廢)
				String token = cService.requestResetPassword(id, email);

				//寄送重設密碼信，信中連結為 http://host:8080/gfs/reset_password.do?token=xxx
				boolean sent = MailService.sendResetPasswordMail(email, token); //true: 已寄出；false: 沒寄成(沒有寄信設定或SMTP伺服器出錯)

				if(sent) {
					//3-1. 轉交(forward)成功的jsp回應
					request.setAttribute("email", email); //把email放入request scope讓成功頁顯示"信已寄至xxx"
					RequestDispatcher dispatcher = request.getRequestDispatcher("forgot_password_ok.jsp");
					dispatcher.forward(request, response);
					return; //轉交後立刻return，避免繼續往下執行3-2的失敗轉交
				}
				//寄信失敗: 不能顯示"已寄出"，改回表單頁提示使用者(詳細原因已由MailService記錄在log)
				this.log("重設密碼信寄送失敗, 帳號:" + id); //For admin
				errors.add("系統暫時無法寄出重設密碼信，請稍後再試，或聯絡管理員"); //For user 往下執行3-2，轉交回表單頁顯示這個訊息
			}catch(VGBException e) {
				this.log(e.getMessage(), e); //For admin 系統層錯誤(如DB連不上)記錄到server log
				errors.add(e.getMessage()+", 請聯絡管理員");
			}catch(VGBDataInvalidException e) {
				errors.add(e.getMessage()); //For user 使用者輸入錯誤(如帳號Email不符)直接顯示訊息
			}catch(Exception e) {
				this.log("申請重設密碼失敗，發生非預期錯誤:", e); //For admin
				errors.add("申請重設密碼失敗，發生系統錯誤:" + e + "請聯絡管理員"); //將錯誤訊息加入錯誤清單
			}
		}
		//3-2. 轉交(forward)失敗的jsp回應，把錯誤清單放入request scope讓表單頁顯示
		request.setAttribute("errors", errors);
		RequestDispatcher dispatcher = request.getRequestDispatcher("forgot_password.jsp");
		dispatcher.forward(request, response);
	}

}
