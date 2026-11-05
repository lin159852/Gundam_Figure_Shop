#!/bin/bash
# 把網站從 repo 的指定版本建置出來，部署到測試用 Tomcat 的 webapps/gfs。
# 用法: ./build_deploy.sh [git版本]      例: ./build_deploy.sh 15a23fe   (省略版本就用目前工作目錄的程式碼)
#
# 只會修改「部署出去的那一份」，repo 裡的原始碼完全不會動。部署副本會套用三個測試專用的調整：
#   1. web.xml 拿掉強制 HTTPS 與 secure cookie   → 測試走 HTTP，不用準備憑證
#   2. context.xml 的 SameSite 改成 Lax          → SameSite=None 在 HTTP 下會被瀏覽器拒收，session 會失效
#   3. 加一個 zzz_captcha_peek.jsp               → 讓壓測程式讀出驗證碼答案才能自動登入(正式環境絕對不能放這個檔)
set -euo pipefail                                                                # 任何指令失敗就立刻停止
source "$(dirname "$0")/config.sh"                                               # 載入共用設定(TOMCAT_HOME 等)

REF="${1:-}"                                                                     # 第一個參數：要建置的 git 版本(可省略)
APP="$TOMCAT_HOME/webapps/gfs"                                                   # 部署目的地，網址會是 /gfs
SRC="$REPO_DIR"                                                                  # 原始碼來源，預設是目前的工作目錄
if [ -n "$REF" ]; then                                                           # 有指定版本時
  SRC="$(mktemp -d)"                                                             # 建立暫存資料夾
  git -C "$REPO_DIR" archive "$REF" | tar -x -C "$SRC"                           # 把該版本的檔案原封不動匯出到暫存資料夾
  COMMIT="$(git -C "$REPO_DIR" rev-parse --short "$REF")"                        # 記下實際的 commit 編號
else
  COMMIT="$(git -C "$REPO_DIR" rev-parse --short HEAD)"                          # 沒指定版本就以目前的 HEAD 為準
  git -C "$REPO_DIR" diff --quiet HEAD -- VeryGoodBook_lib VeryGoodBook_web || COMMIT="$COMMIT+未提交的修改"  # 有改過還沒 commit 就標註出來
fi

rm -rf "$APP" && mkdir -p "$APP/WEB-INF/classes"                                 # 清掉舊的部署，重新建立 classes 資料夾
cp -r "$SRC/VeryGoodBook_web/src/main/webapp/." "$APP/"                          # 複製 JSP、圖片、CSS、web.xml 與 WEB-INF/lib 的 jar
JAVAC_LOG="$(mktemp)"                                                            # 暫存編譯訊息的檔案
if ! javac -encoding UTF-8 --release 11 -nowarn -d "$APP/WEB-INF/classes" \
  -cp "$TOMCAT_HOME/lib/*:$TOMCAT_HOME/bin/tomcat-juli.jar:$SRC/VeryGoodBook_lib/lib/*" \
  $(find "$SRC/VeryGoodBook_lib/src/uuu" -name "*.java" -not -path "*/test/*") \
  $(find "$SRC/VeryGoodBook_web/src/main/java" -name "*.java") > "$JAVAC_LOG" 2>&1; then  # 用 Java 11 規格編譯 lib 與 web 兩個專案(lib 的 test 不需要)
  grep -v "Picked up" "$JAVAC_LOG"; rm -f "$JAVAC_LOG"                           # 編譯失敗：印出錯誤訊息
  echo "編譯失敗，停止部署"; exit 1                                              # 不能帶著編譯錯誤繼續部署
fi
rm -f "$JAVAC_LOG"                                                               # 編譯成功就刪掉暫存訊息檔
cp "$SRC/VeryGoodBook_lib/src/uuu/gfs/service/mysql_jdbc.properties" "$APP/WEB-INF/classes/uuu/gfs/service/"  # 資料庫連線設定檔要放在 classes 裡才讀得到
# 寄信設定 mail.properties 刻意不複製：測試部署不使用真正的寄信帳號，沒有它時網站照常運作、只是不寄信(預覽環境由 preview.sh 另外放一份指向本機收信伺服器的設定)
mkdir -p "$APP/WEB-INF/classes/ftl" && cp "$SRC/VeryGoodBook_web/src/main/java/ftl/"* "$APP/WEB-INF/classes/ftl/"  # 寄信用的 FreeMarker 模板
cp "$SRC/VeryGoodBook_web/src/main/java/"*.xml "$APP/WEB-INF/classes/" 2>/dev/null || true  # 金流設定檔(AllPay)

python3 - "$APP/WEB-INF/web.xml" <<'EOF'
import re, sys                                                                   # re: 正規表示式；sys: 取得命令列參數
p = sys.argv[1]                                                                  # web.xml 的路徑
s = open(p, encoding="utf-8").read()                                             # 讀出整個檔案內容
s = re.sub(r"\s*<security-constraint>.*?</security-constraint>", "", s, flags=re.S)  # 移除強制 HTTPS 的 security-constraint 區塊
s = s.replace("<secure>true</secure>", "<secure>false</secure>")                 # session cookie 不再限定只能走 HTTPS
open(p, "w", encoding="utf-8").write(s)                                          # 寫回部署副本的 web.xml
EOF
cat > "$APP/META-INF/context.xml" <<'EOF'
<?xml version="1.0" encoding="UTF-8"?>
<Context antiJARLocking="true">
     <CookieProcessor sameSiteCookies="lax" />
</Context>
EOF
cat > "$APP/zzz_captcha_peek.jsp" <<'EOF'
<%@ page pageEncoding="UTF-8"%><%= session.getAttribute("captcha") %>
EOF

echo "版本=${REF:-工作目錄} commit=$COMMIT 建置時間=$(date -u +%FT%TZ)" > "$APP/BUILD_INFO.txt"  # 記錄這次部署的是哪個版本，測試結果會一併保存
[ -n "$REF" ] && rm -rf "$SRC"                                                   # 刪掉匯出用的暫存資料夾
echo "建置完成：$(cat "$APP/BUILD_INFO.txt")，共 $(find "$APP/WEB-INF/classes" -name '*.class' | wc -l) 個 class"
