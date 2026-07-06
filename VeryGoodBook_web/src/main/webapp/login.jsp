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
		#memberForm {
			border: lightgray solid 1px;
			min-height: 50vh;
			width: 30%;
			min-width: 230px;
		}
		
		#memberForm label {
			min-width: 3em;
			display: inline-block;
		}
		
		.errorsList{color: red;}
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
				<form id="memberForm" action="login.do" method="POST">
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
				</form>
			</div>
		</article>
		<%@ include file="/subviews/footer.jsp" %>
	
	</body>

</html>