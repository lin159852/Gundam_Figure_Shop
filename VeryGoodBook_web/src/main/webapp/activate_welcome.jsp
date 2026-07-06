<%@page import="uuu.gfs.service.MailService"%>
<%@ page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

	<head>
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<title>鋼彈模型店</title>
		<link rel="stylesheet" href="<%= request.getContextPath() %>/css/gfs_main.css">
		<style>
			
		</style>
		<script>
			
		</script>
	</head>
<%
String email  = request.getParameter("email");

if(email!=null && email.length()>0){
	MailService.sendHelloMailWithLogo(email);				
}
%>
	<body>
		<jsp:include page="/subviews/header.jsp">
			<jsp:param value="測試Email" name="subHeader"/>
		</jsp:include>
		<%@ include file="/subviews/nav.jsp" %>
		<article>
			<form>
				<input type="email" name="email" placeholder="輸入你的email"  required>
				<input type='submit' value="send mail">
			</form>
		</article>
		<%@ include file="/subviews/footer.jsp" %>
	</body>

</html>