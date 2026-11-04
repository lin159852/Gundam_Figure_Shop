#!/bin/bash
# 改善前後對照：用同一套測試依序測兩個版本(每個版本都從重建資料庫、重新部署、重啟 Tomcat 開始)，最後畫出對照圖。
# 用法: ./run_ab.sh <改善前的git版本> <改善後的git版本> <測試名稱>
# 例:   ./run_ab.sh 15a23fe 1acd652 連線池
# 結果: results/<測試名稱>_before/、results/<測試名稱>_after/、results/<測試名稱>_compare/(對照圖)
#
# 可用環境變數調整(其餘見 config.sh 與 run_suite.sh)：
#   BEFORE_BURST_LEVELS / AFTER_BURST_LEVELS   兩個版本各自的爆量測試人數(預設都用 BURST_LEVELS)
#   BEFORE_REAL_LEVELS  / AFTER_REAL_LEVELS    兩個版本各自的真實情境人數(預設都用 REAL_LEVELS)
#   CHART_SUBTITLE                             對照圖的副標題(測試環境說明)
set -uo pipefail                                                                 # 使用未定義變數時報錯
source "$(dirname "$0")/config.sh"                                               # 載入共用設定
cd "$TEST_DIR"                                                                   # 以下指令都在 test 資料夾執行

BEFORE=${1:?請指定改善前的版本}; AFTER=${2:?請指定改善後的版本}; NAME=${3:?請指定測試名稱}
DEF_BURST="${BURST_LEVELS:-50 100 200 400}"                                      # 沒有個別指定時的爆量等級
DEF_REAL="${REAL_LEVELS:-500 1000 1500 2000 2500 3000 4000}"                     # 沒有個別指定時的真實情境等級

for side in before after; do                                                     # 先測改善前，再測改善後
  if [ "$side" = before ]; then
    REF=$BEFORE; BL="${BEFORE_BURST_LEVELS:-$DEF_BURST}"; RL="${BEFORE_REAL_LEVELS:-$DEF_REAL}"
  else
    REF=$AFTER;  BL="${AFTER_BURST_LEVELS:-$DEF_BURST}";  RL="${AFTER_REAL_LEVELS:-$DEF_REAL}"
  fi
  echo "========== ${NAME}_$side：版本 $REF =========="
  ./setup_db.sh || exit 1                                                        # 1. 資料庫回到初始資料
  ./build_deploy.sh "$REF" || exit 1                                             # 2. 建置並部署這個版本
  ./server.sh restart                                                            # 3. Tomcat 從乾淨的 JVM 開始(並固定 CPU 核心)
  BURST_LEVELS="$BL" REAL_LEVELS="$RL" ./run_suite.sh "${NAME}_$side"            # 4. 跑整套測試
done

"$VENV/bin/python" chart_compare.py "results/${NAME}_before" "results/${NAME}_after" \
  "results/${NAME}_compare" --subtitle "${CHART_SUBTITLE:-}"                     # 5. 畫出改善前後對照圖
