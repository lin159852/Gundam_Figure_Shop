<%@page import="uuu.gfs.entity.VIP"%>
<%@page import="uuu.gfs.entity.Customer"%>
<%@ page pageEncoding="UTF-8"%>
<!-- nav.jsp start -->
		<nav>
		<%
			Customer member = (Customer)session.getAttribute("member");
		%>
			<a href="<%= request.getContextPath() %>/products_list.jsp">去逛逛</a> |
		<% if(member==null){ %>
			<a href="<%= request.getContextPath() %>/login.jsp">會員登入</a> |
			<a href="<%= request.getContextPath() %>/register.jsp">會員註冊</a> |
		<% }else{ %>
			<a href="<%= request.getContextPath() %>/logout.do">登出</a> |
		<% } %>
			<div style="float: right;">
				<a href="<%= request.getContextPath() %>/member/cart.jsp">購物車<img src="<%= request.getContextPath() %>/images/cart_icon.png" style="width:24px;height:24px;"></a>
				${cart!=null?"(":""}<span class="qtySpan">${sessionScope.cart.getTotalQuantity()}</span>${requestScope.cart!=null?")":""}
				<a href="<%= request.getContextPath() %>/member/profile.jsp"><%= member!=null ? member.getName() : "" %></a>
				<span><%= member!=null ? "歡迎回來！" : "" %></span>
			</div>
			<hr>
		</nav>
<!-- nav.jsp end -->