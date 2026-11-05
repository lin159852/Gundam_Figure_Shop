<%-- 忘記密碼功能第1步的表單頁: 輸入帳號+Email+驗證碼，送出到/forgot_password.do申請寄送重設密碼信 --%>
<%@page import="uuu.gfs.entity.Customer"%>
<%@page import="java.util.List"%>
<%@ page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

	<head>
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<title>鋼彈模型店</title>
		<link rel="stylesheet" href="<%= request.getContextPath() %>/css/gfs_main.css"> <%-- 共用樣式表，與login.jsp相同 --%>
		<style type="text/css">
		#memberForm p > label:first-child { min-width: 4.5em; } /* 對齊表單label寬度 */
		#captchaImage { border-radius: 8px; border: 1px solid var(--line); } /* 驗證碼圖片外框 */
		</style>
		<script type="text/javascript">
					//點「更新驗證碼」按鈕時重新載入驗證碼圖片，網址加上時間參數避免瀏覽器使用快取的舊圖
					function refreshCaptcha(){
						var theImg = document.getElementById("captchaImage");
						theImg.src = "images/captcha_login.png?renew=" + new Date().getTime();
					}
		</script>
	</head>
<% if(session.getAttribute("member")!=null)
	response.sendRedirect("./"); //已登入的會員不需要忘記密碼功能，直接導回首頁(與login.jsp相同的防呆)
%>
	<body>
		<%-- 共用頁首，subHeader參數讓頁首副標題顯示「忘記密碼」(jsp:include本體內只能放jsp:param，註解要寫在外面) --%>
		<jsp:include page="/subviews/header.jsp">
			<jsp:param value="忘記密碼" name="subHeader"/>
		</jsp:include>
		<%@ include file="/subviews/nav.jsp" %> <%-- 共用導覽列 --%>
		<article>
		<%-- ForgotPasswordServlet驗證失敗時會把錯誤清單放入request scope的"errors"，在此顯示 --%>
		<% List<String> errors = (List<String>)request.getAttribute("errors"); %>
		<P class="errorsList"><%= errors!=null ? errors : "" %></P>
			<div class="login">
				<%-- method=POST送到ForgotPasswordServlet(/forgot_password.do)處理 --%>
				<form id="memberForm" class="form-card" action="forgot_password.do" method="POST">
					<h3 class="form-title">忘記密碼</h3>
					<p>請輸入您註冊時的帳號與電子郵箱，我們將寄送重設密碼連結給您。</p>
					<p>
						<%-- 帳號支援id/email/手機三擇一，與登入功能的查詢規則相同 --%>
						<label>帳號：</label><input type="text" name="id" placeholder="請輸入id/email/手機號碼" required>
					</p>
					<p>
						<%-- type=email讓瀏覽器先做基本格式檢查；此email必須與該帳號註冊的email相符 --%>
						<label>電子郵箱：</label><input type="email" name="email" placeholder="請輸入註冊時的email" required>
					</p>
					<p>
						<%-- autocomplete=off避免瀏覽器自動填入舊值 --%>
						<label>驗證碼：</label><input type="text" name="captcha" placeholder="請依下圖輸入驗證碼" autocomplete="off" required>
					</p>
					<p>
						<%-- 驗證碼圖片由CaptchaServlet動態產生(網址/images/captcha_login.png)，正確答案存在session --%>
						<img src="images/captcha_login.png" id="captchaImage" title="點選更新按鈕即可更新" style="vertical-align: middle;">
						<input type="button" onclick="refreshCaptcha()" value="更新驗證碼">
					</p>
					<input type="submit" value="寄送重設密碼信">
					<p>
						<a href="login.jsp">返回會員登入</a> <%-- 想起密碼了可以直接回登入頁 --%>
					</p>
				</form>
			</div>
		</article>
		<%@ include file="/subviews/footer.jsp" %> <%-- 共用頁尾 --%>

	</body>

</html>
