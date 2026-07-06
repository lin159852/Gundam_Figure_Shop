<%@page import="uuu.gfs.entity.Order"%>
<%@page import="uuu.gfs.service.MailService"%>
<%@ page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

	<head>
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<title>鋼彈模型店</title>
		<link rel="stylesheet" href="<%= request.getContextPath() %>/css/gfs_main.css">
		<style>
			form input {display: none;}
		</style>
		<script src="/gfs/js/jquery.js"></script>
		<script>
			var emailSent = false;
			function autoSubmitForm() {
				if(!emailSent){
					emailSent = true;
					$('#sendEmailForm').submit();
					stop();
				}
			}
			function stop(){}
			$(document).ready(function() {
				autoSubmitForm();
			});
		</script>
	</head>
<%
String email = request.getParameter("email");
Order order = (Order)session.getAttribute("order");
if(email!=null && email.length()>0){
	MailService.sendCheckOutSuccess(email, order.getId());
}
%>
	<body>
		<jsp:include page="/subviews/header.jsp">
			<jsp:param value="結帳成功" name="subHeader"/>
		</jsp:include>
		<%@ include file="/subviews/nav.jsp" %>
		<article>
			<div id="thankYouDiv">
				<img alt="" src="">
				<h3>感謝您的購買！</h3>
				<a href="order.jsp?orderId=<%= order.getId() %>">查詢本次交易訂單</a>
				<a href="orders_history.jsp">查詢歷史訂單</a>
			</div>
			<form id="sendEmailForm">
				<input type="email" name="email" value="<%= member.getEmail() %>" required>
			</form>
		</article>
		<%@ include file="/subviews/footer.jsp" %>
	</body>

</html>