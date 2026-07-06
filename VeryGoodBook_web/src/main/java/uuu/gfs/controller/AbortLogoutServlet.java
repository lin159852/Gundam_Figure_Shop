package uuu.gfs.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Servlet implementation class LogoutServlet
 */
@WebServlet(urlPatterns = "/member/abort_logout.do")
public class AbortLogoutServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public AbortLogoutServlet() {
        super();
        // Auto-generated constructor stub
    }
    
    /**
     * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
     */
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    	doPost(request, response); //將GET請求轉交給doPost方法處理
    }
    
	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		HttpSession session = request.getSession(false); //boolean設定為false避免舊的session time out時找不到會建立一個新的
		//1. 無須取得dorm data
		
		//2. 呼叫商業(web server)邏輯
		if(session!=null) {
			session.invalidate(); //session失效，登出
		}
		
		//3. 外部轉址到abort_ok.jsp
		response.sendRedirect("/gfs/abort_ok.jsp");
		return;
	}

}
