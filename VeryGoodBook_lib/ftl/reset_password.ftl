<!DOCTYPE html>
<html>
    <head>
        <title> ${title} </title>
        <meta charset="UTF-8">
        <style>
        img {width:368px;height:288}
        </style>
    </head>
    <body>
    <h1> ${title} </h1>
    <p>
      <h3>您好! 我們收到您在${webSiteName}申請重設密碼的請求</h3>
      <h3>請點擊下方連結重設您的密碼，此連結將於${expireMinutes}分鐘後失效：</h3>
      <a href='http://${host}:${port}/${contextPath}/reset_password.do?token=${token}'>點我重設密碼</a>
      <h3>若這不是您本人的申請，請忽略此信，您的密碼不會被變更。</h3>
      <a href='http://${host}:${port}/${contextPath}/'><img src='cid:image'></a>
    </p>
    </body>
</html>
