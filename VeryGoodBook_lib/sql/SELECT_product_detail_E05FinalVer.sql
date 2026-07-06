/*E05最終完成版*/
SELECT id, 
		name, 
        product_specs.spec_name, 
		MAX(product_specs_colors.spec_name) AS color_spec_name, 
        GROUP_CONCAT(color_name) AS color_list, 
        COUNT(color_name) AS color_count, 
		unit_price, 
        IFNULL(SUM(product_specs_colors.spec_color_stock), products.stock) AS stock, 
        SUM(product_specs_colors.spec_color_stock) AS color_total_stock, 
        IFNULL(SUM(product_specs_colors.spec_color_stock), product_specs.spec_stock) AS spec_stock, 
        products.photo_url, 
        category, 
        description, 
        release_date, 
        discount, 
        product_specs.product_id, 
        icon_url, 
        product_specs.photo_url AS spec_photo, 
        product_specs.ordinal 
	FROM products 
    LEFT JOIN product_specs ON products.id=product_specs.product_id 
    LEFT JOIN product_specs_colors ON products.id=product_specs_colors.product_id 
		AND (product_specs.spec_name=product_specs_colors.spec_name OR product_specs.spec_name IS NULL) 
	WHERE id=? 
    GROUP BY id, product_specs.spec_name;

/*VIEW*/
CREATE VIEW product_detail_view AS 
SELECT id, 
		name, 
        product_specs.spec_name, 
		MAX(product_specs_colors.spec_name) AS color_spec_name, 
        GROUP_CONCAT(color_name) AS color_list, 
        COUNT(color_name) AS color_count, 
		unit_price, 
        IFNULL(SUM(product_specs_colors.spec_color_stock), products.stock) AS stock, 
        SUM(product_specs_colors.spec_color_stock) AS color_total_stock, 
        IFNULL(SUM(product_specs_colors.spec_color_stock), product_specs.spec_stock) AS spec_stock, 
        products.photo_url, 
        category, 
        description, 
        release_date, 
        discount, 
        product_specs.product_id, 
        icon_url, 
        product_specs.photo_url AS spec_photo, 
        product_specs.ordinal 
	FROM products 
    LEFT JOIN product_specs ON products.id=product_specs.product_id 
    LEFT JOIN product_specs_colors ON products.id=product_specs_colors.product_id 
		AND (product_specs.spec_name=product_specs_colors.spec_name OR product_specs.spec_name IS NULL)
    GROUP BY id, product_specs.spec_name;