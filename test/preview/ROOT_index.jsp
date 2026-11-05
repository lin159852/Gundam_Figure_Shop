<%-- 預覽首頁(只在預覽環境使用，由 preview.sh 部署到 Tomcat 的 ROOT)：打開預覽時第一個看到的頁面。
     部署時 preview.sh 會把頁面裡兩個雙底線開頭的佔位字，分別換成部署的版本與資料庫裡的測試帳號。 --%>
<%@ page pageEncoding="UTF-8" session="false" %> <%-- 這頁不需要 session，不建立就不會多發一個 JSESSIONID cookie --%>
<!DOCTYPE html>
<html>
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>鋼彈模型店 預覽環境</title>
	<style>
		body { font-family: system-ui, -apple-system, "Segoe UI", "Microsoft JhengHei", sans-serif; margin: 0; background: #0f1320; color: #e8eaf0; }
		main { max-width: 860px; margin: 0 auto; padding: 32px 16px 48px; }
		h1 { font-size: 26px; margin: 0 0 6px; }
		h2 { font-size: 18px; margin: 32px 0 10px; }
		.build { color: #9aa3b5; font-size: 14px; margin: 0 0 24px; }
		.buttons a { display: inline-block; margin: 0 12px 12px 0; padding: 12px 20px; border-radius: 8px; text-decoration: none; font-weight: 600; }
		.primary { background: #4cc3ff; color: #0b1020; }
		.secondary { border: 1px solid #4cc3ff; color: #4cc3ff; }
		.table-wrap { overflow-x: auto; }
		table { width: 100%; border-collapse: collapse; font-size: 14px; }
		th, td { text-align: left; padding: 8px 10px; border-bottom: 1px solid #262c3d; white-space: nowrap; }
		th { color: #9aa3b5; font-weight: 600; }
		ul { padding-left: 20px; line-height: 1.8; }
		code { background: #1b2133; padding: 1px 6px; border-radius: 4px; }
	</style>
</head>
<body>
<main>
	<h1>鋼彈模型店 預覽環境</h1>
	<p class="build">部署版本：__BUILD__</p>
	<div class="buttons">
		<a class="primary" href="/gfs/">進入鋼彈模型店</a>
		<a class="secondary" href="/gfs/zzz_mailbox.jsp">測試信箱</a>
	</div>

	<h2>測試帳號</h2>
	<p>登入時「帳號」欄位可以輸入身分證字號、Email 或手機任何一個。狀態是「已退出會員」的帳號不能登入，也不能用忘記密碼；需要更多帳號可以直接在網站上註冊。</p>
	<div class="table-wrap">
		<table>
			<tr><th>身分證字號</th><th>Email</th><th>手機</th><th>密碼</th><th>姓名</th><th>狀態</th></tr>
__ACCOUNT_ROWS__
		</table>
	</div>

	<h2>操作提醒</h2>
	<ul>
		<li>登入、註冊、忘記密碼都要輸入圖片上的驗證碼（不分大小寫）。</li>
		<li>網站寄出的信（例如忘記密碼的重設密碼信）不會真的寄出，全部在「測試信箱」，信裡的連結可以直接點。網站每一頁的頁尾也有「測試信箱」連結。</li>
		<li>新註冊的帳號是「暫停會籍」狀態，要先到會員資料頁按「重啟會籍」，商品頁的「加入購物車」才能按。</li>
		<li>購物車裡有「精品」類商品（例如 PG 攻擊自由鋼彈 豪華版）時，結帳前要先回答一題防黃牛問題，答錯帳號會被封鎖（封鎖頁上寫 1 小時，程式裡實際設定是 50 秒，時間到由 MySQL 排程自動解除，要重新登入才會看到解除）。</li>
		<li>付款選「信用卡」會連到外部金流（OPay 測試站），取貨選「超商取貨」會打開外部的超商門市地圖，這兩種在這個環境無法完成；其他付款與取貨方式都可以下單。</li>
		<li>已知問題（網站原本的程式，不是預覽環境造成的）：按「送出訂單」後，畫面會先閃過「感謝您的購買」，接著變成「HTTP 狀態 405」錯誤頁。訂單其實已經成立，可以到會員資料頁的「查詢歷史訂單」看到，但訂購成功通知信不會寄出。原因是 check_out_ok.jsp 自動送出寄信表單時，送到了只接受 POST 的 check_out.do。</li>
		<li>商品圖片很大（商品列表頁的圖片合計約 10 MB），第一次打開會比較慢，這正是壓力測試報告裡提到的圖片問題。</li>
		<li>這是測試環境，資料可以隨意修改；重新執行 <code>test/preview.sh</code> 就會還原成初始資料。</li>
	</ul>
</main>
</body>
</html>
