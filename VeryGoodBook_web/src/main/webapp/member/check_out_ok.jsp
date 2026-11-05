<%@page import="uuu.gfs.entity.Order"%>
<%@ page pageEncoding="UTF-8"%>
<%-- 結帳成功頁: 只負責顯示。訂購成功通知信改由CheckOutServlet(信用卡則由CreditCardCallBackServlet)在伺服器端寄出。
     以前這一頁用自動送出的表單寄信，表單沒有action，會用GET送到只接受POST的check_out.do而出現405錯誤 --%>
<%
	Order order = (Order)session.getAttribute("order"); //剛完成結帳的訂單，由CheckOutServlet放入session
	if(order==null){ //這次登入還沒結帳過就直接打開這一頁時，沒有訂單可以顯示
		response.sendRedirect("orders_history.jsp"); //改去歷史訂單，避免下面取訂單編號時發生NullPointerException
		return;
	}
%>
<!DOCTYPE html>
<html>

	<head>
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<title>鋼彈模型店</title>
		<link rel="stylesheet" href="<%= request.getContextPath() %>/css/gfs_main.css">
	</head>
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
		</article>
		<%@ include file="/subviews/footer.jsp" %>
	</body>

</html>
