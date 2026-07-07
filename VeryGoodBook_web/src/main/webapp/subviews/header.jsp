<%@ page pageEncoding="UTF-8"%>
<!-- header.jsp start -->
		<header>
			<h2>
				<a href="<%= request.getContextPath() %>">
					<span class="logo-mark">GFS</span>
					<span class="logo-text">鋼彈模型店</span>
				</a>
				<sub><%= request.getParameter("subHeader")!=null ? request.getParameter("subHeader") : "" %></sub>
			</h2>
			<form action="<%= request.getContextPath() %>/products_list.jsp" id="searchForm" method="get">
				<input type="search" name="keyword" placeholder="搜尋機體、商品關鍵字…" value="<%=request.getParameter("keyword")==null ? "" : request.getParameter("keyword")%>">
				<input type="submit" value="搜尋">
			</form>
		</header>
<!-- header.jsp end -->