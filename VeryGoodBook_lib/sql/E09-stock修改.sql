SELECT * FROM vgb.products;/*1(1)~6*/ 
SELECT * FROM vgb.product_specs;/*7-威力型(1), 8, 11, 12*/
SELECT * FROM vgb.product_specs_colors;/*9-特殊型-綠(1), 10-藍(1), 11, 12*/

/*E09: 庫存修改測試*/
/* testCase1: A123123123, 1(9-1), 7-威力型(7-1), 9-特殊型-綠(9-1), 10-藍(8-1) */
UPDATE products SET stock=9-1 WHERE id=1;
UPDATE product_specs SET spec_stock=7-1 WHERE product_id=7 AND spec_name="威力型";
UPDATE product_specs_colors SET spec_color_stock=9-1 WHERE product_id=9 AND spec_name="特殊型" AND color_name="綠";
UPDATE product_specs_colors SET spec_color_stock=8-1 WHERE product_id=10 AND spec_name="" AND color_name="藍";

/* testCase2: A123456789, 1(5) */
/* testCase3: A123456798, 1(4) */
UPDATE products SET stock=9-1 WHERE id=1;/* 8 */
UPDATE products SET stock=9-5 WHERE id=1;/* 庫存修改混亂 */
UPDATE products SET stock=9-4 WHERE id=1;/* 庫存修改混亂 */

UPDATE products SET stock=stock-1 WHERE id=1 AND stock>=1;
UPDATE products SET stock=stock-5 WHERE id=1 AND stock>=5;
UPDATE products SET stock=stock-4 WHERE id=1 AND stock>=4;/* 發生庫存不足, 傳回修改筆數為0 */

/*E09: 庫存修改*/
UPDATE products SET stock=stock-? WHERE stock>=? AND id=?;
UPDATE product_specs SET spec_stock=spec_stock-? WHERE spec_stock>=? AND product_id=? AND spec_name=?;
UPDATE product_specs_colors SET spec_color_stock=spec_color_stock-? WHERE spec_color_stock>=? AND product_id=? AND spec_name=? AND color_name=?;


start transaction;
	UPDATE products SET stock=stock-1 WHERE stock>=1 AND id=1;
	UPDATE product_specs SET spec_stock=spec_stock-3 WHERE spec_stock>=3 AND product_id=7 AND spec_name="威力型";
	UPDATE product_specs_colors SET spec_color_stock=spec_color_stock-2 WHERE spec_color_stock>=2 AND product_id=9 AND spec_name="特殊型" AND color_name="綠";
	UPDATE product_specs_colors SET spec_color_stock=spec_color_stock-1 WHERE spec_color_stock>=1 AND product_id=10 AND spec_name="" AND color_name="藍";
commit;