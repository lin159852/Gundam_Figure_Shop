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
			#poor {
				width: 800px;
				height: 600px;
				opacity: 0;
			}
		</style>
		<script src="/gfs/js/jquery.js"></script>
		<script>
			var countdown = 10;
			$(document).ready(initialize);
			function initialize() {
	            countDown();
	            setTimeout(fadeIn, 5000);
	        }
			function countDown() {
	            if (countdown > 0) {
	                $('#second').text(countdown);
	                countdown--;
	                setTimeout(countDown, 1000);
	            }
	        }
			function fadeIn() {
				$("#poor").animate({opacity: 1}, 2000);
			}
		</script>
	</head>

	<body>
		<jsp:include page="/subviews/header.jsp">
			<jsp:param value="退出會員" name="subHeader"/>
		</jsp:include>
		<%@ include file="/subviews/nav.jsp" %>
		<article>
			<h3>因為您答錯了做為一個鋼彈迷不應該答錯的問題，</h3>
			<h3>因此我們懷疑您可能是黃牛，您的帳號將被限制購買權限1小時。</h3>
			<h3>若因此買不到限量商品，我們只能說：</h3>
			<img src="/gfs/images/poor_you.png" id="poor" alt="Poor_You">
			<p>
				<span id="second">10</span>秒後將自動跳轉<a href="../">回到首頁</a>
			</p>
		</article>
		<%@ include file="/subviews/footer.jsp" %>
	</body>

</html>