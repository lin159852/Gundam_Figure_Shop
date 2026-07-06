<%@page import="uuu.gfs.entity.Customer"%>
<%@page import="java.time.LocalDate"%>
<%@page import="uuu.gfs.entity.SpecialOffer"%>
<%@page import="uuu.gfs.entity.Product"%>
<%@page import="java.util.List"%>
<%@page import="uuu.gfs.service.ProductService"%>
<%@ page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

	<head>
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<title>鋼彈模型店</title>
		<link rel="stylesheet" href="<%= request.getContextPath() %>/css/gfs_main.css">
		<style>
		.productImg {
			width: 250px;
			height: 250px;
		}
		
		.productItem {
			display: inline-block;
		}
		
		
		</style>
	</head>

	<body>
		<jsp:include page="/subviews/header.jsp">
			<jsp:param value="去逛逛" name="subHeader"/>
		</jsp:include>
		<%@ include file="/subviews/nav.jsp" %>
		<article>
			<div class="navCategory">
				<a href="?">全部</a> | 
				<a href="?category=精品">精品</a> | 
				<a href="?category=景品">景品</a> | 
				<a href="?newest=newsIn7Days">新品</a> |
				<form action="products_list.jsp" id="priceForm" method="get">
				<input type="search" name="priceFrom" placeholder="請輸入下限" value="<%=request.getParameter("priceFrom")==null ? "" : request.getParameter("priceFrom")%>" required>～
				<input type="search" name="priceTo" placeholder="請輸入上限" value="<%=request.getParameter("priceTo")==null ? "" : request.getParameter("priceTo")%>" required>
				<input type="submit" value="查詢價格區間">
				</form>
			</div>
			<%
				String keyword = request.getParameter("keyword");
				String category = request.getParameter("category");
				String newest = request.getParameter("newest");
				String priceFrom = request.getParameter("priceFrom");
				String priceTo = request.getParameter("priceTo");
				int pF=0, pT=0;
				if(priceFrom!=null && priceTo!=null){
					pF = Integer.parseInt(priceFrom);
					pT = Integer.parseInt(priceTo);
				}
				
				ProductService pService = new ProductService();
				List<Product> list = null;
				if(keyword!=null && (keyword=keyword.trim()).length()>0){
					list = pService.getProductsByKeyword(keyword);
				} else if(category!=null){
					list = pService.getProductsByCategory(category);
				} else if(newest!=null){
					list = pService.getLatestArrivalProducts();
				} else if(priceFrom!=null && priceTo!=null){
					list = pService.getPriceRange(pF, pT);
				} else {
					list = pService.getAllProducts();
				}
				//out.println(list); 這條式子和下面那行相等
			%>
<%-- 			<%= list %> --%>
	
			<%if(list==null || list.size()==0){ %>
			<h3>查無商品資料</h3>
			<% } else { %>
			<div class="productList">
	
				<% for(int i=0 ; i<list.size() ; i++){ 
						Product p = list.get(i);
				%>
	
				<div class="productItem" id="<%= p.getId() %>">
					<a href="product_detail.jsp?productId=<%= p.getId() %>"><img class="productImg" src="<%= p.getPhotoUrl() %>"></a>
					<h4><a href="product_detail.jsp?productId=<%= p.getId() %>"><%= p.getName() %></a></h4>
					<div>
						<%= p instanceof SpecialOffer ? "優惠價:"+((SpecialOffer)p).getDiscountString() : "" %>
						<%= (int)p.getUnitPrice() %>元
					</div>
				</div>
	
				<% } %>
	
			</div>
			<% } %>
		</article>
		<%@ include file="/subviews/footer.jsp" %>
	</body>

</html>