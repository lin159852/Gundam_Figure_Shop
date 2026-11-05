<%@page import="uuu.gfs.entity.PaymentType"%>
<%@ page import="uuu.gfs.entity.OrderItem"%>
<%@ page import="uuu.gfs.entity.Order"%>
<%@ page import="uuu.gfs.service.OrderService"%>
<%@ page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

	<head>
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<title>鋼彈模型店</title>
		<link rel="stylesheet" href="<%= request.getContextPath() %>/css/gfs_main.css">
		<style>
			#orderDiv { width: min(680px, 100%); margin: 0 auto 1.5em; background: var(--panel);
				border: 1px solid var(--line); border-radius: var(--radius);
				padding: 1.3em 1.8em; box-shadow: var(--shadow); }
			#orderDiv label { color: var(--dim); margin-right: .3em; }
			#orderDiv h3 { color: var(--gold); margin-bottom: 0; }
			#orderDiv fieldset div, #orderDiv fieldset { margin-top: .4em; }
			#orderItemTable { width: min(900px, 100%); }
			#orderItemTable td { text-align: center; }
			#orderItemTable td:nth-child(2) { text-align: left; }
			#orderItemTable tbody img { width: 44px; height: 44px; object-fit: cover;
				border-radius: 6px; float: left; margin-right: .6em; background: var(--bg-2); }
			#orderItemTable tbody div.productdata { float: left; }
		</style>
	</head>

	<body>
		<jsp:include page="/subviews/header.jsp">
			<jsp:param value="檢視訂單" name="subHeader"/>
		</jsp:include>
		<%@ include file="/subviews/nav.jsp" %>
		<article>
		<%
			String orderId = request.getParameter("orderId");
			OrderService oService = new OrderService();
			Order order = null;
			if(orderId!=null){
				order = oService.getOrderById(member, orderId);
			}
		%>
<%-- 		<%=order %> --%>
		<% if(order==null) {%>
			<h3>查無此訂單</h3>
		<%}else{ %>
			<div id="orderDiv">
				<div>
					<div>
						<label>訂單編號:</label> <%=order.getIdString(request.getContextPath()) %>
						<label>狀態:</label> <%= order.getTradeStatusString() %> <%-- 依trade_status顯示(新訂單、已轉帳、已付款...)，以前寫死成"已付款" --%>
					</div>
					<div>
						<label>下單時間:</label> <%= order.getCreatedDate() %> <%= order.getCreatedTime() %> 
					</div>
					<div>
						<label>付款/貨運:</label> <%= order.getPaymentType().getDescription() %> <%= order.getShippingType().getDescription() %>
						<% if(PaymentType.ATM==order.getPaymentType() && order.getTradeStatus()==0){ %>
						<a href='atm_transfered.jsp?orderId=<%= order.getId()%>'>已轉帳通知</a>
						<% } %>
					</div>				
					<h3>總金額(含物流費): <%=order.getTotalAmountWithFee() %>元</h3>
				</div>
				<fieldset>
					<legend>收件人</legend>
					<label>姓名</label><input readonly value="<%=order.getRecipientName() %>">
					<label>email</label><input readonly value="<%=order.getRecipientEmail() %>">
					<label>手機</label><input readonly value="<%=order.getRecipientPhone() %>">
					<label>地址</label><input readonly value="<%=order.getShippingAddress() %>">
				</fieldset>
			</div>
			<table id="orderItemTable">
				<caption>訂單明細</caption>
				<thead>
					<tr>
						<th>產品編號</th>
						<th>產品名稱/規格/顏色</th>
						<th>價格</th>
						<th>數量</th>
						<th>小計</th>						
					</tr>
				</thead>
				<tbody>
					<% for(OrderItem orderItem:order.getOrderItemsSet()) {%>	
					<tr>
						<td><%= orderItem.getProductId() %></td>
						<td>
							<img src="<%= orderItem.isAbsUrl()?"":"../" %><%= orderItem.getPhotoUrl() %>"> <%-- 這頁在/member/底下，相對路徑的照片要加../(同cart.jsp) --%>
							<div class=productdata><%= orderItem.getProductName() %>
												<br><%= orderItem.getSpecName() %>
												<br><%= orderItem.getColorName() %></div>
						</td>
						<td> <%= orderItem.getTradePrice() %>元</td>
						<td><%= orderItem.getQuantity() %></td>
						<td> <%= orderItem.getAmount() %>元</td>						
					</tr>
					<% } %>
				</body>
			</table>
			<%} %>
		</article>
		<%@ include file="/subviews/footer.jsp" %>
	</body>

</html>