/* CROSS JOIN */
SELECT * FROM products
	JOIN product_specs;

/* INNER JOIN */
SELECT * FROM products
	JOIN product_specs ON products.id=product_specs.product_id
    WHERE id=7;

/*** E05 LEFT OUTER JOIN ***/
SELECT id, name, unit_price, stock, products.photo_url, category, description, release_date, discount, 
		product_id, spec_name, spec_stock, icon_url, product_specs.photo_url AS spec_photo, ordinal 
	FROM products
	LEFT OUTER JOIN product_specs ON products.id=product_specs.product_id
    WHERE id=?;

/* RIGHT OUTER JOIN */
SELECT * FROM products
	RIGHT OUTER JOIN product_specs ON products.id=product_specs.product_id
    WHERE id=1;