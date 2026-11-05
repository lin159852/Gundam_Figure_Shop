#!/bin/bash
# 架設「親手操作」用的預覽環境：重建資料庫、部署網站、啟動測試收信伺服器，讓人從瀏覽器實際操作整個網站。
# 用法: ./preview.sh [git版本]      例: ./preview.sh 64c097d   (省略版本就用目前工作目錄的程式碼)
#       DUMP=Dump20250116 ./preview.sh                         (資料庫預設用最新的 Dump20250207，可以換成別份)
#
# 先用 build_deploy.sh 部署，再把「部署出去的那一份」改成預覽用，repo 裡的原始碼完全不會動：
#   1. session cookie 恢復 Secure，並加上 SameSite=None 與 Partitioned → 預覽畫面是經過 HTTPS、可能嵌在別的網站裡顯示，瀏覽器只收這種 cookie
#   2. 拿掉 zzz_captcha_peek.jsp                                       → 親手操作時看圖片輸入驗證碼，不需要偷看答案的後門
#   3. 加上測試信箱 zzz_mailbox.jsp，並在每一頁的頁尾放連結              → 網站寄的信都攔在本機，從這一頁看信
#   4. Tomcat 的 ROOT 換成預覽首頁                                       → 列出測試帳號與操作提醒
#   5. Tomcat 的 8080 連接器加上 proxyName="127.0.0.1"                  → 不讓 ConvertToIPAddressFilter 把網址轉到預覽窗格連不到的 IP
#   6. 寄信設定 mail.properties 指到本機，並啟動 smtp_sink.py            → 網站寄的信都送進測試信箱，不會真的寄出
#      /etc/hosts 也把 smtp.gmail.com 指到本機                          → 預覽舊版本時(MailService 還把 smtp.gmail.com 寫死在程式碼裡)，信一樣會被攔下
# 執行後要做壓力測試時，先執行 build_deploy.sh 換回壓測用的部署(run_ab.sh 會自動做)。
set -euo pipefail                                                                # 任何指令失敗就立刻停止
source "$(dirname "$0")/config.sh"                                               # 載入共用設定(TOMCAT_HOME、VENV、db 函式等)

APP="$TOMCAT_HOME/webapps/gfs"                                                   # 網站的部署位置，網址是 /gfs
ROOT_APP="$TOMCAT_HOME/webapps/ROOT"                                             # Tomcat 的根目錄網站，網址是 /
MAILBOX="$WORK_DIR/mailbox"                                                      # 測試信箱資料夾，攔下來的信存在這裡
SINK_LOG="$WORK_DIR/smtp_sink.log"                                               # 測試收信伺服器的執行紀錄

#1. 準備工具：還沒下載 Tomcat 或還沒建立 Python 虛擬環境就先執行 setup.sh，虛擬環境缺 aiosmtpd 就補裝
[ -x "$VENV/bin/locust" ] && [ -d "$TOMCAT_HOME" ] || "$TEST_DIR/setup.sh"
"$VENV/bin/python" -c "import aiosmtpd" 2>/dev/null || "$VENV/bin/pip" install -q -r "$TEST_DIR/requirements.txt"

#2. 重建資料庫(回到 dump 的初始資料)
"$TEST_DIR/server.sh" mysql                                                      # 只啟動 MySQL，重建資料庫需要它
DUMP="${DUMP:-Dump20250207}" "$TEST_DIR/setup_db.sh"                             # 預設用最新的 dump，有結帳需要的防黃牛問答與訂單紀錄資料表

#3. 部署網站(編譯失敗會在這裡停止)
"$TEST_DIR/build_deploy.sh" "${1:-}"

#4. 把部署副本改成預覽用
sed -i 's|<secure>false</secure>|<secure>true</secure>|' "$APP/WEB-INF/web.xml" # session cookie 恢復 Secure(預覽網址是 HTTPS)；強制 HTTPS 的設定維持拿掉，因為預覽代理是用 HTTP 連進 Tomcat
cat > "$APP/META-INF/context.xml" <<'EOF'
<?xml version="1.0" encoding="UTF-8"?>
<Context antiJARLocking="true">
     <CookieProcessor sameSiteCookies="none" partitioned="true" />
</Context>
EOF
rm -f "$APP/zzz_captcha_peek.jsp"                                                # 拿掉壓測用的驗證碼後門
sed "s|__MAILBOX_DIR__|$MAILBOX|" "$TEST_DIR/preview/zzz_mailbox.jsp" > "$APP/zzz_mailbox.jsp"  # 放上測試信箱頁，並填入信箱資料夾的位置
sed -i 's|</footer>|\t<div class="footer-note"><a href="/gfs/zzz_mailbox.jsp">測試信箱</a>（預覽環境專用）</div>\n\t\t</footer>|' \
  "$APP/subviews/footer.jsp"                                                     # 在共用頁尾加上測試信箱的連結，每一頁都看得到
cat > "$APP/WEB-INF/classes/uuu/gfs/service/mail.properties" <<'EOF'
# preview.sh 產生的寄信設定：網站寄的信都送到本機的測試收信伺服器 smtp_sink.py(它不檢查帳號密碼，隨便填即可)
mail.smtp.host=127.0.0.1
mail.smtp.port=587
mail.username=preview@localhost
mail.password=preview
EOF

#5. 產生預覽首頁：把版本與資料庫裡的測試帳號填進 preview/ROOT_index.jsp
rm -rf "$ROOT_APP" && mkdir -p "$ROOT_APP"                                       # 清掉 Tomcat 原本的歡迎頁
ROWS="$(mktemp)"                                                                 # 暫存測試帳號的檔案
db gfs -N -B -e "SELECT id, email, phone, password, name, status FROM customers ORDER BY status = 0, id" > "$ROWS"  # 能登入的帳號排前面；-N 不印欄名，-B 以 tab 分隔欄位
python3 - "$TEST_DIR/preview/ROOT_index.jsp" "$ROWS" "$(cat "$APP/BUILD_INFO.txt")" "$ROOT_APP/index.jsp" <<'EOF'
import html, sys                                                                 # html: 把文字轉成 HTML 安全的格式；sys: 取得命令列參數
template, rows_file, build, out = sys.argv[1:5]                                  # 範本、帳號暫存檔、部署版本、輸出的 index.jsp
STATUS = {"0": "已退出會員（不能登入）", "1": "暫停會籍", "2": "正常"}            # customers.status 的意義(同 Customer.Status：0 disable、1 suspend、2 active)

def esc(text):                                                                   # 轉成可以安全放進 JSP 的文字
    return html.escape(text).replace("$", "&#36;").replace("#", "&#35;")        # 除了 HTML 符號，也把 $ 與 # 換掉，避免被 JSP 當成 ${...} 運算式

rows = []                                                                        # 表格的每一列
for line in open(rows_file, encoding="utf-8"):                                   # 一行是一個帳號
    cells = line.rstrip("\n").split("\t")                                        # 依 tab 拆成各欄
    cells[5] = STATUS.get(cells[5], cells[5])                                    # 狀態代碼換成中文說明
    rows.append("\t\t\t<tr>" + "".join("<td>%s</td>" % esc(c) for c in cells) + "</tr>")
page = open(template, encoding="utf-8").read()                                   # 讀出預覽首頁範本
page = page.replace("__BUILD__", esc(build)).replace("__ACCOUNT_ROWS__", "\n".join(rows))  # 填入部署版本與帳號表格
open(out, "w", encoding="utf-8").write(page)                                     # 寫成 ROOT 的 index.jsp
EOF
rm -f "$ROWS"                                                                    # 刪掉暫存檔

#6. Tomcat 連接器加上 proxyName：網站看到的主機名稱固定是 127.0.0.1
SERVER_XML="$TOMCAT_HOME/conf/server.xml"                                        # Tomcat 的伺服器設定檔
grep -q 'proxyName="127.0.0.1"' "$SERVER_XML" ||
  sed -i 's|<Connector port="8080" protocol="HTTP/1.1"|& proxyName="127.0.0.1"|' "$SERVER_XML"  # 還沒加過才加(& 代表原本比對到的文字)

#7. 讓網站寄的信送進測試信箱
grep -q "smtp.gmail.com" /etc/hosts || {                                         # 還沒設定過才加
  echo "127.0.0.1 smtp.gmail.com" >> /etc/hosts ||                               # 把 smtp.gmail.com 指到本機(給還把它寫死在程式碼裡的舊版本用)
    { echo "無法修改 /etc/hosts(需要 root 權限)，網站寄的信會送不出去"; exit 1; }
}
pkill -f "^$VENV/bin/python $TEST_DIR/smtp_sink.py" && sleep 1 || true           # 停掉舊的收信伺服器；沒有在跑也沒關係
# 用 ^ 只比對「命令列開頭就是用虛擬環境的 python 執行 smtp_sink.py」的行程。不能只比對檔名：
# 命令列裡剛好提到 smtp_sink.py 的其他程式(例如正在執行這支腳本的 shell)也會被一起殺掉
mkdir -p "$MAILBOX" && rm -f "$MAILBOX"/mail_*.eml                               # 清空信箱，回到初始狀態
(setsid "$VENV/bin/python" "$TEST_DIR/smtp_sink.py" "$MAILBOX" > "$SINK_LOG" 2>&1 < /dev/null &)  # 在背景啟動收信伺服器，setsid 讓它在這支腳本結束後繼續執行
for _ in $(seq 1 10); do (exec 3<>/dev/tcp/127.0.0.1/587) 2>/dev/null && break; sleep 1; done  # 每秒試連一次 587 連接埠，最多等 10 秒
(exec 3<>/dev/tcp/127.0.0.1/587) 2>/dev/null || { cat "$SINK_LOG"; echo "測試收信伺服器啟動失敗"; exit 1; }

#8. 重新啟動 Tomcat，讓上面的設定生效
"$TEST_DIR/server.sh" restart

echo
echo "預覽環境已就緒：$(cat "$APP/BUILD_INFO.txt")，資料庫 ${DUMP:-Dump20250207}"
echo "  預覽首頁 http://127.0.0.1:8080/    網站 http://127.0.0.1:8080/gfs/    測試信箱 http://127.0.0.1:8080/gfs/zzz_mailbox.jsp"
