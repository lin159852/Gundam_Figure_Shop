/*E05-Ajax查詢產品規格對多顏色*/
SELECT product_id, spec_name, color_name, 
		product_specs_colors.spec_color_stock, 
        product_specs_colors.photo_url, 
        list_price, discount, 
        list_price*(100-discount)/100 AS price, 
        ordinal 
	FROM product_specs_colors
		INNER JOIN products ON product_specs_colors.product_id = products.id
	WHERE product_id=? AND spec_name=?
	ORDER BY product_id, spec_name, ordinal, color_name;