<%@page import="uuu.gfs.entity.Customer"%>
<%@page import="java.util.List"%>
<%@page import="java.time.LocalDate"%>
<%@ page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

	<head>
		<meta charset="UTF-8">
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<title>鋼彈模型店</title>
		<link rel="stylesheet" href="<%= request.getContextPath() %>/css/gfs_main.css">
		<style type="text/css">
		sup, span sub { font-size: 1.1em; }
		p img { vertical-align: middle; }
		#captchaImage { border-radius: 8px; border: 1px solid var(--line); }
		</style>
		<script src="/gfs/js/jquery.js"></script>
		<script type="text/javascript">
		$(document).ready(iniRegister);
		function iniRegister(){
			$("input[name=id]").attr("pattern", "<%= "[A-Z][1289][0-9]{8}" %>");
			$("input[name=id]").attr("maxlength", 10);
			$("input[name=phone]").attr("minlength", 10);
			$("input[name=phone]").attr("maxlength", 10);
			$("input[name=password]").attr("minlength", 6);
			$("input[name=password]").attr("maxlength", 20);
			$("input[name=name]").attr("minlength", 2);
			$("input[name=name]").attr("maxlength", 20);
			$("input[name=birthday]").attr("max", "<%= LocalDate.now().minusYears(12) %>");
			<% if(request.getMethod().equalsIgnoreCase("POST")){%>
				formRepopulation();
			<% } %>
		}
		function formRepopulation(){
			$("input[name=id]").val("<%= request.getParameter("id") %>");
			$("input[name=email]").val("<%= request.getParameter("email") %>");
			$("input[name=phone]").val("<%= request.getParameter("phone") %>");
			$("input[name=name]").val("<%= request.getParameter("name") %>");
 			$("select[name=gender]>option[value=<%= request.getParameter("gender") %>]").prop("selected", true);
<%-- 			$("input[name=gender][value=<%= request.getParameter("gender") %>]").prop("checked", true); --%>
			$("input[name=birthday]").val("<%= request.getParameter("birthday") %>");
			$("input[name=address]").val("<%= request.getParameter("address") %>");
			$("input[name=subscribed]").prop("checked", <%= request.getParameter("subscribed")!=null %>);
		}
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
			<jsp:param value="會員註冊" name="subHeader"/>
		</jsp:include>
		<%@ include file="/subviews/nav.jsp" %>
		<article>
		<% List<String> errors = (List<String>)request.getAttribute("errors"); %>
		<P class="errorsList"><%= errors!=null ? errors : "" %></P>
			<div class="personalInfo">
				<form class="form-card" action="register.do" method="POST">
					<h3 class="form-title">會員註冊</h3>
					<span>「<sub>*</sub>」為必填項目</span>
					<p>
						<label><sup>*</sup>身份證字號：</label><input type="text" name="id" placeholder="請輸入身份證字號" required>
					</p>
					<p>
						<label><sup>*</sup>電子郵箱：</label><input type="email" name="email" placeholder="請輸入e-mail" required>
					</p>
					<p>
						<label><sup>*</sup>手機號碼：</label><input type="tel" name="phone" placeholder="請輸入手機號碼不含-號" required>
					</p>
					<p>
						<label><sup>*</sup>密碼：</label><input type="password" id="password" name="password" placeholder="請輸入密碼(注意大小寫)" required> 
						<input type="checkbox" id="displayPwdCheckBox" onchange="showPassword()"><label>顯示密碼</label>
					</p>
					<p>
						<label><sup>*</sup>姓名：</label><input type="text" name="name" placeholder="請輸入姓名" required>
					</p>
					<p>
						<label><sup>*</sup>性別：</label><select name="gender" required>
							<option value=''>請選擇</option>
							<option value='M'>男</option>
							<option value='F'>女</option>
							<option value='O'>不願透露</option>
						</select>
<!-- 							<input type="radio" name="gender" value='M' required><label>男</label> -->
<!-- 							<input type="radio" name="gender" value='F' required><label>女</label> -->
<!-- 							<input type="radio" name="gender" value='O' required><label>不願透露</label> -->
					</p>
					<p>
						<label><sup>*</sup>生日：</label><input type="date" name="birthday" required>
					</p>
					<p>
						<label>住址：</label><input type="text" name="address" placeholder="請輸入住址">
					</p>
					<p>
						<input type="checkbox" name="subscribed" checked><label>是否訂閱電子報</label>
					</p>
					<p>
						<label><sup>*</sup>驗證碼：</label><input type="text" name="captcha"
							placeholder="請依下圖輸入驗證碼" required>
					</p>
					<p>
						<img src="images/captcha_login.png" id="captchaImage" title="點選更新按鈕即可更新"> 
						<input type="button" onclick="refreshCaptcha()" value="更新驗證碼">
					</p>
					<p>
						<input type="submit" value="會員註冊">
					</p>
				</form>
			</div>
		</article>
		<%@ include file="/subviews/footer.jsp" %>
	</body>

</html>