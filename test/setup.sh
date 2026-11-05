#!/bin/bash
# 一次性環境準備：下載測試用的 Tomcat 9，並建立裝好 Locust 與 matplotlib 的 Python 虛擬環境。
# 用法: ./setup.sh        (需要 Linux、Java 11 以上、Python 3.10 以上、curl)
set -euo pipefail                                                                # 任何指令失敗就立刻停止，避免帶著錯誤繼續做下去
source "$(dirname "$0")/config.sh"                                               # 載入共用設定(WORK_DIR、TOMCAT_HOME、VENV 等)

mkdir -p "$WORK_DIR"                                                             # 建立工作資料夾 test/.work
if [ ! -x "$TOMCAT_HOME/bin/catalina.sh" ]; then                                 # 還沒有 Tomcat 才需要下載
  URL="https://archive.apache.org/dist/tomcat/tomcat-9/v$TOMCAT_VERSION/bin/apache-tomcat-$TOMCAT_VERSION.tar.gz"  # Apache 官方封存站的下載網址
  echo "下載 Tomcat $TOMCAT_VERSION ..."
  curl -fsSL "$URL" | tar -xz -C "$WORK_DIR"                                     # 邊下載邊解壓縮到工作資料夾
  rm -rf "$TOMCAT_HOME/webapps/"{docs,examples,host-manager,manager}             # 刪掉 Tomcat 附帶的範例程式，測試用不到，也減少啟動時間
fi

if [ ! -x "$VENV/bin/locust" ]; then                                             # 還沒有虛擬環境(或沒裝 locust)才需要建立
  echo "建立 Python 虛擬環境並安裝套件 ..."
  "${PYTHON:-python3}" -m venv "$VENV"                                           # 建立獨立的虛擬環境，不會影響系統內建的 Python 套件
  "$VENV/bin/pip" install -q -r "$TEST_DIR/requirements.txt"                    # 安裝 requirements.txt 指定版本的 locust、matplotlib 與 aiosmtpd
fi

echo "環境準備完成：Tomcat = $TOMCAT_HOME，Python 虛擬環境 = $VENV"
