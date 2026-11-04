#!/bin/bash
# 壓力測試共用設定：其他 .sh 腳本開頭都會 source(載入) 這個檔案。
# 每個變數都可以在執行前用環境變數覆寫，例如：SERVER_CPUS=0-1 LOADGEN_CPUS=2-3 ./run_suite.sh 我的測試

export TEST_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"               # 這些腳本所在的 test 資料夾(絕對路徑)
export REPO_DIR="$(cd "$TEST_DIR/.." && pwd)"                                    # repo 根目錄(test 的上一層)
export WORK_DIR="${WORK_DIR:-$TEST_DIR/.work}"                                   # 下載的 Tomcat 與 Python 虛擬環境放這裡(已列入 .gitignore，不進版控)
export TOMCAT_VERSION="${TOMCAT_VERSION:-9.0.98}"                                # 專案使用 javax.servlet，只能用 Tomcat 9(Tomcat 10 以後改成 jakarta 會跑不起來)
export TOMCAT_HOME="${TOMCAT_HOME:-$WORK_DIR/apache-tomcat-$TOMCAT_VERSION}"      # 測試用 Tomcat 的安裝位置
export CATALINA_PID="$TOMCAT_HOME/temp/catalina.pid"                             # 讓 catalina.sh 記錄 Tomcat 的行程編號，停止時才能確實關掉
export VENV="${VENV:-$WORK_DIR/venv}"                                            # Python 虛擬環境(裝 locust 與 matplotlib)
export TARGET_HOST="${TARGET_HOST:-http://127.0.0.1:8080}"                       # 被測網站的位址；不要用 localhost，ConvertToIPAddressFilter 會把它轉址
export DB_USER="${DB_USER:-root}"                                                # MySQL 帳號(要與 mysql_jdbc.properties 相同)
export DB_PWD="${DB_PWD:-1234}"                                                  # MySQL 密碼(要與 mysql_jdbc.properties 相同)
export SERVER_CPUS="${SERVER_CPUS:-0-2}"                                         # Tomcat 與 MySQL 只能使用的 CPU 核心編號
export LOADGEN_CPUS="${LOADGEN_CPUS:-3}"                                         # 壓測工具(Locust)只能使用的 CPU 核心編號，與伺服器分開才不會互搶 CPU
export LOCUST_PROCESSES="${LOCUST_PROCESSES:-1}"                                 # Locust 要開幾個行程(一個行程最多只能吃滿一顆 CPU)

db() {                                                                           # 呼叫 mysql 指令的共用函式，用法跟 mysql 一樣，例如 db gfs -e "SELECT 1"
  local cnf                                                                      # 暫存設定檔的路徑
  cnf="$(mktemp)"                                                                # 建立一個暫存檔
  printf '[client]\nuser=%s\npassword=%s\ndefault-character-set=utf8mb4\n' \
    "$DB_USER" "$DB_PWD" > "$cnf"                                                # 帳密寫在暫存檔裡傳給 mysql，避免出現「密碼放在指令列不安全」的警告
  mysql --defaults-extra-file="$cnf" "$@"                                        # 執行 mysql，其餘參數原封不動傳進去
  local rc=$?                                                                    # 記住 mysql 的結束代碼(成功為 0)
  rm -f "$cnf"                                                                   # 用完立刻刪掉暫存檔，不留下密碼
  return $rc                                                                     # 把 mysql 的成功/失敗結果回傳給呼叫者
}
