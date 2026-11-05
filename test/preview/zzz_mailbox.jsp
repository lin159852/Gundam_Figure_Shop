<%-- 測試信箱(只在預覽環境使用，由 preview.sh 部署，repo 裡的網站原始碼沒有這個檔)：
     顯示 smtp_sink.py 攔下來的信。部署時 preview.sh 會把 BOX 的雙底線佔位字換成實際的信箱資料夾。 --%>
<%@ page pageEncoding="UTF-8" import="java.io.*,java.text.SimpleDateFormat,java.util.*,javax.mail.*,javax.mail.internet.*" %>
<%!
	static final File BOX = new File("__MAILBOX_DIR__");                         //信箱資料夾

	static String esc(String s) {                                                  //把文字轉成可以安全放進 HTML 的格式
		if (s == null) return "";
		return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
	}

	static MimeMessage read(File f) throws Exception {                             //讀取一封 .eml 信件
		try (InputStream in = new FileInputStream(f)) {
			return new MimeMessage(Session.getInstance(new Properties()), in);
		}
	}

	//走過信件的每一個部分：找出 HTML 內文放進 html[0]，內嵌圖片(有 Content-ID 的部分)轉成 data: 網址放進 images
	//Part 要寫完整名稱 javax.mail.Part：JSP 會自動匯入 javax.servlet.http.*，那裡也有一個 Part(上傳檔案用)，只寫 Part 會編譯失敗
	static void walk(javax.mail.Part p, String[] html, Map<String, String> images) throws Exception {
		if (p.isMimeType("multipart/*")) {                                         //多部分的信件：逐一處理每個部分
			Multipart mp = (Multipart) p.getContent();
			for (int i = 0; i < mp.getCount(); i++) walk(mp.getBodyPart(i), html, images);
		} else if (p.isMimeType("text/html") && html[0] == null) {                 //HTML 內文
			html[0] = (String) p.getContent();
		} else if (p instanceof MimeBodyPart && ((MimeBodyPart) p).getContentID() != null) {  //內嵌圖片(信裡用 cid:image 引用)
			String cid = ((MimeBodyPart) p).getContentID().replaceAll("[<>]", "");
			try (InputStream in = p.getInputStream()) {
				String type = p.getContentType().split(";")[0].trim();             //例如 image/png
				images.put(cid, "data:" + type + ";base64," + Base64.getEncoder().encodeToString(in.readAllBytes()));
			}
		}
	}
%>
<!DOCTYPE html>
<html>
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>測試信箱</title>
	<style>
		body { font-family: system-ui, -apple-system, "Segoe UI", "Microsoft JhengHei", sans-serif; margin: 0; background: #f6f6f3; color: #1b1b1a; }
		main { max-width: 900px; margin: 0 auto; padding: 24px 16px; }
		h1 { font-size: 22px; margin: 0 0 4px; }
		p.note { color: #5a5955; margin: 0 0 16px; }
		nav a { margin-right: 16px; color: #2a68b8; }
		table { width: 100%; border-collapse: collapse; background: #fff; margin-top: 16px; }
		th, td { text-align: left; padding: 10px 12px; border-bottom: 1px solid #e6e5df; font-size: 14px; }
		th { color: #5a5955; font-weight: 600; }
		iframe { width: 100%; height: 640px; border: 1px solid #e6e5df; background: #fff; margin-top: 16px; }
		.meta { background: #fff; padding: 12px; margin-top: 16px; border: 1px solid #e6e5df; font-size: 14px; line-height: 1.7; }
	</style>
</head>
<body>
<main>
	<h1>測試信箱</h1>
	<p class="note">預覽環境專用：網站寄出的信不會真的寄出，全部攔在這裡。信裡的連結可以直接點。</p>
	<nav><a href="/gfs/">回到鋼彈模型店</a><a href="/gfs/zzz_mailbox.jsp">信件列表 / 重新整理</a><a href="/">預覽首頁</a></nav>
<%
	String id = request.getParameter("id");                                        //要看的信件檔名(沒有就顯示列表)
	SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");           //收信時間的顯示格式
	fmt.setTimeZone(TimeZone.getTimeZone("Asia/Taipei"));                          //以台灣時間顯示
	if (id != null && id.matches("mail_\\d+\\.eml") && new File(BOX, id).isFile()) {  //只接受 mail_數字.eml，避免讀到信箱以外的檔案
		MimeMessage m = read(new File(BOX, id));
		String[] html = new String[1];
		Map<String, String> images = new HashMap<>();
		walk(m, html, images);
		String body = html[0] == null ? "<p>(這封信沒有 HTML 內文)</p>" : html[0];
		for (Map.Entry<String, String> e : images.entrySet()) {
			body = body.replace("cid:" + e.getKey(), e.getValue());                //內嵌圖片換成 data: 網址才顯示得出來
		}
		body = body.replaceAll("https?://[^/'\"\\s]+/gfs/", "/gfs/");               //信裡的 http://127.0.0.1:8080/gfs/... 改成 /gfs/...，在預覽窗格裡才點得開
		body = "<base target=\"_parent\">" + body;                                 //點信裡的連結時換掉整個信箱頁，不是只在信件框框裡開
		long ts = Long.parseLong(id.replaceAll("\\D", ""));                         //檔名裡的數字就是收信時間(毫秒)
%>
	<div class="meta">
		<b>主旨：</b><%= esc(m.getSubject()) %><br>
		<b>收件者：</b><%= esc(InternetAddress.toString(m.getRecipients(Message.RecipientType.TO))) %><br>
		<b>收信時間：</b><%= fmt.format(new Date(ts)) %>
	</div>
	<iframe srcdoc="<%= esc(body) %>"></iframe>
<%
	} else {                                                                       //信件列表(最新的在最上面)
		File[] files = BOX.listFiles((d, name) -> name.matches("mail_\\d+\\.eml"));
		if (files == null || files.length == 0) {
%>
	<table><tr><td>目前沒有信件。在網站上做「忘記密碼」等會寄信的操作後，信會出現在這裡。</td></tr></table>
<%
		} else {
			Arrays.sort(files, (a, b) -> b.getName().compareTo(a.getName()));       //檔名數字越大越新
%>
	<table>
		<tr><th>收信時間</th><th>收件者</th><th>主旨</th></tr>
<%
			for (File f : files) {
				MimeMessage m = read(f);
				long ts = Long.parseLong(f.getName().replaceAll("\\D", ""));
%>
		<tr>
			<td><%= fmt.format(new Date(ts)) %></td>
			<td><%= esc(InternetAddress.toString(m.getRecipients(Message.RecipientType.TO))) %></td>
			<td><a href="?id=<%= f.getName() %>"><%= esc(m.getSubject()) %></a></td>
		</tr>
<%
			}
%>
	</table>
<%
		}
	}
%>
</main>
</body>
</html>
