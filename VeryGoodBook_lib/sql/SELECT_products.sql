/* E04-a 查詢全部 */
SELECT id, name, unit_price, stock, photo_url, category, 
		description, release_date, discount FROM products;

/* E04-b 用關鍵字查詢產品 */
SELECT id, name, unit_price, stock, photo_url, category, 
		description, release_date, discount FROM products
        WHERE name LIKE "%自由%";

/* E04-c 最新上架 */
SELECT id, name, unit_price, stock, photo_url, category, 
		description, release_date, discount FROM products
        WHERE release_date BETWEEN date_sub(curdate(), INTERVAL 7 DAY) AND curdate();

SELECT id, name, unit_price, stock, photo_url, category, 
		description, release_date, discount FROM products
        ORDER BY release_date DESC LIMIT 5; /*ORDER BY ran()*/

/* E04-d 依分類查詢 */
SELECT id, name, unit_price, stock, photo_url, category, 
		description, release_date, discount FROM products
        WHERE category=?;
/* 依ID查詢，但功能太陽春，不推薦使用 */
SELECT id, name, unit_price, stock, photo_url, category, 
		description, release_date, discount FROM products
        WHERE id=?;

/* E04-d 依價格查詢 */
SELECT id, name, unit_price, stock, photo_url, category, 
		description, release_date, discount, unit_price*(100-discount)/100 AS special_price
        FROM products
        HAVING special_price BETWEEN ? AND ?;