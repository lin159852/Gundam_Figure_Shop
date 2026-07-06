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

import uuu.gfs.entity.Question;
import uuu.gfs.exception.VGBException;
import uuu.gfs.service.QuestionService;

/**
 * Servlet implementation class QuestionServlet
 */
@WebServlet(urlPatterns = "/member/question.do")
public class QuestionServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public QuestionServlet() {
        super();
        // Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		int qId=1;
		//qId = (int)Math.random();
		Question q = new Question();
		QuestionService qService = new QuestionService();
		try {
			q = qService.searchQuestion(qId);
		} catch (VGBException e) {
			this.log(e.getMessage(), e); //For admin
		}
		
		String option1 = q.getOption1();
		String option2 = q.getOption2();
		String option3 = q.getOption3();
		String option4 = q.getOption4();
		List<String> options = new ArrayList<String>();
		options.add(option1);
		options.add(option2);
		options.add(option3);
		options.add(option4);
		//Collections.shuffle(options);
		
		String question = q.getQuestion();
		String answer = q.getAnswer();
		
		HttpSession session = request.getSession();
		session.setAttribute("question", question);
		session.setAttribute("answer", answer);
		session.setAttribute("options", options);
		response.sendRedirect("scalper_killer.jsp");
		//RequestDispatcher dispatcher = request.getRequestDispatcher("scalper_killer.jsp");
		//dispatcher.forward(request, response);
	}

}
