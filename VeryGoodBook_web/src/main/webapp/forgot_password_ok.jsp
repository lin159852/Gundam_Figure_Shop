<%@page import="uuu.gfs.entity.Customer"%>
<%@ page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

	<head>
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<title>鋼彈模型店</title>
		<link rel="stylesheet" href="<%= request.getContextPath() %>/css/gfs_main.css">
	</head>

	<body>
		<jsp:include page="/subviews/header.jsp">
			<jsp:param value="重設密碼信已寄出" name="subHeader"/>
		</jsp:include>
		<%@ include file="/subviews/nav.jsp" %>
		<article>
		<% String email = (String)request.getAttribute("email"); %>
			<h3><%= email!=null ? "重設密碼信已寄至 " + email : "不正確進入此頁" %></h3>
			<% if(email!=null){ %>
			<p>
				請於30分鐘內點擊信中連結重設您的密碼。
			</p>
			<p>
				若未收到郵件，請確認垃圾信件匣，或<a href="forgot_password.jsp">重新申請</a>。
			</p>
			<% } %>
			<p>
				<a href="login.jsp">返回會員登入</a>
			</p>
		</article>
		<%@ include file="/subviews/footer.jsp" %>
	</body>

</html>
