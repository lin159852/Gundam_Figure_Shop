<%@ page import="uuu.gfs.entity.Order"%>
<%@ page import="java.util.List"%>
<%@ page import="uuu.gfs.service.OrderService"%>
<%@ page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

	<head>
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<title>鋼彈模型店</title>
		<link rel="stylesheet" href="<%= request.getContextPath() %>/css/gfs_main.css">
		<style>
			article form, #ordersList{width:85%;margin: auto;text-align: center;}
			#ordersList caption{padding-top:1em;font-size:larger;font-weight: bold}
			#ordersList th, #ordersList td{padding: 5px}
			#ordersList thead th{box-shadow: gray 1px 1px 3px;background-color: orange;color:beige}
		</style>
		<script src="/gfs/js/jquery.js"></script>
	</head>

	<body>
		<jsp:include page="/subviews/header.jsp">
			<jsp:param value="歷史訂單" name="subHeader"/>
		</jsp:include>
		<%@ include file="/subviews/nav.jsp" %>
		<article>
		<%
			String range = request.getParameter("range");
			OrderService oService = new OrderService();
			
			List<Order> list = null;
			if(range!=null && range.matches("\\d+")){
				list = oService.getOrdersHistory(member, Integer.parseInt(range));
			}else{
				list = oService.getOrdersHistory(member);
			}
		%>
			<form>
				<label>選擇日期範圍:</label>
				<select id="rangeSelect" name="range" >
					<option value="1">一個月內</option>
					<option value="3">三個月內</option>
					<option value="6">六個月內</option>
					<option value="12">一年內</option>
					<option value="24">兩年內</option>				
				</select>
				<input type="submit" value="查詢訂單">
			</form>		
			<table id="ordersList">
				<caption>歷史訂單</caption>			
				<thead>
					<tr>
						<th>訂單編號</th><th>訂購日期時間</th>
							<th>狀態</th><th>總金額</th><th>付款</th><th>取貨</th><th>(含運)總金額</th>
					</tr>
				</thead>			
				<tbody>
					<% if(list!=null && list.size()>0) {%>
						<%for(Order order:list) {%>
					<tr>
						<td><a href="order.jsp?orderId=<%=order.getId() %>"><%=order.getIdString(request.getContextPath()) %></a></td>
						<td><%= order.getCreatedDate() %> <%= order.getCreatedTime() %></td>
						<td><%= order.getTradeStatus()==2?"已付款":"已付款" %></td>
						<td><%= order.getTotalAmount() %>元</td>
						<td><%= order.getPaymentType().getDescription() %> <%= order.getPaymentFee()>0?order.getPaymentFee():"" %></td>
						<td><%= order.getShippingType().getDescription() %> <%= order.getShippingFee()>0?order.getShippingFee():"" %></td>
						<td><%= order.getTotalAmount()+order.getPaymentFee()+order.getShippingFee() %>元</td>
					</tr>
						<% } %>
					<% }else{ %>
					<tr>
						<td colspan="7">查無此範圍的歷史訂單</td>					
					</tr>
					<%}%>
				</tbody>
			</table>
		</article>
		<%@ include file="/subviews/footer.jsp" %>
		<script>
		<%if(range!=null){%>
			<%
				switch(range) {
				case "1":case "3":case "6":case "12":case "24": break;
				default:
					range="1";
				}			
			%>
			
			$("#rangeSelect").val(<%= range%>);
				
		<%}%>
		</script>
	</body>

</html>