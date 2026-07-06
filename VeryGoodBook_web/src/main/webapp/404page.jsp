<%@ page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

	<head>
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<title>網頁不存在</title>
		<link rel="stylesheet" href="<%= request.getContextPath() %>/css/gfs_main.css">
		<style>
		img {
			width: 800px;
			height: 800px;
		}
		</style>
	</head>

	<body>
		<h1>404 - Page Not Found</h1>
		<img src="<%= request.getContextPath() %>/images/404_icon.png" alt="404 Image">
	</body>

</html>