package uuu.gfs.service;

import uuu.gfs.entity.Question;
import uuu.gfs.exception.VGBDataInvalidException;
import uuu.gfs.exception.VGBException;

public class QuestionService {
	private QuestionDAO dao = new QuestionDAO();
	
	//查詢指定題號功能
	public Question searchQuestion(int id) throws VGBException {
		Question question = dao.selectQuestionById(id);
		if(question!=null) {
			return question;
		}else 
			throw new VGBDataInvalidException("查詢失敗, 指定的題目不存在");
	}
	
}
