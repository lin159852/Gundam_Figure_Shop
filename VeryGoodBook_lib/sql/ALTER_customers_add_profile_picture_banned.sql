-- 修復dump過舊的問題: dumps/Dump20250116/gfs_customers.sql的customers資料表
-- 缺少後來新增的大頭貼(profile_picture)與防黃牛(banned)兩個欄位，
-- 但目前CustomersDAO的每一個SELECT都會讀取這兩欄，
-- 用舊dump重建的資料庫連登入功能都會直接報錯(Unknown column 'profile_picture')，
-- 因此用舊dump重建資料庫後，必須接著執行本指令補上欄位。
-- 適用: Dump20250116(含)以前的dump。Dump20250123、Dump20250124已有profile_picture、只缺banned，
-- 請改成只執行 ALTER TABLE customers ADD COLUMN banned INT NOT NULL DEFAULT 0; Dump20250202以後兩欄都有，不需要本指令。
USE gfs;

ALTER TABLE customers
	ADD COLUMN profile_picture VARCHAR(100) NULL,       -- 會員大頭貼圖片位址(ImageUploadServlet上傳後寫入)，允許NULL代表尚未上傳
	ADD COLUMN banned INT NOT NULL DEFAULT 0;           -- 防黃牛功能的封鎖旗標(0:正常 1:封鎖中)，AnswerServlet答錯時設為1

-- 測試用查詢: 確認兩個欄位已存在
DESCRIBE customers;
