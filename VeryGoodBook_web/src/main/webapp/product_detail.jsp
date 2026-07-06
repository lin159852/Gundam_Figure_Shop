<%@page import="uuu.gfs.entity.Spec"%>
<%@page import="uuu.gfs.entity.Customer"%>
<%@page import="uuu.gfs.entity.SpecialOffer"%>
<%@page import="uuu.gfs.entity.Product"%>
<%@page import="java.util.List"%>
<%@page import="uuu.gfs.service.ProductService"%>
<%@ page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

	<head>
		<meta charset="UTF-8">
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<title>產品明細</title>
		<link rel="stylesheet" href="<%= request.getContextPath() %>/css/gfs_main.css">
		<style>
		 	.productPhoto{vertical-align:top; width:50%; max-width:500px;} 
		 	.productData{display:inline-block; width:50%;} 
		 	.listPrice{text-decoration:line-through; color:gray;} 
		 	.discount, .unitPrice{color:red;} 
		 	.cartForm input[type=number]{width:3.5em;} 
		 	.productDesc{width:80%; margin:auto;} 
		 	.productIcon{width:36px}
		 	
		 	/* HIDE RADIO */
				[type=radio] { 
				  position: absolute;
				  opacity: 0;
				  width: 1;
				  height: 1;
				}
				
				/* IMAGE STYLES */
				[type=radio] + img {
				  cursor: pointer;
				}
				
				/* CHECKED STYLES */
				[type=radio]:checked + img {
				  border: 2px solid #f00;
				  border-radius: 3px;
				}
		</style>
		<script src="/gfs/js/jquery.js"></script>
		<script>
		$(document).ready(initProductDetail);
		function initProductDetail(){
			$("img.productIcon").click(changeProductPhotoBySpec);
			//$("select[name=color]").change(changeProductPhotoByColor); //往後移動到規格選擇後
		}
		function changeProductPhotoBySpec(){
			//alert("changeProductPhoto");
			//alert($("img.productPhoto").attr("src"));
			//alert($(this).attr("src"));
			var specName = $(this).attr("title");
			$("img.productPhoto").attr("src", $(this).attr("data-photo")); //代入data-photo的大圖資料
			$("span.specStock").text("，" + $(this).attr("title") + $(this).attr("data-stock") + "件"); //代入data-stock的資料及title屬性中的內容
			$("input[name=quantity]").attr("max", $(this).attr("data-stock"));
			
			//送出Ajax請求，取得對指定spec的color_list
			sendAjaxToGetColorList(specName);
		}
		function sendAjaxToGetColorList(specName){
			//alert("ajax to get " + specName);
			
			$.ajax({
				url: "get_colors_list_by_spec.jsp",
				method: "GET",
				data: {
					"productId":$("input[name=productId]").val(),
					"spec":specName
				}
			}).done(sendAjaxToGetColorListDoneHandler);
			  //.fail()
		}
		//callBack method
		function sendAjaxToGetColorListDoneHandler(result, status, xhr){
			//alert(result);
			
			//將result代入#specSelected
			$("#specSelected").html(result);
			$("select[name=color]").change(changeProductPhotoByColor);
		}
		function changeProductPhotoByColor(){
			//alert($("select[name=color] option:selected").attr("data-stock"));
			
			var selectedOption = $("select[name=color] option:selected");
			var listPrice = selectedOption.attr("data-listprice");
			var price = selectedOption.attr("data-price");
			var photo = selectedOption.attr("data-photo");
			var stock = selectedOption.attr("data-stock");
			
			console.log(listPrice, price, photo, stock); //testing
			$("span.listPrice").text(listPrice);
			$("span.unitPrice").text(price);
			if(photo.length>0)
				$("img.productPhoto").attr("src", photo); //代入data-photo的大圖資料
			
			$("input[name=quantity]").attr("max", stock);
		}
		</script>
	</head>

	<body>
		<jsp:include page="/subviews/header.jsp">
			<jsp:param value="商品資訊" name="subHeader"/>
		</jsp:include>
		<%@ include file="/subviews/nav.jsp" %>
		<article>
			<%
				String productId = request.getParameter("productId");
			
				ProductService pService = new ProductService();
				Product p = null;
				if(productId!=null && productId.length()>0){
					p = pService.getProductsById(productId);
				}
				if(p==null){
			%>
				<h3>查無產品</h3>
			<% }else{ %>		
			<div>
				<img class="productPhoto" src="<%= p.getPhotoUrl() %>">
				<div class="productData">
					<h3><%= p.getName() %></h3>
					<div>上架日期: <%= p.getReleaseDate() %></div>
					<% if(p instanceof SpecialOffer) {%>
					<div>定價: <span class='listPrice'><%= Math.round(((SpecialOffer)p).getListPrice()) %></span>元</div>
					<% }else{ %>
					<div>定價: <span><%= Math.round(p.getUnitPrice()) %></span>元</div>
					<% } %>
					<% if(p instanceof SpecialOffer) {%>
					<div>優惠價：<span class='discount'><%= p instanceof SpecialOffer?((SpecialOffer)p).getDiscountString():"" %></span> 
							   <span class="unitPrice"><%= Math.round(p.getUnitPrice()) %></span>元</div>
					<% } %>
					<div>庫存: <span class='stock'>共<%= p.getStock() %></span>件<span class="specStock"></span></div>
					<!-- 1產品->多規格->多顏色 -->
					<form class="cartForm" method="POST" action="add_to_cart.do" onsubmit="">
						<input type="hidden" name="productId" value="<%= p.getId() %>">
						<% if(!p.hasNoSpecs()){ %>
						<p id="specP">
							<label>型號:</label>
							<% for(int i = 0; i<p.sizeOfSpecs() ; i++){
								Spec spec = p.getSpecsList().get(i);	
							%>
							<label>
								<input type="radio" name="spec" value="<%= spec.getSpecName() %>" required>
								<img class="productIcon" src="<%= spec.getIconUrl()==null || spec.getIconUrl().length()==0 ? spec.getPhotoUrl() : spec.getIconUrl() %>" 
							  		alt="<%= spec.getSpecName() %>" title="<%= spec.getSpecName() %>" data-photo="<%= spec.getPhotoUrl() %>" data-stock="<%= spec.getStock() %>">
							</label>
							<% } %>
						</p>
						<% } %>
						<% if(p.getColorCount()>0){ %>
						<p>
							<label>顏色:</label>
							<span id="specSelected">請先選擇規格</span>
							<!-- 這段select移動到Ajax目標jsp去了 -->
						</p>
						<% } %>
						<p>
							<label>數量:</label>
							<input type="number" name="quantity" min=1 max=<%= p.getStock() %> required>
							<% if(member==null || member.getBanned()==0){ %>										
							<input type="submit" value="加入購物車" <%= member==null || (member.getStatus()!=0 && member.getStatus()!=1) ? "" : "disabled" %>>
							<% }else{ %>
							<div>停權期間無法購買商品</div>
							<% } %>
						</p>
					</form>				
				</div>			
			</div>
			<div>
				<hr>
				<p class="productDesc">
					<%= p.getDescription() %>	
				</p>
			</div>
			<% } %>
		</article>
		<%@ include file="/subviews/footer.jsp" %>
	</body>

</html>