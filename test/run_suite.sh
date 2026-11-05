#!/bin/bash
# 執行一整套壓力測試：暖機 → 零停頓爆量(BURST_LEVELS) → 真實情境逐級加人(REAL_LEVELS)，同時記錄伺服器資源。
# 用法: ./run_suite.sh <測試名稱>          結果放在 test/results/<測試名稱>/ (不進版控，整理後再放進 reports)
# 例:   BURST_LEVELS="50 100" REAL_LEVELS="500 1000" ./run_suite.sh 快速試跑
# 執行前請先 ./build_deploy.sh [版本] 部署要測的程式，並 ./server.sh restart 讓 Tomcat 從乾淨的狀態開始。
set -uo pipefail                                                                 # 使用未定義變數時報錯
source "$(dirname "$0")/config.sh"                                               # 載入共用設定與 db 函式

NAME=${1:?請指定測試名稱}                                                         # 測試名稱(必要)，同時也是結果資料夾名稱
OUT="$TEST_DIR/results/$NAME"                                                    # 結果資料夾
BURST_LEVELS="${BURST_LEVELS:-50 100 200 400}"                                   # 零停頓爆量測試的同時人數
REAL_LEVELS="${REAL_LEVELS:-500 1000 1500 2000 2500 3000 4000}"                  # 真實情境(每頁停留 3~8 秒)的在線人數
HOLD="${HOLD:-60}"                                                               # 真實情境每一級在全部上線後持續幾秒
mkdir -p "$OUT"                                                                  # 建立結果資料夾

cp "$TOMCAT_HOME/webapps/gfs/BUILD_INFO.txt" "$OUT/" 2>/dev/null                 # 保存這次測的是哪個版本
db -N -e "SHOW GLOBAL STATUS WHERE Variable_name IN ('Connections','Ssl_accepts')" > "$OUT/mysql_status_before.txt"  # 測試前的累計連線數與 TLS 握手次數
taskset -c "$LOADGEN_CPUS" "$VENV/bin/python" "$TEST_DIR/monitor.py" "$OUT/monitor.csv" 2 &   # 在背景啟動監控，每 2 秒取樣
MON=$!                                                                           # 記下監控程式的行程編號，結束時才能停掉它

"$TEST_DIR/run_level.sh" "$OUT" warmup 100 40 0.5 1.5 50                         # 暖機：讓 JVM 先把程式編譯最佳化，避免第一級的數字偏慢
for n in $BURST_LEVELS; do                                                       # 爆量測試：每個人不停頓地連續點擊
  "$TEST_DIR/run_level.sh" "$OUT" "burst$n" "$n" 45 0 0 100
  sleep 5                                                                        # 每級之間休息 5 秒，讓前一級的連線收尾
done
for n in $REAL_LEVELS; do                                                        # 真實情境：每頁停留 3~8 秒，逐級加人
  "$TEST_DIR/run_level.sh" "$OUT" "real$n" "$n" "$HOLD" 3 8 100
  sleep 10                                                                       # 每級之間休息 10 秒
done

kill "$MON"                                                                      # 停止監控
db -N -e "SHOW GLOBAL STATUS WHERE Variable_name IN ('Connections','Ssl_accepts')" > "$OUT/mysql_status_after.txt"  # 測試後的累計連線數與 TLS 握手次數
"$VENV/bin/python" "$TEST_DIR/analyze.py" "$OUT"                                 # 統計結果並印出總表
