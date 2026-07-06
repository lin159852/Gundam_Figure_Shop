<%@page import="java.util.Date"%>
<%@ page pageEncoding="UTF-8" buffer="1kb" autoFlush="false"%> <%--預設8kb, 預設true, 沒事別亂改--%>
<!DOCTYPE html>
<html>
	<head>
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<title>隱含變數</title>
		<style>
			p label{color: blue;}
		</style>
	</head>
	<body>
		<h2>隱含變數</h2>
		<hr>
		
		<h3>request</h3>
		<hr>
		<p>
			<label>request.getMethod():</label><%= request.getMethod() %>
		</p>
		<p>
			<label>request.getRequestURL():</label><%= request.getRequestURL() %>
		</p>
		<p>
			<label>request.getProtocol():</label><%= request.getProtocol() %>
		</p>
		
		<br>
		
		<p>
			<label>request.getLocalAddr():</label><%= request.getLocalAddr() %>
		</p>
		<p>
			<label>request.getLocalName():</label><%= request.getLocalName() %>
		</p>
		<p>
			<label>request.getLocalPort():</label><%= request.getLocalPort() %>
		</p>
		
		<br>
		
		<p>
			<label>request.getRemoteAddr():</label><%= request.getRemoteAddr() %>
		</p>
		<p>
			<label>request.getRemoteHost():</label><%= request.getRemoteHost() %>
		</p>
		<p>
			<label>request.getRemotePort():</label><%= request.getRemotePort() %>
		</p>
		
		<br>
		
		<% out.flush(); %>
		<% Thread.sleep(1*1000); %>
		
		<p>
			<label>request.getContextPath():</label><%= request.getContextPath() %>
		</p>
		<p>
			<label>request.getRequestURI():</label><%= request.getRequestURI() %>
		</p>
		
		<br>
		
		<span>測試以下指令必須使用url:</span><a href="?test=100&test2=200">?test=100&test2=200</a>
		<p>
			<label>request.getQueryString():</label><%= request.getQueryString() %>
		</p>
		<p>
			<label>request.getParameter("test"):</label><%= request.getParameter("test") %>
		</p>
		<p>
			<label>request.getParameter("test2"):</label><%= request.getParameter("test2") %>
		</p>
		<p>
			<label>request.getParameter("test3"):</label><%= request.getParameter("test3") %>
		</p>
		<p>
			<label>request.getParameter("test4"):</label><%= request.getParameter("test4") %>
		</p>
		
		<br>
		
		<% out.flush(); %>
		<% Thread.sleep(1*1000); %>
		
		<p>request中的headers:<br>
			<label>request.getHeader("user-agent"):</label><%= request.getHeader("user-agent") %><br>
			<label>request.getHeader("accept-language"):</label><%= request.getHeader("accept-language") %>
		</p>
		<p>
			<form method="POST">
				<input name="test3" placeholder="請輸入第一筆資料"><br>
				<input name="test4" placeholder="請輸入第二筆資料"><input type="submit" value="送出">
			</form>
		</p>
		<p>
		<label>response.getBufferSize():</label><%= response.getBufferSize() %>
		</p>
		<p>
		<label>out.getBufferSize():</label><%= out.getBufferSize() %>
		</p>
		<hr>
		<h3>session</h3>
		<hr>
		<p>
			<label>session id:</label><%= session.getId() %>
		</p>
		<p>
			<label>session timeout(sec):</label><%= session.getMaxInactiveInterval() %> sec
		</p>
		<p>
			<label>session CreationTime:</label><%= new Date(session.getCreationTime()) %>
		</p>
		<p>
			<label>session LastAccessedTime:</label><%= new Date(session.getLastAccessedTime()) %>
		</p>
	</body>
</html>