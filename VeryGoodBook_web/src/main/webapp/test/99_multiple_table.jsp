<%@ page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
	<head>
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<title>99乘法表</title>
		<style type="text/css">
		#table99{
		font-family: Arial, Helvetica, sans-serif;
		border-collapse: collapse;
		width: 85%;margin: auto;
		}
		#table99 td, #table99 th {
		  border: 1px solid #ddd;
		  padding: 8px;
		}
		#table99 tr:nth-child(even){background-color: #f2f2f2;}
		#table99 tr:hover {background-color: #ddd;}
		#table99 caption {
		  padding-top: 12px;
		  padding-bottom: 12px;		  
		  background-color: #04AA6D;
		  color: white;
		}
		</style>
	</head>
	<body>
		<table id="table99">
		<caption>99乘法表</caption>
		<% for(int i=1 ; i<10 ; i++){%>
			<tr>
			<% for(int j=1 ; j<10 ; j++){%>
				<td><%=i%>*<%=j%>=<%=i*j%></td>
			<% } %>
			</tr>
		<% } %>
		</table>
	</body>
</html>