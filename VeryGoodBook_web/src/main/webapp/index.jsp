<%@page import="uuu.gfs.entity.Customer"%>
<%@ page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

	<head>
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<title>鋼彈模型店</title>
		<link rel="stylesheet" href="/gfs/css/gfs_main.css">
		<style>
		.carousel {
            display: flex;
            overflow: hidden;
            width: 50%;
            margin: auto;
        }
        .carousel img {
            width: 50%;
            transition: transform 3s ease;
        }
		</style>
		<script src="/gfs/js/jquery.js"></script>
		<script>
			$(document).ready(initCarousel);
			function initCarousel() {
			    var currentIndex = 0;
			    var images = $('.carousel img');
			    var imageCount = images.length;
			    var displayCount = 3;
			    
			    // 初始顯示前面三張圖片
			    for (var i = 0; i < displayCount; i++) {
			        images.eq(i).css('transform', 'translateX(0)');
			    }

			    setInterval(function() {
			        images.eq(currentIndex).css('transform', 'translateX(-100%)');
			        images.eq((currentIndex + displayCount) % imageCount).css('transform', 'translateX(0)');
			        currentIndex = (currentIndex + 1) % imageCount;
			    }, 3000);
			}
    	</script>
	</head>

	<body>
<%-- 	<% request.setCharacterEncoding("UTF-8"); %> 可以這樣做但不建議--%>
		<jsp:include page="/subviews/header.jsp">
			<jsp:param value="首頁" name="subHeader"/>
		</jsp:include>
		<%@ include file="/subviews/nav.jsp" %>
		<article>
			<div class="carousel">
        		<img src="/gfs/images/strikefreedom_01.png" title="攻擊自由">
        		<img src="/gfs/images/infinityjustice_01.png" title="無限正義">
        		<img src="/gfs/images/force_impulse.png" title="脈衝鋼彈">
        		<img src="/gfs/images/astray_red.png" title="異端鋼彈">
        		<img src="/gfs/images/zaku_warrior.png" title="薩克戰士">
    		</div>
		</article>
		<%@ include file="/subviews/footer.jsp" %>
	</body>

</html>