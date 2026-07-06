package uuu.gfs.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ResourceBundle;

import uuu.gfs.entity.Customer;
import uuu.gfs.entity.VIP;
import uuu.gfs.entity.Customer.Status;
import uuu.gfs.entity.Question;
import uuu.gfs.exception.VGBDataInvalidException;
import uuu.gfs.exception.VGBException;

class QuestionDAO {
	private static final String SELECT_QUESTION_BY_ID;
	
	static {
			ResourceBundle bundle = ResourceBundle.getBundle("uuu.gfs.service.mysql_jdbc");
			SELECT_QUESTION_BY_ID = bundle.getString("jdbc.select_question_by_id");
	}
	
	Question selectQuestionById(int id) throws VGBException {
		try(
				//1. 載入JDBC   2. 建立連線
				Connection connection = RDBConnection.getConnection();
				//3. 建立Statement指令物件，改用PreparedStatement以避免SQL Injection攻擊
				PreparedStatement pstmt = connection.prepareStatement(SELECT_QUESTION_BY_ID);
		) {
				//3.1 傳入?的值至pstmt1
				pstmt.setInt(1, id);
				
				//4. 執行SELECT指令
				try(ResultSet rs = pstmt.executeQuery();){
					Question q = new Question();
						//5. 處理rs中得到的結果
						while(rs.next()) {
							
							q.setQId(rs.getInt("qId"));
							q.setQuestion(rs.getString("question"));
							q.setAnswer(rs.getString("answer"));
							q.setOption1(rs.getString("option1"));
							q.setOption2(rs.getString("option2"));
							q.setOption3(rs.getString("option3"));
							q.setOption4(rs.getString("option4"));
							
							//System.out.println(q); //for testing
						}
						return q;
					 }
				
			} catch (SQLException e) {
				throw new VGBException("題庫查詢失敗", e);
			}
	}
}
