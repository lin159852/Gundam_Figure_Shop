<%@page import="uuu.gfs.entity.PaymentType"%>
<%@page import="uuu.gfs.entity.ShippingType"%>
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
		<style>
			details { width: min(900px, 100%); margin: 0 auto 1.5em; }
			summary { font-size: larger; text-align: center; }
			#cartTable td { text-align: center; }
			#cartTable td:nth-child(2) { text-align: left; }
			.iconPhoto { width: 45px; height: 45px; object-fit: cover; border-radius: 6px;
				margin-right: .6em; float: left; background: var(--bg-2); }
			.productData { float: left; text-align: left; }
			.stockDiv { font-size: smaller; color: var(--dim); }
			.listPriceDiv { color: var(--dim); text-decoration: line-through; }
			.unitPriceSpan { color: var(--gold); font-weight: 700; font-size: larger; }
			#errorsP { color: #ffb4b4; text-align: center; }
			#checkOutForm { width: min(680px, 100%); margin: auto; background: var(--panel);
				border: 1px solid var(--line); border-radius: var(--radius);
				padding: 1.5em 2em; box-shadow: var(--shadow); }
			#checkOutForm > select { margin: 0 .6em .8em 0; }
			#checkOutForm fieldset div { display: flex; align-items: center; gap: .6em; margin: .7em 0; }
			#checkOutForm fieldset label { min-width: 4em; text-align: right; }
			#checkOutForm fieldset div input:not([type=button]) { flex: 1; min-width: 0; }
			#checkOutForm > span { display: block; text-align: right; margin: .8em 0 .5em;
				color: var(--gold); font-weight: 900; font-size: 1.15rem; }
			#checkOutForm input[type=submit] { width: 100%; padding: .7em; }
		</style>
		<script src="/gfs/js/jquery.js"></script>
		<script>
			$(init);
			function init(){
				<% if("POST".equals(request.getMethod())){ %>
				repopulateFormData();
				$("select[name=shippingType]").trigger("change");
				$("select[name=paymentType]").trigger("change");
			}
			function repopulateFormData() {
				$("select[name=shippingType]").val("${param.shippingType}");
				$("select[name=paymentType]").val("${param.paymentType}");
				$("input[name=recipientName]").val("${param.recipientName}");
				$("input[name=recipientEmail]").val("${param.recipientEmail}");
				$("input[name=recipientPhone]").val("${param.recipientPhone}");
				$("input[name=shippingAddress]").val("${param.shippingAddress}");
				<% } %>
			}
		</script>
	</head>
	<body>
		<jsp:include page="/subviews/header.jsp">
			<jsp:param value="我要結帳" name="subHeader"/>
		</jsp:include>
		<%@ include file="/subviews/nav.jsp" %>
		<article>
<%-- 		${sessionScope.cart} --%>
			<%
				ShoppingCart cart = (ShoppingCart)session.getAttribute("cart");
				String key = (String)session.getAttribute("key");
				
				boolean hasLuxuryItem = false;
				for(CartItem cartItem : cart.getCartItemSet()){
					if(cartItem.getProductCategory().equals("精品")) {
						hasLuxuryItem = true;
						break;
					}
				}
				
				if(cart==null){
			%>
			<h2>購物車是空的</h2>
			<% }else if(key==null && hasLuxuryItem){ %>
			<h2>您不具備購買資格，請循正常管道進行購買</h2>
			<% }else{ %>
			<details>
				<summary>訂單明細(<%= cart.size() %>項, <%= cart.getTotalQuantity() %>件, 總金額:<%= Math.round(cart.getTotalAmount()) %>元)</summary>
				<table id="cartTable">
				<caption>購物明細</caption>
					<thead>
						<tr>
							<th>編號</th>
							<th>商品名稱</th>
							<th>價格</th>
							<th>數量</th>
							<th>小計</th>
						</tr>
					</thead>
					<tbody>
						<% for(CartItem cartItem : cart.getCartItemSet()){ %>
						<tr>
							<td><%= cartItem.getProductId() %></td>
							<td>
								<img class="iconPhoto" src="<%= cartItem.isAbsUrl()?"":"../" %><%= cartItem.getPhotoUrl() %>">
								<div class="productData">
									<div><a href="../product_detail.jsp?productId=<%=cartItem.getProductId()%>"><%= cartItem.getProductName() %></a></div>
									<div><%= cartItem.getSpecName() %> <%= cartItem.getColorName() %></div>
									<div class="stockDiv">庫存<%= cartItem.getStock() %>件</div>
								</div>
							</td>
							<td>
								<% if(cartItem.getTheProduct() instanceof SpecialOffer){ %>
								<div class="listPriceDiv"><%= cartItem.getListPrice() %>元</div>
								<% } %>
								<div><%= cartItem.getDiscountString() %><span class="unitPriceSpan"><%= cartItem.getUnitPrice() %>元</span></div>
							</td>
							<td><%= cart.getQuantity(cartItem) %></td>
							<td><%= Math.round(cart.getAmount(cartItem)) %></td>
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
								<input type="button" value="回商城" onclick="location.href='../products_list.jsp';">
							</td>
						</tr>
					</tfoot>
				</table>
			</details>
			<p id="errorsP">${requestScope.errors}</p>
			<form action="check_out.do" id="checkOutForm" method="POST">
				<select name="paymentType" required>
					<option value="">請選擇付款方式</option>
					<% for(PaymentType payType:PaymentType.values()){ %>
					<option value="<%= payType.name() %>" data-fee="<%= payType.getFee() %>"><%= payType %></option>
					<% } %>
				</select>
				<select name="shippingType" required>
					<option value="">請選擇貨運方式</option>
					<% for(ShippingType shType:ShippingType.values()){ %>
					<option value="<%= shType.name() %>" data-fee="<%= shType.getFee() %>"><%= shType %></option>
					<% } %>
				</select>
				<fieldset>
					<legend>收件人：</legend>
					<input type="button" value="同訂購人" onclick="copyMember()">
					<div>
						<label>姓名：</label>
						<input name="recipientName" required>
					</div>
					<div>
						<label>Email：</label>
						<input name="recipientEmail" required>
					</div>
					<div>
						<label>手機：</label>
						<input name="recipientPhone" required>
					</div>
					<div>
						<label>地址：</label>
						<input name="shippingAddress" required>
						<input type="button" value="選擇超商" onclick="goEZShip()">
					</div>
				</fieldset>
				<span>總計<span><%= Math.round(cart.getTotalAmount()) %></span>元</span>
				<input type="submit" value="送出訂單">
			</form>
			<% } %>
			<a href="https://developers.opay.tw/aiocreditcard/createorder">https://developers.opay.tw/aiocreditcard/createorder</a>
		</article>
		<%@ include file="/subviews/footer.jsp" %>
		<script>
			function copyMember(){
				$("input[name=recipientName]").val("<%=member.getName()%>");
				$("input[name=recipientEmail]").val("<%=member.getEmail()%>");
				$("input[name=recipientPhone]").val("<%=member.getPhone()%>");
				$("input[name=shippingAddress]").val("<%=member.getAddress()%>");
			}
			function goEZShip() {//前往EZShip選擇門市
// 	            if (confirm("Go EZShip前，你的網址已經改用ip Address了嗎?")) {
// 	                alert("出發至EZShip[選擇超商]");
// 	             } else {
// 	                alert("快改網址!並重新登入與購買");
// 	                return;
// 	             }

	            //去除文字欄位資料前後的多餘空白
		           $("input[name=recipientName]").val($("input[name=recipientName]").val().trim());
		           $("input[name=recipientEmail]").val($("input[name=recipientEmail]").val().trim());
		           $("input[name=recipientPhone]").val($("input[name=recipientPhone]").val().trim());
		           $("input[name=shippingAddress]").val($("input[name=shippingAddress]").val().trim());

	            var protocol = "https"; //之後務必要改成https
	            var ipAddress = "<%= java.net.InetAddress.getLocalHost().getHostAddress() %>";
	            var url = protocol + "://" + ipAddress + ":" + location.port + "<%= request.getContextPath() %>/member/ezship_callback.jsp";
	            $("#rtURL").val(url);

	        		//$("#webPara").val($("form[action='check_out.do']").serialize());
	            $("#webPara").val($("#checkOutForm").serialize());
	            //alert('現在網址不得為[locolhost]: '+url); //測試用，測試完畢後請將此行comment
	            //alert($("#webPara").val()) //測試用，測試完畢後請將此行comment

	            $("#ezForm").submit(); 
	        }
		</script>
		<!-- EZShip規格要傳遞的Form Data -->
        <form id="ezForm" method="POST" name="simulation_from" action="https://map.ezship.com.tw/ezship_map_web.jsp" > 
            <input type="hidden" name="suID"  value="test@vgb.com"> <!-- 業主在 ezShip 使用的帳號, 隨便寫 -->       
            <input type="hidden" name="processID" value="VGB202107050000005"> <!-- 購物網站自行產生之訂單編號, 隨便寫 -->
            <input type="hidden" name="stCate"  value=""> <!-- 取件門市通路代號 -->        
            <input type="hidden" name="stCode"  value=""> <!-- 取件門市代號 -->        
            <input type="hidden" name="rtURL" id="rtURL" value=""> <!-- 回傳路徑及程式名稱 -->
            <input type="hidden" id="webPara" name="webPara" value=""> <!-- 結帳網頁中checkOutForm中的輸入欄位資料。ezShip將原值回傳，才能帶回結帳網頁 -->
        </form>
		<!-- ezship程式 end -->
	</body>
</html>