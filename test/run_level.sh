#!/bin/bash
# 執行「一個等級」的負載：固定人數，全部上線(爬升)後再持續 HOLD 秒。
# 用法: ./run_level.sh <結果資料夾> <等級名稱> <人數> <持續秒數> [停留秒數下限] [停留秒數上限] [每秒加入人數]
# 例:   ./run_level.sh results/test1 real1000 1000 60 3 8 100
set -uo pipefail                                                                 # 使用未定義變數時報錯
source "$(dirname "$0")/config.sh"                                               # 載入共用設定

OUT=$1; LABEL=$2; USERS=$3; HOLD=$4                                              # 必要參數：結果資料夾、等級名稱、人數、穩定期秒數
TMIN=${5:-3}; TMAX=${6:-8}; RATE=${7:-100}                                       # 選用參數：停留秒數範圍(預設 3~8)、每秒加入人數(預設 100)
RAMP=$(( (USERS + RATE - 1) / RATE ))                                            # 全部人上線需要幾秒(無條件進位)
PROC_OPT=""                                                                      # 預設單一行程
[ "$LOCUST_PROCESSES" -gt 1 ] && PROC_OPT="--processes $LOCUST_PROCESSES"        # 指定多行程時，讓 Locust 分給多顆 CPU 執行
mkdir -p "$OUT"                                                                  # 確保結果資料夾存在

START=$(date +%s)                                                                # 開始時間(秒)
THINK_MIN=$TMIN THINK_MAX=$TMAX RAW_LOG="$OUT/raw_$LABEL.csv" \
  taskset -c "$LOADGEN_CPUS" "$VENV/bin/locust" -f "$TEST_DIR/locustfile.py" --headless $PROC_OPT \
  -u "$USERS" -r "$RATE" -t "$((RAMP + HOLD))s" --reset-stats --only-summary \
  --csv "$OUT/$LABEL" > "$OUT/locust_$LABEL.log" 2>&1                            # 在壓測專用的 CPU 上執行 Locust；--reset-stats 讓統計從全部上線後才開始
END=$(date +%s)                                                                  # 結束時間(秒)

echo "$LABEL users=$USERS ramp=${RAMP}s hold=${HOLD}s think=${TMIN}-${TMAX}s start=$START end=$END" >> "$OUT/levels.txt"  # 記錄這一級的參數與時間，analyze.py 會用到
WARN=$(grep -c "CPU usage above 90%" "$OUT/locust_$LABEL.log")                   # 壓測工具 CPU 過載的警告次數(過載時這一級的數字較不精確)
echo "[$LABEL] 完成：$USERS 人，壓測工具 CPU 過載警告 $WARN 次"
