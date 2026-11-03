<%@page import="uuu.gfs.entity.Customer"%>
<%@page import="java.util.List"%>
<%@ page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

	<head>
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<title>鋼彈模型店</title>
		<link rel="stylesheet" href="<%= request.getContextPath() %>/css/gfs_main.css">
		<style type="text/css">
		#memberForm p > label:first-child { min-width: 6em; }
		</style>
		<script type="text/javascript">
					function showPassword(){
						password.type=(displayPwdCheckBox.checked ? "text" : "password"); //顯示密碼
						password2.type=(displayPwdCheckBox.checked ? "text" : "password");
					}
		</script>
	</head>
	<body>
		<jsp:include page="/subviews/header.jsp">
			<jsp:param value="重設密碼" name="subHeader"/>
		</jsp:include>
		<%@ include file="/subviews/nav.jsp" %>
		<article>
		<% List<String> errors = (List<String>)request.getAttribute("errors"); %>
		<P class="errorsList"><%= errors!=null ? errors : "" %></P>
		<%
			//token由ResetPasswordServlet(doGet檢查信中連結、doPost重設失敗)以request attribute傳入
			String token = (String)request.getAttribute("token");
			if(token!=null && token.trim().length()>0){
		%>
			<div class="login">
				<form id="memberForm" class="form-card" action="reset_password.do" method="POST">
					<h3 class="form-title">重設密碼</h3>
					<input type="hidden" name="token" value="<%= token %>">
					<p>
						<label>新密碼：</label><input type="password" id="password" name="password" placeholder="請輸入新密碼(4~20字元)" required>
					</p>
					<p>
						<label>再次輸入：</label><input type="password" id="password2" name="password2" placeholder="請再次輸入新密碼" required>
						<input type="checkbox" id="displayPwdCheckBox" onchange="showPassword()"><label>顯示密碼</label>
					</p>
					<input type="submit" value="確認重設密碼">
				</form>
			</div>
		<% }else{ %>
			<h3>請由重設密碼信中的連結進入此頁</h3>
			<p>
				尚未申請重設密碼嗎？請前往<a href="forgot_password.jsp">忘記密碼</a>頁面申請。
			</p>
		<% } %>
		</article>
		<%@ include file="/subviews/footer.jsp" %>

	</body>

</html>
