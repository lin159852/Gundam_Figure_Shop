<%@page import="uuu.gfs.entity.Customer"%>
<%@ page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

	<head>
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<meta http-equiv="refresh" content="5; url=<%= request.getContextPath() %>/member/profile.jsp">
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
		<jsp:include page="/subviews/header.jsp">
			<jsp:param value="會籍已暫停" name="subHeader"/>
		</jsp:include>
		<%@ include file="/subviews/nav.jsp" %>
		<article>
			<h3><%= member!=null ? member.getName()+"您的會籍已暫時關閉，若想繼續購物請先恢復會籍。" : "不正確進入此頁" %></h3>
			<p>
				<span id="second">5</span>秒後將自動跳轉<a href="profile.jsp">回到個人頁面</a>
			</p>
		</article>
		<%@ include file="/subviews/footer.jsp" %>
	</body>

</html>