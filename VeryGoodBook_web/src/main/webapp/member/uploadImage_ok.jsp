<%@ page import="uuu.gfs.entity.Image"%>
<%@ page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

	<head>
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<meta http-equiv="refresh" content="5; url=<%= request.getContextPath() %>/member/profile.jsp">
		<title>鋼彈模型店</title>
		<link rel="stylesheet" href="<%= request.getContextPath() %>/css/gfs_main.css">
		<style>
		#photoPreview {width: 500px; height: 500px;}
		</style>
	</head>
<%
//         Image image = (Image)request.getAttribute("image");
//         if (image != null) {
//             out.println("<p>檔案名稱: " + image.getFileName() + "</p>");
//             out.println("<p>檔案路徑: " + image.getFilePath() + "</p>");
//         } else {
//             out.println("<p>無上傳照片</p>");
//         }
%>
	<body>
		<jsp:include page="/subviews/header.jsp">
			<jsp:param value="商品照片上傳完成" name="subHeader"/>
		</jsp:include>
		<%@ include file="/subviews/nav.jsp" %>
		<article>
			<p>商品照片上傳完成</p>
			<img id="photoPreview" src="<%= "../"+member.getProfilePicture() %>">
		</article>
		<%@ include file="/subviews/footer.jsp" %>
	</body>

</html>