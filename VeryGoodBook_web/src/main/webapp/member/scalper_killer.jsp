<%@page import="java.util.List"%>
<%@page import="uuu.gfs.entity.Question"%>
<%@ page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

	<head>
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<title>鋼彈模型店</title>
		<link rel="stylesheet" href="<%= request.getContextPath() %>/css/gfs_main.css">
		<style>
			.questionP, .questionInput, .questionLabel, .questionSubmit {
  				font-size: 1.8em;
			}
			input[type="radio"] {
				width: 1em;
				height: 1em;
			}
		</style>
	</head>

	<body>
		<jsp:include page="/subviews/header.jsp">
			<jsp:param value="粉絲向問答時間" name="subHeader"/>
		</jsp:include>
		<%@ include file="/subviews/nav.jsp" %>
		<article>
		
		<%
		String question = (String)session.getAttribute("question");
		List<String> options = (List<String>)session.getAttribute("options");
		%>
		
		<p class="questionP"><%= question %></p>
		<form action="answer.do" method="POST">
		<% for(String option : options){ %>
			<div>
				<input type="radio" name="select" class="questionInput" value="<%= option %>" required><label class="questionLabel"><%= option %></label>
			</div>
		<% } %>
			<input type="submit" class="questionSubmit" value="作答">
		</form>
		
		</article>
		<%@ include file="/subviews/footer.jsp" %>
	</body>

</html>