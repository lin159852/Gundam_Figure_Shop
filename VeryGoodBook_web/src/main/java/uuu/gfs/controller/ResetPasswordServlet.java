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

import uuu.gfs.entity.Customer;
import uuu.gfs.exception.VGBDataInvalidException;
import uuu.gfs.exception.VGBException;
import uuu.gfs.service.CustomerService;

/**
 * Servlet implementation class ResetPasswordServlet
 * 忘記密碼功能第2步:
 * doGet()  - 使用者點擊重設密碼信中的連結進入，先驗證token有效才顯示重設密碼表單
 * doPost() - 接收reset_password.jsp送出的新密碼，再次驗證token後更新密碼
 */
@WebServlet(urlPatterns = "/reset_password.do") // 字串代入組成URL http://localhost:8080/gfs/reset_password.do 因此/不可省略
public class ResetPasswordServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	/**
	 * @see HttpServlet#HttpServlet()
	 */
	public ResetPasswordServlet() {
		super();
	}

	/**
	 * 使用者點擊重設密碼信中的連結後進入此方法：檢查token是否有效，有效則顯示重設密碼表單
	 * 先在這裡驗證的原因: 避免使用者填完新密碼送出後才發現連結早已失效，體驗不好
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		List<String> errors = new ArrayList<>(); //錯誤清單
		//1. 取得信中連結query string上的token(reset_password.do?token=xxx)
		String token = request.getParameter("token");

		//2. 呼叫商業邏輯檢查token是否有效(存在+未使用+未過期)
		try {
			CustomerService cService = new CustomerService();
			cService.verifyResetToken(token); //無效會丟出VGBDataInvalidException跳到catch

			//3-1. token有效，把token放入request scope轉交(forward)重設密碼表單，由表單的hidden欄位帶著token再送回doPost()
			request.setAttribute("token", token);
			RequestDispatcher dispatcher = request.getRequestDispatcher("reset_password.jsp");
			dispatcher.forward(request, response);
			return; //轉交後立刻return，避免繼續往下執行3-2的失敗轉交
		}catch(VGBException e) {
			this.log(e.getMessage(), e); //For admin 系統層錯誤(如DB連不上)記錄到server log
			errors.add(e.getMessage()+", 請聯絡管理員");
		}catch(VGBDataInvalidException e) {
			errors.add(e.getMessage()); //For user token無效或已過期
		}catch(Exception e) {
			this.log("重設密碼失敗，發生非預期錯誤:", e); //For admin
			errors.add("重設密碼失敗，發生系統錯誤:" + e + "請聯絡管理員"); //將錯誤訊息加入錯誤清單
		}
		//3-2. token無效，轉交(forward)回申請頁顯示錯誤讓使用者重新申請
		request.setAttribute("errors", errors);
		RequestDispatcher dispatcher = request.getRequestDispatcher("forgot_password.jsp");
		dispatcher.forward(request, response);
	}

	/**
	 * 使用者送出新密碼後進入此方法：再次檢查token並更新密碼
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		List<String> errors = new ArrayList<>(); //錯誤清單
		//1. 取得request中的form data具有name屬性的輸入項: token, password, password2，並檢查required欄位
		request.setCharacterEncoding("utf-8"); //設定編碼避免中文變亂碼
		String token = request.getParameter("token");         //重設表單hidden欄位帶回來的token
		String password = request.getParameter("password");   //使用者輸入的新密碼
		String password2 = request.getParameter("password2"); //再次輸入的新密碼(確認兩次一致防止打錯)

		if(token==null || (token=token.trim()).length()==0) { //表單沒帶token(例如直接POST此網址)
			errors.add("重設密碼連結無效或已過期, 請重新申請");
		}
		if(password==null || (password=password.trim()).length()==0) { //未輸入或全是空白
			errors.add("必須輸入新密碼");
		} else if(password.length()<4 || password.length()>20) {
			errors.add("新密碼長度須為4~20字元"); //customers資料表password欄位上限為varchar(20)
		}
		if(password2==null || (password2=password2.trim()).length()==0) { //未輸入或全是空白
			errors.add("必須再次輸入新密碼");
		} else if(password!=null && !password.equals(password2)) { //兩次輸入必須完全相同(區分大小寫)
			errors.add("兩次輸入的新密碼不相同");
		}

		//2. 若無誤，呼叫商業邏輯
		if(errors.isEmpty()) {
			try {
				CustomerService cService = new CustomerService();
				//再次驗證token並更新密碼，同時把token標記為已使用(防止同一連結重複重設)，回傳會員物件
				Customer member = cService.resetPassword(token, password);

				//3-1. 轉交(forward)成功的jsp回應
				request.setAttribute("resetName", member!=null ? member.getName() : ""); //把會員姓名放入request scope讓成功頁顯示
				RequestDispatcher dispatcher = request.getRequestDispatcher("reset_password_ok.jsp");
				dispatcher.forward(request, response);
				return; //轉交後立刻return，避免繼續往下執行3-2的失敗轉交
			}catch(VGBException e) {
				this.log(e.getMessage(), e); //For admin 系統層錯誤(如DB連不上)記錄到server log
				errors.add(e.getMessage()+", 請聯絡管理員");
			}catch(VGBDataInvalidException e) {
				errors.add(e.getMessage()); //For user token無效或已過期
			}catch(Exception e) {
				this.log("重設密碼失敗，發生非預期錯誤:", e); //For admin
				errors.add("重設密碼失敗，發生系統錯誤:" + e + "請聯絡管理員"); //將錯誤訊息加入錯誤清單
			}
		}
		//3-2. 轉交(forward)失敗的jsp回應，保留token讓表單可以再次送出(例如只是兩次密碼打不一樣)
		request.setAttribute("token", token);
		request.setAttribute("errors", errors);
		RequestDispatcher dispatcher = request.getRequestDispatcher("reset_password.jsp");
		dispatcher.forward(request, response);
	}

}
