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
		#memberForm p > label:first-child { min-width: 4.5em; }
		#captchaImage { border-radius: 8px; border: 1px solid var(--line); }
		</style>
		<script type="text/javascript">
					function showPassword(){
						//window.alert(displayPwdCheckBox.checked); //alert(boolean);
						password.type=(displayPwdCheckBox.checked ? "text" : "password"); //顯示密碼
					}
					function refreshCaptcha(){
						var theImg = document.getElementById("captchaImage");
						theImg.src = "images/captcha_login.png?renew=" + new Date().getTime();
					}
		</script>
	</head>
<% if(session.getAttribute("member")!=null)
	response.sendRedirect("./");
%>
	<body>
		<jsp:include page="/subviews/header.jsp">
			<jsp:param value="會員登入" name="subHeader"/>
		</jsp:include>
		<%@ include file="/subviews/nav.jsp" %>
		<article>
		<% List<String> errors = (List<String>)request.getAttribute("errors"); %>
		<P class="errorsList"><%= errors!=null ? errors : "" %></P>
			<div class="login">
				<form id="memberForm" class="form-card" action="login.do" method="POST">
					<h3 class="form-title">會員登入</h3>
					<p>
						<label>帳號：</label><input type="text" name="id" placeholder="請輸入id/email/手機號碼" required>
					</p>
					<p>
						<label>密碼：</label><input type="password" id="password" name="password" placeholder="請輸入密碼(注意大小寫)" required> 
						<input type="checkbox" id="displayPwdCheckBox" onchange="showPassword()"><label>顯示密碼</label>
					</p>
					<p>
						<label>驗證碼：</label><input type="text" name="captcha" placeholder="請依下圖輸入驗證碼" autocomplete="off" required>
					</p>
					<p>
						<img src="images/captcha_login.png" id="captchaImage" title="點選更新按鈕即可更新" style="vertical-align: middle;"> 
						<input type="button" onclick="refreshCaptcha()" value="更新驗證碼">
					</p>
					<input type="submit" value="登入">
					<p>
						<a href="forgot_password.jsp">忘記密碼？</a> <%-- 忘記密碼功能入口: 前往申請寄送重設密碼信 --%>
					</p>
				</form>
			</div>
		</article>
		<%@ include file="/subviews/footer.jsp" %>
	
	</body>

</html>