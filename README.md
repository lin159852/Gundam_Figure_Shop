# Gundam_Figure_Shop
EC_Shop Development.

## 寄信設定

網站會寄三種信：歡迎信、訂購成功通知信、忘記密碼的重設密碼信。寄信用的 SMTP 伺服器與帳號密碼放在 `mail.properties`。這個檔案不進版控，從 GitHub 取得程式後要自己建立：

1. 把 `VeryGoodBook_lib/src/uuu/gfs/service/mail.properties.example` 複製一份，放在同一個資料夾並改名為 `mail.properties`。
2. 填入寄件帳號 `mail.username` 與密碼 `mail.password`。Gmail 不能填登入密碼：先開啟兩步驟驗證，再到[應用程式密碼](https://myaccount.google.com/apppasswords)建立一組 16 個字母的密碼。
3. 重新啟動 Tomcat（Eclipse 會重新發佈網站），設定才會生效。

`mail.properties` 已列在 `.gitignore`，不會被提交。沒有這個檔案時網站照常運作，只是不會寄信，Tomcat 的 log 會出現「找不到設定檔mail.properties」。忘記密碼的重設密碼信沒寄成時，頁面會提示「系統暫時無法寄出重設密碼信」，讓使用者稍後再試。沒寄成的情況包括：沒有設定檔、帳密錯誤、連不上 SMTP 伺服器，或伺服器 10 秒內沒有回應。詳細原因記錄在 Tomcat 的 log。

壓力測試與親手操作用的預覽環境，說明在 [`test/README.md`](test/README.md)。
