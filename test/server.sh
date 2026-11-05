#!/bin/bash
# 啟動 / 停止 / 重新啟動 測試用的 MySQL 與 Tomcat，並把它們固定在 SERVER_CPUS 指定的 CPU 核心上。
# 用法: ./server.sh start | stop | restart | mysql      (mysql = 只啟動 MySQL)
set -uo pipefail                                                                 # 使用未定義變數時報錯；管線中任一段失敗就算失敗
source "$(dirname "$0")/config.sh"                                               # 載入共用設定與 db 函式

start_mysql() {                                                                  # 確保 MySQL 已啟動並固定 CPU 核心
  if ! db -e "SELECT 1" >/dev/null 2>&1; then                                    # 連不上才需要啟動
    service mysql start >/dev/null 2>&1 || {                                     # 一般 Linux 用 service 啟動；失敗(例如容器內沒有服務管理員)就改用下面的方式
      mkdir -p /var/run/mysqld && chown mysql:mysql /var/run/mysqld              # 建立 MySQL 放 socket 檔的資料夾
      (mysqld --user=mysql >/dev/null 2>&1 &)                                    # 直接在背景執行 mysqld
    }
    for _ in $(seq 1 30); do db -e "SELECT 1" >/dev/null 2>&1 && break; sleep 1; done  # 每秒試一次，最多等 30 秒直到可以連線
  fi
  taskset -a -cp "$SERVER_CPUS" "$(pidof mysqld)" >/dev/null                     # -a 代表 MySQL 的所有執行緒都只能跑在伺服器核心上
  echo "MySQL 已就緒(CPU 核心 $SERVER_CPUS)"
}

clear_stale_pid() {                                                              # 清掉過期的 Tomcat 行程編號檔
  if [ -f "$CATALINA_PID" ] && ! grep -qs "org.apache.catalina.startup.Bootstrap" "/proc/$(cat "$CATALINA_PID")/cmdline"; then  # 檔案裡的編號不是正在執行的 Tomcat
    rm -f "$CATALINA_PID"                                                        # 例如容器重開過，這個編號現在可能是別的程式，留著會讓 stop 誤殺它、讓 start 誤以為 Tomcat 還在跑
  fi
}

start_tomcat() {                                                                 # 啟動 Tomcat 並等到網站可以回應
  clear_stale_pid                                                                # 先清掉過期的行程編號檔，否則 Tomcat 可能拒絕啟動
  taskset -c "$SERVER_CPUS" "$TOMCAT_HOME/bin/catalina.sh" start >/dev/null      # 用 taskset 啟動，Tomcat 從頭到尾只會用到伺服器核心
  for _ in $(seq 1 60); do                                                       # 每秒檢查一次，最多等 60 秒
    curl -s -o /dev/null "$TARGET_HOST/gfs/index.jsp" && break                   # 首頁能回應就代表網站已經部署好
    sleep 1
  done
  echo "Tomcat 已啟動：$TARGET_HOST/gfs/ (CPU 核心 $SERVER_CPUS)"
}

stop_tomcat() {                                                                  # 停止 Tomcat
  clear_stale_pid                                                                # 只用確定是 Tomcat 的行程編號，避免強制結束到別的程式
  "$TOMCAT_HOME/bin/catalina.sh" stop 10 -force >/dev/null 2>&1                  # 先正常關閉，10 秒內沒結束就強制結束(需要 CATALINA_PID)
  echo "Tomcat 已停止"
}

case "${1:-}" in                                                                 # 依照第一個參數決定要做什麼
  start)   start_mysql; start_tomcat ;;
  stop)    stop_tomcat ;;                                                        # MySQL 保持執行，資料庫不受影響
  restart) stop_tomcat; start_mysql; start_tomcat ;;                             # 重新啟動 Tomcat 可以讓每一輪測試都從乾淨的 JVM 開始
  mysql)   start_mysql ;;                                                        # 只需要資料庫時(例如重建資料庫前)
  *)       echo "用法: $0 start | stop | restart | mysql"; exit 1 ;;
esac
