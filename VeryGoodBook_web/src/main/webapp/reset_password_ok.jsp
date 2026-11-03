<%@page import="uuu.gfs.entity.Customer"%>
<%@ page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

	<head>
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<meta http-equiv="refresh" content="5; url=login.jsp">
		<title>鋼彈模型店</title>
		<link rel="stylesheet" href="<%= request.getContextPath() %>/css/gfs_main.css">
		<script src="/gfs/js/jquery.js"></script>
		<script>
			var countdown = 5;
			$(document).ready(initialize);
			function initialize() {
	            countDown();
	        }
			function countDown() {
	            if (countdown > 0) {
	                $('#second').text(countdown);
	                countdown--;
	                setTimeout(countDown, 1000);
	            }
	        }
		</script>
	</head>

	<body>
		<header>
			<h2><a href="./">鋼彈模型店</a><sub>重設密碼成功</sub></h2>
			<hr>
		</header>
		<%@ include file="/subviews/nav.jsp" %>
		<article>
		<% String resetName = (String)request.getAttribute("resetName"); %>
			<h3><%= resetName!=null ? resetName+"您的密碼已重設成功！請使用新密碼登入" : "不正確進入此頁" %></h3>
			<p>
				<span id="second">5</span>秒後將自動跳轉<a href="login.jsp">前往會員登入</a>
			</p>
		</article>
		<%@ include file="/subviews/footer.jsp" %>
	</body>

</html>
