<%@page import="uuu.gfs.entity.Customer"%>
<%@ page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

	<head>
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<meta http-equiv="refresh" content="10; url=<%= request.getContextPath() %>">
		<title>鋼彈模型店</title>
		<link rel="stylesheet" href="<%= request.getContextPath() %>/css/gfs_main.css">
		<style>
		</style>
		<script src="/gfs/js/jquery.js"></script>
		<script>
			var countdown = 10;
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
		<jsp:include page="/subviews/header.jsp">
			<jsp:param value="退出會員" name="subHeader"/>
		</jsp:include>
		<%@ include file="/subviews/nav.jsp" %>
		<article>
			<h3>很遺憾您離開了我們，若您未來仍希望於本公司購物，歡迎您再次加入，感謝您！</h3>
			<p>
				<span id="second">10</span>秒後將自動跳轉<a href="./">回到首頁</a>
			</p>
		</article>
		<%@ include file="/subviews/footer.jsp" %>
	</body>

</html>