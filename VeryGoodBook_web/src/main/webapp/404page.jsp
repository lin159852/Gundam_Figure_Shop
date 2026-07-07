<%@ page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

	<head>
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<title>網頁不存在</title>
		<link rel="stylesheet" href="<%= request.getContextPath() %>/css/gfs_main.css">
	</head>

	<body>
		<div class="error-page">
			<div>
				<h1>404 - Page Not Found</h1>
				<p>找不到這台機體…可能已經出擊了。</p>
				<img src="<%= request.getContextPath() %>/images/404_icon.png" alt="404 Image">
				<p><a class="btn" href="<%= request.getContextPath() %>/">回到首頁</a></p>
			</div>
		</div>
	</body>

</html>