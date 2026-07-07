<%@page import="java.util.List"%>
<%@page import="java.time.LocalDate"%>
<%@ page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

	<head>
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<title>鋼彈模型店</title>
		<link rel="stylesheet" href="<%= request.getContextPath() %>/css/gfs_main.css">
		<style>
		.update form > div:first-child { text-align: center; margin-bottom: 1em; }
		#photo { display: block; margin: 0 auto .5em; width: 150px; height: 150px;
			object-fit: cover; border-radius: 50%; border: 3px solid var(--accent-2);
			box-shadow: 0 0 0 6px var(--accent-dim); }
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
			$("input[name=oldpassword]").attr("minlength", 6);
			$("input[name=oldpassword]").attr("maxlength", 20);
			$("input[name=newpassword]").attr("minlength", 6);
			$("input[name=newpassword]").attr("maxlength", 20);
			$("input[name=name]").attr("minlength", 2);
			$("input[name=name]").attr("maxlength", 20);
			$("input[name=birthday]").attr("max", "<%= LocalDate.now().minusYears(12) %>");
			<% if(request.getMethod().equalsIgnoreCase("GET")){%>
				formRepopulation();
			<% } %>
		}
		function showPassword(){
			//window.alert(displayPwdCheckBox.checked); //alert(boolean);
			oldPassword.type=(displayPwdCheckBoxOld.checked ? "text" : "password"); //顯示舊密碼
			newPassword.type=(displayPwdCheckBoxNew.checked ? "text" : "password"); //顯示新密碼
		}
		function refreshCaptcha(){
						var theImg = document.getElementById("captchaImage");
						theImg.src = "/gfs/images/captcha_login.png?renew=" + new Date().getTime();
		}
		</script>
	</head>

	<body>
		<jsp:include page="/subviews/header.jsp">
			<jsp:param value="會員修改" name="subHeader"/>
		</jsp:include>
		<%@ include file="/subviews/nav.jsp" %>
		<script>
		function formRepopulation(){
			$("input[name=id]").val("<%= member.getId() %>");
			$("input[name=email]").val("<%= member.getEmail() %>");
			$("input[name=phone]").val("<%= member.getPhone() %>");
			$("input[name=name]").val("<%= member.getName() %>");
 			$("select[name=gender]>option[value=<%= member.getGender() %>]").prop("selected", true);
<%-- 			$("input[name=gender][value=<%= member.getGender() %>]").prop("checked", true); --%>
			$("input[name=birthday]").val("<%= member.getBirthday() %>");
			$("input[name=address]").val("<%= member.getAddress() %>");
			$("input[name=subscribed]").prop("checked", <%= member.isSubscribed()==true %>);
		}
		</script>
		<article>
		<% List<String> errors = (List<String>)request.getAttribute("errors"); %>
		<P class="errorsList"><%= errors!=null ? errors : "" %></P>
			<div class="update">
				<form class="form-card" action="update.do" method="POST">
					<h3 class="form-title">會員修改</h3>
					<div>
						<img id="photo" src="<%= member.getProfilePicture()==null || member.getProfilePicture()=="" ? "../images/before_upload.png" : "../"+member.getProfilePicture() %>">
						<a href="./uploadImage.jsp">點此上傳大頭貼</a>
					</div>
					<p>
						<label>身份證字號：</label><input type="text" name="id" placeholder="請輸入身份證字號" required readonly>
					</p>
					<p>
						<label>電子郵箱：</label><input type="email" name="email" placeholder="請輸入e-mail" required>
					</p>
					<p>
						<label>手機號碼：</label><input type="tel" name="phone" placeholder="請輸入手機號碼不含-號" required>
					</p>
					<p>
						<label>舊密碼：</label><input type="password" id="oldPassword" name="oldpassword" placeholder="請輸入舊密碼(注意大小寫)">
						<input type="checkbox" id="displayPwdCheckBoxOld" onchange="showPassword()"><label>顯示密碼</label>
					</p>
					<p>
						<label>新密碼：</label><input type="password" id="newPassword" name="newpassword" placeholder="請輸入新密碼(注意大小寫)">
						<input type="checkbox" id="displayPwdCheckBoxNew" onchange="showPassword()"><label>顯示密碼</label>
					</p>
					<p>
						<label>姓名：</label><input type="text" name="name" placeholder="請輸入姓名" required>
					</p>
					<p>
						<label>性別：</label><select name="gender" required>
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
						<label>生日：</label><input type="date" name="birthday" required readonly>
					</p>
					<p>
						<label>住址：</label><input type="text" name="address" placeholder="請輸入住址">
					</p>
					<p>
						<input type="checkbox" name="subscribed" checked><label>是否訂閱電子報</label>
					</p>
					<p>
						<label>驗證碼：</label><input type="text" name="captcha"
							placeholder="請依下圖輸入驗證碼" required>
					</p>
					<p>
						<img src="/gfs/images/captcha_login.png" id="captchaImage" title="點選更新按鈕即可更新"> 
						<input type="button" onclick="refreshCaptcha()" value="更新驗證碼">
					</p>
					<p>
						<input type="submit" value="會員修改">
					</p>
				</form>
			</div>
		</article>
		<%@ include file="/subviews/footer.jsp" %>
	</body>

</html>