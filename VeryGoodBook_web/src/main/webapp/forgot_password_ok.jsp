<%-- 忘記密碼功能的申請成功頁: ForgotPasswordServlet寄信成功後forward到此，顯示信已寄至哪個email --%>
<%@page import="uuu.gfs.entity.Customer"%>
<%@ page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

	<head>
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<title>鋼彈模型店</title>
		<link rel="stylesheet" href="<%= request.getContextPath() %>/css/gfs_main.css"> <%-- 共用樣式表 --%>
	</head>

	<body>
		<%-- 共用頁首，subHeader參數讓頁首副標題顯示「重設密碼信已寄出」 --%>
		<jsp:include page="/subviews/header.jsp">
			<jsp:param value="重設密碼信已寄出" name="subHeader"/>
		</jsp:include>
		<%@ include file="/subviews/nav.jsp" %> <%-- 共用導覽列 --%>
		<article>
		<%-- email由ForgotPasswordServlet成功時放入request scope；直接打網址進來的人沒有email，顯示「不正確進入此頁」 --%>
		<% String email = (String)request.getAttribute("email"); %>
			<h3><%= email!=null ? "重設密碼信已寄至 " + email : "不正確進入此頁" %></h3>
			<% if(email!=null){ %> <%-- 只有正常流程(申請成功)才顯示以下說明 --%>
			<p>
				請於30分鐘內點擊信中連結重設您的密碼。 <%-- 30分鐘對應CustomerService.RESET_TOKEN_VALID_MINUTES --%>
			</p>
			<p>
				若未收到郵件，請確認垃圾信件匣，或<a href="forgot_password.jsp">重新申請</a>。 <%-- 重新申請會讓舊連結失效 --%>
			</p>
			<% } %>
			<p>
				<a href="login.jsp">返回會員登入</a>
			</p>
		</article>
		<%@ include file="/subviews/footer.jsp" %> <%-- 共用頁尾 --%>
	</body>

</html>
