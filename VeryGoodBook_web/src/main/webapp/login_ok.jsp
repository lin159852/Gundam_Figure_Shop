<%@page import="uuu.gfs.entity.Customer"%>
<%@ page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

	<head>
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<meta http-equiv="refresh" content="5; url=./">
		<title>鋼彈模型店</title>
		<link rel="stylesheet" href="<%= request.getContextPath() %>/css/gfs_main.css">
		<style>
		</style>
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
			<h2><a href="./"><span class="logo-mark">GFS</span><span class="logo-text">鋼彈模型店</span></a><sub>登入成功</sub></h2>
		</header>
		<%@ include file="/subviews/nav.jsp" %>
		<%
			//Customer member = (Customer)session.getAttribute("member");
			//out.print(session.getAttribute("member"));
			//out.print(member);
		%>
		<article>
			<h3><%= member!=null ? "歡迎光臨！"+member.getName()+"您好！" : "不正確進入此頁" %></h3>
			<p>
				<span id="second">5</span>秒後將自動跳轉<a href="./">回到首頁</a>
			</p>
		</article>
		<%@ include file="/subviews/footer.jsp" %>
	</body>

</html>