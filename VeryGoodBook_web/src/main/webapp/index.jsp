<%@page import="uuu.gfs.entity.Customer"%>
<%@ page pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

	<head>
		<meta name="viewport" content="width=device-width, initial-scale=1.0">
		<title>鋼彈模型店</title>
		<link rel="stylesheet" href="/gfs/css/gfs_main.css">
		<script src="/gfs/js/jquery.js"></script>
		<script>
			$(document).ready(initCarousel);
			function initCarousel() {
				var images = $('.carousel img');
				var current = 0;
				images.eq(current).addClass('active');
				setInterval(function() {
					images.eq(current).removeClass('active');
					current = (current + 1) % images.length;
					images.eq(current).addClass('active');
				}, 3500);
			}
    	</script>
	</head>

	<body>
		<jsp:include page="/subviews/header.jsp">
			<jsp:param value="首頁" name="subHeader"/>
		</jsp:include>
		<%@ include file="/subviews/nav.jsp" %>
		<article>
			<section class="hero">
				<div class="hero-text">
					<h1>出擊吧，<span class="accent">收藏家</span>！</h1>
					<p>從 SEED 系主角機到量產型薩克，鋼彈模型、景品、精品一次收齊。挑一台屬於你的機體，加入機庫吧。</p>
					<div class="hero-cta">
						<a class="btn" href="products_list.jsp">去逛逛</a>
						<a class="btn btn-ghost" href="products_list.jsp?newest=newsIn7Days">看看新品</a>
					</div>
				</div>
				<div class="carousel">
	        		<img src="/gfs/images/strikefreedom_01.png" title="攻擊自由" alt="攻擊自由">
	        		<img src="/gfs/images/infinityjustice_01.png" title="無限正義" alt="無限正義">
	        		<img src="/gfs/images/force_impulse.png" title="脈衝鋼彈" alt="脈衝鋼彈">
	        		<img src="/gfs/images/astray_red.png" title="異端鋼彈" alt="異端鋼彈">
	        		<img src="/gfs/images/zaku_warrior.png" title="薩克戰士" alt="薩克戰士">
	    		</div>
			</section>
			<section class="category-cards">
				<a class="category-card" href="products_list.jsp?category=精品">精品<small>高階收藏．購買資格認證</small></a>
				<a class="category-card" href="products_list.jsp?category=景品">景品<small>人氣機體．輕鬆入手</small></a>
				<a class="category-card" href="products_list.jsp?newest=newsIn7Days">新品上架<small>七日內最新到貨</small></a>
			</section>
		</article>
		<%@ include file="/subviews/footer.jsp" %>
	</body>

</html>