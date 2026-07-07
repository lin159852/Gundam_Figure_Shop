<%@ page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

	<head>
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<title>鋼彈模型店</title>
		<link rel="stylesheet" href="<%= request.getContextPath() %>/css/gfs_main.css">
		<style>
			article { text-align: center; }
			#photoPreview { width: min(320px, 80vw); height: min(320px, 80vw); object-fit: cover;
				border-radius: 50%; border: 3px solid var(--accent-2);
				box-shadow: 0 0 0 6px var(--accent-dim); }
			.fade-img { filter: grayscale(50%) brightness(80%); }
			article form { margin-top: 1.4em; }
		</style>
		<script src="/gfs/js/jquery.js"></script>
		<script>
			$(document).ready(init);

			function init() {
			    $('#photoInput').on('change', handleFileSelect);
			}
			function handleFileSelect(event) {
			    var file = event.target.files[0];
			    if (file) {
			        var reader = new FileReader();
			        reader.readAsDataURL(file);
			        reader.onload = handleFileLoad;
			    }
			}
			function handleFileLoad(event) {
			    $('#photoPreview').attr('src', event.target.result);
			    $('#photoPreview').removeClass('fade-img');
			}
		</script>
	</head>

	<body>
		<jsp:include page="/subviews/header.jsp">
			<jsp:param value="上傳大頭貼" name="subHeader"/>
		</jsp:include>
		<%@ include file="/subviews/nav.jsp" %>
		<article>
		<h3>上傳大頭貼照片</h3>
			<img id="photoPreview" class="fade-img" src="<%= member.getProfilePicture()==null || member.getProfilePicture()=="" ? "../images/before_upload.png" : "../"+member.getProfilePicture() %>" alt="大頭貼預覽">
			<form action="image_upload.do" method="post" enctype="multipart/form-data">
        		<input type="file" name="file" id="photoInput" accept=".jpg, .png" required>
        		<button type="submit">上傳</button>
    		</form>
		</article>
		<%@ include file="/subviews/footer.jsp" %>
	</body>

</html>