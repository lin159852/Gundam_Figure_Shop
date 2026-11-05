"""
測試用的收信伺服器(只在預覽環境使用)：在本機 127.0.0.1:587 假裝成郵件伺服器，
網站寄出的每一封信都存成 .eml 檔放進信箱資料夾，不會真的寄出去。
preview.sh 會把 smtp.gmail.com 指到 127.0.0.1，所以 MailService 寄的信都會送到這裡；
網站上的 zzz_mailbox.jsp(測試信箱頁)再把這些信顯示出來。
用法: python smtp_sink.py <信箱資料夾>
"""
import os                                                                        # 建立資料夾、組合路徑
import sys                                                                       # 取得命令列參數
import threading                                                                 # 讓主程式一直等待
import time                                                                      # 用時間當檔名

from aiosmtpd.controller import Controller                                       # aiosmtpd：Python 寫的 SMTP 伺服器套件
from aiosmtpd.smtp import AuthResult                                             # 登入驗證的結果

OUT = sys.argv[1]                                                                # 信箱資料夾
os.makedirs(OUT, exist_ok=True)                                                  # 資料夾不存在就建立


class Handler:                                                                   # 收到信時要做的事
    async def handle_DATA(self, server, session, envelope):
        path = os.path.join(OUT, "mail_%d.eml" % int(time.time() * 1000))        # 用收信時間(毫秒)當檔名，越新的數字越大
        with open(path, "wb") as f:
            f.write(envelope.original_content or envelope.content)               # 原封不動存下整封信(含標題、HTML 內文、內嵌圖片)
        print("收到信件", path, "收件者:", envelope.rcpt_tos, flush=True)
        return "250 Message accepted for delivery"                               # 回覆網站「收到了」


def authenticator(server, session, envelope, mechanism, auth_data):              # 網站寄信時會登入，這裡一律放行
    return AuthResult(success=True)


ctrl = Controller(Handler(), hostname="127.0.0.1", port=587,                    # 只接受本機連線，MailService 用的是 587 連接埠
                  auth_require_tls=False, authenticator=authenticator)           # 不要求加密連線也能登入
ctrl.start()                                                                     # 在背景執行緒開始收信
print("測試收信伺服器已啟動：127.0.0.1:587 →", OUT, flush=True)
threading.Event().wait()                                                         # 主程式一直等待，直到被停止
