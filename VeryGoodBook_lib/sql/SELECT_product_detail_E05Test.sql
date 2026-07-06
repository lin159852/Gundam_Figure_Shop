SELECT id, 
		name, 
        GROUP_CONCAT(product_specs.spec_name) AS spec_name, 
        GROUP_CONCAT(product_colors.color_name) AS color_list, 
        COUNT(product_colors.color_name) AS color_count, 
        list_price, 
		unit_price, 
        products.stock, 
        SUM(spec_color_stock) AS color_total_stock, 
        IFNULL(SUM(spec_color_stock), spec_stock) AS spec_stock, 
        products.photo_url, 
        category, 
        description, 
        release_date, 
        discount, 
        product_specs.photo_url AS spec_photo, 
        product_specs.ordinal 
	FROM products 
    LEFT JOIN product_specs ON products.id=product_specs.product_id 
    LEFT JOIN product_colors ON products.id=product_colors.product_id 
    LEFT JOIN product_specs_colors ON products.id=product_specs_colors.product_id 
		AND product_specs.spec_name=product_specs_colors.spec_name 
        AND product_colors.color_name=product_specs_colors.color_name 
        AND product_specs.spec_name IS NULL AND product_colors.color_name IS NULL 
    GROUP BY id, product_specs.spec_name, list_price;