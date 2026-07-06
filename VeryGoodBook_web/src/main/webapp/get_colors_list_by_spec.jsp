<%@page import="uuu.gfs.entity.Color"%>
<%@page import="java.util.ArrayList"%>
<%@page import="java.util.List"%>
<%@page import="uuu.gfs.service.ProductService"%>
<%@ page pageEncoding="UTF-8"%>
<%
	String productId = request.getParameter("productId");
	String specName = request.getParameter("spec");
	
	ProductService pService = new ProductService();
	List<Color> list = null;
	list = pService.getColorsListByIdAndSpecName(productId, specName);
	if(list!=null && list.size()>0){
%>
	<select name="color" required>
		<option value="">請選擇</option>
		<% for(int i=0 ; i<list.size() ; i++){
			Color color = list.get(i);%>
		<option value="<%= color.getColorName() %>" data-stock="<%= color.getStock() %>" data-photo="" data-listPrice="<%= color.getListPrice() %>" data-price="<%= color.getPrice() %>"><%= color.getColorName() %><%= color.getStock() %></option>
		<% } %>
	</select>
<% }else{ %>
<p>無顏色選項</p>
<% } %>
<%--= list --%>