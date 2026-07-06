<%@page import="java.util.List"%>
<%@ page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

	<head>
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<title>鋼彈模型店</title>
		<link rel="stylesheet" href="<%= request.getContextPath() %>/css/gfs_main.css">
		<style>
		#photo {
			width: 300px;
			height: 300px;
		}
		</style>
	</head>

	<body>
		<jsp:include page="/subviews/header.jsp">
			<jsp:param value="會員資料" name="subHeader"/>
		</jsp:include>
		<%@ include file="/subviews/nav.jsp" %>
		<article>
		<% List<String> errors = (List<String>)request.getAttribute("errors"); %>
		<P class="errorsList"><%= errors!=null ? errors : "" %></P>
			<div class="profile">
				<div>
					<img id="photo" src="<%= member.getProfilePicture()==null || member.getProfilePicture()=="" ? "../images/before_upload.png" : "../"+member.getProfilePicture() %>">
				</div>
				<p>
					身份證字號：<%= member.getId() %>
				</p>
				<p>
					電子郵箱：<%= member.getEmail() %>
				</p>
				<p>
					手機號碼：<%= member.getPhone() %>
				</p>
				<p>
					密碼：<%= "********" %>
				</p>
				<p>
					姓名：<%= member.getName() %>
				</p>
				<p>
					性別：<% if(member.getGender()=='M'){
								out.print("男");
							} else if(member.getGender()=='F'){
								out.print("女");
							} else
								out.print("不願透露");%>
				</p>
				<p>
					生日：<%= member.getBirthday() %>
				</p>
				<p>
					住址：<%= member.getAddress() %>
				</p>
				<p>
					VIP會員：<%= member instanceof VIP ? "是" : "否" %>
				</p>
				<p>
					訂閱電子報：<%= member.isSubscribed()==true ? "是" : "否" %>
				</p>
				<a href="<%= request.getContextPath() %>/member/update.jsp"><button>會員修改</button></a>
				<a href="orders_history.jsp"><button>查詢歷史訂單</button></a>
				<% if(member.getBanned()==0){ %>
				<form action="status.do" method="POST">
					<% if(member.getStatus()==4){ %>
					<div>請先啟用帳號再去購物喔！</div>
					<% }else{ %>
					<button type="submit" name="status" value="<%= member.getStatus()==2?"suspend":"active"%>"><%= member.getStatus()==2?"暫停會籍":"重啟會籍"%></button>
					<% } %>
					<button type="submit" name="status" value="disable">退出會員</button>
				</form>
				<% }else{ %>
				<h3>帳號停權期間無法執行會籍暫停及會員退出功能，若有疑義請直接聯繫客服人員。</h3>
				<% } %>
			</div>
		</article>
		<%@ include file="/subviews/footer.jsp" %>
	</body>

</html>