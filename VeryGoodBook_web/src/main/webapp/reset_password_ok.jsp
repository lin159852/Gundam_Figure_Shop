<%-- 忘記密碼功能的重設成功頁: ResetPasswordServlet doPost()更新密碼成功後forward到此，5秒後自動跳轉登入頁(仿register_ok.jsp) --%>
<%@page import="uuu.gfs.entity.Customer"%>
<%@ page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

	<head>
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<meta http-equiv="refresh" content="5; url=login.jsp"> <%-- 5秒後自動跳轉到登入頁讓會員用新密碼登入 --%>
		<title>鋼彈模型店</title>
		<link rel="stylesheet" href="<%= request.getContextPath() %>/css/gfs_main.css"> <%-- 共用樣式表 --%>
		<script src="/gfs/js/jquery.js"></script> <%-- 倒數計時使用jQuery(與register_ok.jsp相同寫法) --%>
		<script>
			var countdown = 5; //倒數秒數，與meta refresh的5秒一致
			$(document).ready(initialize); //頁面載入完成後開始倒數
			function initialize() {
	            countDown();
	        }
			function countDown() {
	            if (countdown > 0) {
	                $('#second').text(countdown);    //把剩餘秒數顯示到<span id="second">
	                countdown--;                     //每秒減1
	                setTimeout(countDown, 1000);     //1秒後再呼叫自己
	            }
	        }
		</script>
	</head>

	<body>
		<header>
			<h2><a href="./">鋼彈模型店</a><sub>重設密碼成功</sub></h2> <%-- 此頁仿register_ok.jsp使用簡易header --%>
			<hr>
		</header>
		<%@ include file="/subviews/nav.jsp" %> <%-- 共用導覽列 --%>
		<article>
		<%-- resetName由ResetPasswordServlet成功時放入request scope；直接打網址進來的人沒有此值，顯示「不正確進入此頁」 --%>
		<% String resetName = (String)request.getAttribute("resetName"); %>
			<h3><%= resetName!=null ? resetName+"您的密碼已重設成功！請使用新密碼登入" : "不正確進入此頁" %></h3>
			<p>
				<span id="second">5</span>秒後將自動跳轉<a href="login.jsp">前往會員登入</a> <%-- 等不及自動跳轉也可直接點連結 --%>
			</p>
		</article>
		<%@ include file="/subviews/footer.jsp" %> <%-- 共用頁尾 --%>
	</body>

</html>
