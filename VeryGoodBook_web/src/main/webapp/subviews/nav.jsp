<%@page import="uuu.gfs.entity.VIP"%>
<%@page import="uuu.gfs.entity.Customer"%>
<%@ page pageEncoding="UTF-8"%>
<!-- nav.jsp start -->
		<nav>
		<%
			Customer member = (Customer)session.getAttribute("member");
		%>
			<div class="nav-links">
				<a href="<%= request.getContextPath() %>/products_list.jsp">去逛逛</a>
			<% if(member==null){ %>
				<a href="<%= request.getContextPath() %>/login.jsp">會員登入</a>
				<a href="<%= request.getContextPath() %>/register.jsp">會員註冊</a>
			<% }else{ %>
				<a href="<%= request.getContextPath() %>/logout.do">登出</a>
			<% } %>
			</div>
			<div class="nav-member">
				<a class="cart-link" href="<%= request.getContextPath() %>/member/cart.jsp">
					<img src="<%= request.getContextPath() %>/images/cart_icon.png" alt="購物車">購物車<span class="qtySpan">${sessionScope.cart.getTotalQuantity()}</span>
				</a>
				<% if(member!=null){ %>
				<a class="member-link" href="<%= request.getContextPath() %>/member/profile.jsp"><%= member.getName() %></a>
				<span class="welcome">歡迎回來！</span>
				<% } %>
			</div>
		</nav>
<!-- nav.jsp end -->