<%@page import="java.time.LocalDate"%>
<%@page import="uuu.gfs.service.OrderService"%>
<%@page import="uuu.gfs.entity.Order"%>
<%@page import="uuu.gfs.entity.PaymentType"%>
<%@ page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

	<head>
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<title>鋼彈模型店</title>
		<link rel="stylesheet" href="<%= request.getContextPath() %>/css/gfs_main.css">
		<style>
			.form-card p > label:first-child { min-width: 6em; }
		</style>
	</head>

	<body>
		<jsp:include page="/subviews/header.jsp">
			<jsp:param value="銀行轉帳成功通知" name="subHeader"/>
		</jsp:include>
		<%@ include file="/subviews/nav.jsp" %>
		<%           
	         String orderId = request.getParameter("orderId");
	         Order order = null;
	         OrderService oService = new OrderService();
	         if(member!=null && orderId!=null){
	             order = oService.getOrderById(member, orderId);              
	         }
    	%>
		<article>
			<% if(order==null || !(PaymentType.ATM==order.getPaymentType() && order.getTradeStatus()==0)){%>
         	<p>查無需通知轉帳的訂單資料，回<a href='orders_history.jsp'>歷史訂單</a></p>
    		<% }else{%>
		    <form class="form-card" action='atm_transfered.do' method='POST'>
		         <h3 class="form-title">銀行轉帳通知</h3>
		         <p>
		             <label>訂單編號:</label>
		             <input type='hidden' name='orderId' value='<%= orderId%>' readonly>
		             <input value='<%= order.getIdString("/gfs")%>' readonly>
		         </p>
		         <p>
		             <label>轉帳銀行:</label>
		             <input name='bank' required placeholder='請輸入轉帳銀行名稱'>
		         </p>
		         <p>
		             <label>帳號後5碼:</label>
		             <input name='last5Code' required placeholder='請輸入轉帳帳號後5碼'>
		         </p>
		         <p>
		             <label>轉帳金額:</label>
		             <input name='amount' name='amount' required value='<%= order.getTotalAmountWithFee() %>' >
		         </p>
		         <p>
		             <label>轉帳時間:</label>
		             <input type='date' name='transDate' required min='<%= order.getCreatedDate()%>' max='<%= LocalDate.now()%>'>
		             <input type='time' name='transTime' required>
		         </p>
		         <p style='text-align:right'>
		             <input type="reset" value='Reset'>
		             <input type="submit" value='確定'>
		         </p>
		    </form>
    		<% } %>
		</article>
		<%@ include file="/subviews/footer.jsp" %>
	</body>

</html>