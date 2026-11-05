<%-- 忘記密碼功能第2步的表單頁: 使用者點信中連結、經ResetPasswordServlet doGet()驗證token有效後forward到此輸入新密碼 --%>
<%@page import="uuu.gfs.entity.Customer"%>
<%@page import="java.util.List"%>
<%@ page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

	<head>
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<title>鋼彈模型店</title>
		<link rel="stylesheet" href="<%= request.getContextPath() %>/css/gfs_main.css"> <%-- 共用樣式表 --%>
		<style type="text/css">
		#memberForm p > label:first-child { min-width: 6em; } /* 對齊表單label寬度(「再次輸入」字較多所以比login寬) */
		</style>
		<script type="text/javascript">
					//勾選「顯示密碼」時把兩個密碼欄位切換成明文，取消勾選切回密碼點點(與login.jsp相同的功能)
					function showPassword(){
						password.type=(displayPwdCheckBox.checked ? "text" : "password"); //顯示密碼
						password2.type=(displayPwdCheckBox.checked ? "text" : "password");
					}
		</script>
	</head>
	<body>
		<%-- 共用頁首，subHeader參數讓頁首副標題顯示「重設密碼」 --%>
		<jsp:include page="/subviews/header.jsp">
			<jsp:param value="重設密碼" name="subHeader"/>
		</jsp:include>
		<%@ include file="/subviews/nav.jsp" %> <%-- 共用導覽列 --%>
		<article>
		<%-- ResetPasswordServlet doPost()驗證失敗時會把錯誤清單放入request scope的"errors"，在此顯示 --%>
		<% List<String> errors = (List<String>)request.getAttribute("errors"); %>
		<P class="errorsList"><%= errors!=null ? errors : "" %></P>
		<%
			//token由ResetPasswordServlet以request attribute傳入(doGet檢查信中連結通過、或doPost重設失敗保留給表單重送)
			String token = (String)request.getAttribute("token");
			if(token!=null && token.trim().length()>0){ //有token才顯示表單
		%>
			<div class="login">
				<%-- method=POST送到ResetPasswordServlet(/reset_password.do)的doPost()處理 --%>
				<form id="memberForm" class="form-card" action="reset_password.do" method="POST">
					<h3 class="form-title">重設密碼</h3>
					<%-- 重點: token藏在hidden欄位跟著表單送回，doPost()才能知道是哪一位會員要重設密碼 --%>
					<input type="hidden" name="token" value="<%= token %>">
					<p>
						<%-- 4~20字元限制對應customers資料表password欄位varchar(20) --%>
						<label>新密碼：</label><input type="password" id="password" name="password" placeholder="請輸入新密碼(4~20字元)" required>
					</p>
					<p>
						<%-- 要求再輸入一次，由doPost()檢查兩次相同，防止打錯字把密碼改成自己也不知道的值 --%>
						<label>再次輸入：</label><input type="password" id="password2" name="password2" placeholder="請再次輸入新密碼" required>
						<input type="checkbox" id="displayPwdCheckBox" onchange="showPassword()"><label>顯示密碼</label>
					</p>
					<input type="submit" value="確認重設密碼">
				</form>
			</div>
		<% }else{ %> <%-- 沒有token: 使用者直接打網址進來，顯示導引訊息而不顯示表單 --%>
			<h3>請由重設密碼信中的連結進入此頁</h3>
			<p>
				尚未申請重設密碼嗎？請前往<a href="forgot_password.jsp">忘記密碼</a>頁面申請。
			</p>
		<% } %>
		</article>
		<%@ include file="/subviews/footer.jsp" %> <%-- 共用頁尾 --%>

	</body>

</html>
