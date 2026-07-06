<%@page import="uuu.gfs.service.ProductService"%>
<%@page import="uuu.gfs.entity.SpecialOffer"%>
<%@page import="uuu.gfs.entity.CartItem"%>
<%@page import="uuu.gfs.entity.ShoppingCart"%>
<%@ page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
	<head>
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<title>鋼彈模型店</title>
		<link rel="stylesheet" href="<%= request.getContextPath() %>/css/gfs_main.css">
		<style type="text/css">
		#cart{
		font-family: Arial, Helvetica, sans-serif;
		border-collapse: collapse;
		width: 85%;margin: auto;
		}
		#cart td, #cart th {
		  border: 1px solid #ddd;
		  padding: 8px;
		}
		#cart tr:nth-child(even){background-color: #f2f2f2;}
		#cart tr:hover {background-color: #ddd;}
		#cart caption {
		  padding-top: 12px;
		  padding-bottom: 12px;		  
		  background-color: #04AA6D;
		  color: white;
		}
		tfoot input[type=submit]{float: right;}
		.iconPhoto{
			width:5%; height:5%;
		}
		.productData{
			float: left;
		}
		.stockDiv{
			font-size: smaller;
		}
		.listPriceDiv{
			color: gray;
			text-decoration: line-through;
		}
		.unitPriceSpan{
			color: blue;
			font-size: larger;
		}
		.productCategory {
    	  display: none;
		}
		</style>
		<script src="/gfs/js/jquery.js"></script>
		<script>
		$(document).ready(initialize);
		function initialize(){
			$("#updateCartInput").click(changeURL);
		}
		function changeURL(){
			$("form.orderDetailForm").attr("action", "update_cart.do");
		}
		
		
		
		$(document).ready(initFormAction);
		function initFormAction() {
			var isLuxuryItem = false;
			$(".productCategory").each(function(){
				if ($(this).text() === "精品") {
					isLuxuryItem = true;
					return false; //只要檢查到一個精品就退出each循環
				}
			});
			
			if(isLuxuryItem){
				$("#orderDetailForm").attr("action", "question.do");
			} else {
				$("#orderDetailForm").attr("action", "check_out.jsp");
			}
		}
		</script>
	</head>
	<body>
		<jsp:include page="/subviews/header.jsp">
			<jsp:param value="購物車" name="subHeader"/>
		</jsp:include>
		<%@ include file="/subviews/nav.jsp" %>
		<article>
<%-- 		${sessionScope.cart} --%>
			<%
				ShoppingCart cart = (ShoppingCart)session.getAttribute("cart");
				if(cart==null){
			%>
			<h2>購物車是空的</h2>
			<% }else{ 
				cart.setMember(member);
			%>
			<p>${stock_shortage_error}</p>
			<% session.removeAttribute("stock_shortage_error"); %>
			<form id="orderDetailForm" class="orderDetailForm" action="check_out.jsp" method="POST">
				<table id="cart">
				<caption>購物明細</caption>
					<thead>
						<tr>
							<th>編號</th>
							<th>商品名稱</th>
							<th>價格</th>
							<th>數量</th>
							<th>小計</th>
							<th>移除</th>
						</tr>
					</thead>
					<tbody>
						<% 
							ProductService pService = new ProductService();
							for(CartItem cartItem : cart.getCartItemSet()){
								int stock = pService.getStockByProductIdSpecNameColorName(cartItem.getProductId(), cartItem.getSpecName(), cartItem.getColorName());
								cartItem.setStock(stock);
						%>
						<tr>
							<td><%= cartItem.getProductId() %></td>
							<td>
								<img class="iconPhoto" src="<%= cartItem.isAbsUrl()?"":"../" %><%= cartItem.getPhotoUrl() %>">
								<div class="productData">
									<div><a href="../product_detail.jsp?productId=<%=cartItem.getProductId()%>"><%= cartItem.getProductName() %></a></div>
									<div><%= cartItem.getSpecName() %> <%= cartItem.getColorName() %></div>
									<div class="stockDiv">庫存<%= cartItem.getStock() %>件</div>
									<div class="productCategory"><%= cartItem.getProductCategory() %></div>
								</div>
							</td>
							<td>
								<% if(cartItem.getTheProduct() instanceof SpecialOffer){ %>
								<div class="listPriceDiv"><%= cartItem.getListPrice() %>元</div>
								<% } %>
								<div><%= cartItem.getDiscountString() %><span class="unitPriceSpan"><%= cartItem.getUnitPrice() %>元</span></div>
							</td>
							<td><input type="number" name="quantity<%= cartItem.hashCode() %>" max="<%= cartItem.getStock()==0?0:cartItem.getStock() %>" min="<%= cartItem.getStock()==0?0:0 %>" value="<%= cart.getQuantity(cartItem) %>" required></td>
							<td><%= Math.round(cart.getAmount(cartItem)) %></td>
							<td><input type="checkbox" name="delete<%= cartItem.hashCode() %>" value="移除"></td>
						</tr>
						<% } %>
					</tbody>
					<tfoot>
						<tr>
							<td colspan="3">共<%= cart.size() %>項</td>
							<td>共<%= cart.getTotalQuantity() %>件</td>
							<td colspan="2">總計<%= Math.round(cart.getTotalAmount()) %>元</td>
						</tr>
						<tr>
							<td colspan="1">
								<a href="../products_list.jsp"><input type="button" value="回商城"></a>
							</td>
							<td colspan="3">
								<input type="submit" value="修改購物車" id="updateCartInput">
							</td>
							<td colspan="2">
								<input type="submit" value="去結帳">
							</td>
						</tr>
					</tfoot>
				</table>
			</form>
			<% } %>
		</article>
		<%@ include file="/subviews/footer.jsp" %>
	</body>
</html>