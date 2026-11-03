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
			<jsp:param value="忘記密碼" name="subHeader"/>
		</jsp:include>
		<%@ include file="/subviews/nav.jsp" %>
		<article>
		<% List<String> errors = (List<String>)request.getAttribute("errors"); %>
		<P class="errorsList"><%= errors!=null ? errors : "" %></P>
			<div class="login">
				<form id="memberForm" class="form-card" action="forgot_password.do" method="POST">
					<h3 class="form-title">忘記密碼</h3>
					<p>請輸入您註冊時的帳號與電子郵箱，我們將寄送重設密碼連結給您。</p>
					<p>
						<label>帳號：</label><input type="text" name="id" placeholder="請輸入id/email/手機號碼" required>
					</p>
					<p>
						<label>電子郵箱：</label><input type="email" name="email" placeholder="請輸入註冊時的email" required>
					</p>
					<p>
						<label>驗證碼：</label><input type="text" name="captcha" placeholder="請依下圖輸入驗證碼" autocomplete="off" required>
					</p>
					<p>
						<img src="images/captcha_login.png" id="captchaImage" title="點選更新按鈕即可更新" style="vertical-align: middle;">
						<input type="button" onclick="refreshCaptcha()" value="更新驗證碼">
					</p>
					<input type="submit" value="寄送重設密碼信">
					<p>
						<a href="login.jsp">返回會員登入</a>
					</p>
				</form>
			</div>
		</article>
		<%@ include file="/subviews/footer.jsp" %>

	</body>

</html>
