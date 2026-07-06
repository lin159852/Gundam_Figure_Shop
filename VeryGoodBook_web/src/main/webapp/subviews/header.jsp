<%@ page pageEncoding="UTF-8"%>
<!-- header.jsp start -->
		<header>
			<h2>
				<a href="<%= request.getContextPath() %>"><img src="/gfs/images/logo1.jpg"></a>
				<sub><%= request.getParameter("subHeader")!=null ? request.getParameter("subHeader") : "" %></sub>
			</h2>
			<form action="<%= request.getContextPath() %>/products_list.jsp" id="searchForm" method="get">
				<input type="search" name="keyword" placeholder="請輸入關鍵字" value="<%=request.getParameter("keyword")==null ? "" : request.getParameter("keyword")%>">
				<input type="submit" value="搜尋">
			</form>
			<hr>
		</header>
<!-- header.jsp end -->