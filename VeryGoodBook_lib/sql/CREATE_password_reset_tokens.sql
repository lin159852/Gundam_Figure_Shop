-- 忘記密碼功能使用的重設密碼憑證(token)資料表
-- 使用前請先在gfs資料庫執行本指令建立資料表
USE gfs;

CREATE TABLE IF NOT EXISTS `password_reset_tokens` (
  `token` char(32) NOT NULL,                                     -- 重設密碼憑證(亂數產生)
  `customer_id` char(10) NOT NULL,                               -- 申請重設密碼的會員id
  `expires_at` datetime NOT NULL,                                -- 憑證到期時間
  `used` tinyint NOT NULL DEFAULT '0',                           -- 是否已使用或已失效(0:有效 1:失效)
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,      -- 申請時間
  PRIMARY KEY (`token`),
  KEY `fk_reset_tokens_customers_idx` (`customer_id`),
  CONSTRAINT `fk_reset_tokens_customers` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 測試用查詢
SELECT * FROM password_reset_tokens;
