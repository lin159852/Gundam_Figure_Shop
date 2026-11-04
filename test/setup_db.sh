#!/bin/bash
# 重建測試用資料庫 gfs：刪掉舊的、重新建立、匯入 repo 內的 dump，再補上程式需要的欄位與資料表。
# 每次執行都會回到完全相同的初始資料，讓每一輪測試的條件一致。
# 用法: ./setup_db.sh     (MySQL 必須已啟動，且 root 密碼要與 mysql_jdbc.properties 相同)
set -euo pipefail                                                                # 任何指令失敗就立刻停止
source "$(dirname "$0")/config.sh"                                               # 載入共用設定與 db 函式

SQL_DIR="$REPO_DIR/VeryGoodBook_lib/sql"                                         # 補充 SQL 腳本所在的資料夾
DUMP_DIR="$REPO_DIR/VeryGoodBook_lib/dumps/Dump20250116"                         # 各資料表 dump 所在的資料夾

if ! db -e "SELECT 1" >/dev/null 2>&1; then                                      # 先試著連線，連不上就說明原因後結束
  echo "無法用 $DB_USER/$DB_PWD 連上 MySQL。請先啟動 MySQL(./server.sh start)，"
  echo "並確認 root 密碼與 VeryGoodBook_lib/src/uuu/gfs/service/mysql_jdbc.properties 相同。"
  exit 1
fi

db -e "DROP DATABASE IF EXISTS gfs; CREATE DATABASE gfs CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;"  # 刪掉舊資料庫並重新建立空的 gfs
for f in "$DUMP_DIR"/gfs_*.sql; do                                               # 依序處理每一個資料表的 dump 檔
  db gfs < "$f"                                                                  # 匯入(dump 開頭會暫時關閉外鍵檢查，所以匯入順序不影響)
done
db gfs < "$SQL_DIR/ALTER_customers_add_profile_picture_banned.sql" > /dev/null   # 補上舊 dump 缺少的大頭貼與防黃牛欄位(否則連登入都會出錯)
db gfs < "$SQL_DIR/CREATE_password_reset_tokens.sql" > /dev/null                 # 建立忘記密碼功能使用的資料表

db gfs -N -e "SELECT CONCAT('資料庫重建完成：商品 ', COUNT(*), ' 筆') FROM products;
              SELECT CONCAT('              會員 ', COUNT(*), ' 筆') FROM customers;"   # 印出筆數確認匯入成功
