<#-- 忘記密碼功能的重設密碼信模板，由MailService.sendResetPasswordMail()透過processTemplateWithMap()渲染 -->
<#-- ${變數}的值來自MailService放入map的key: title/host/port/contextPath/webSiteName/token/expireMinutes -->
<!DOCTYPE html>
<html>
    <head>
        <title> ${title} </title> <#-- 信件標題: 鋼彈模型店-重設密碼通知 -->
        <meta charset="UTF-8">
        <style>
        img {width:368px;height:288} <#-- 信末商店logo圖片的尺寸，與welcome.ftl相同 -->
        </style>
    </head>
    <body>
    <h1> ${title} </h1>
    <p>
      <h3>您好! 我們收到您在${webSiteName}申請重設密碼的請求</h3>
      <h3>請點擊下方連結重設您的密碼，此連結將於${expireMinutes}分鐘後失效：</h3>
      <#-- 重點: 把token帶在query string上，使用者點擊後由ResetPasswordServlet的doGet()驗證token並顯示重設表單 -->
      <a href='http://${host}:${port}/${contextPath}/reset_password.do?token=${token}'>點我重設密碼</a>
      <h3>若這不是您本人的申請，請忽略此信，您的密碼不會被變更。</h3>
      <#-- cid:image對應MailService中Content-ID為<image>的內嵌圖片(GFS_icon.png)，點圖回到商店首頁 -->
      <a href='http://${host}:${port}/${contextPath}/'><img src='cid:image'></a>
    </p>
    </body>
</html>
