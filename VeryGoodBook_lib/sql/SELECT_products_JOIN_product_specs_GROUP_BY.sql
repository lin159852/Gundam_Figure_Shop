SELECT id, SUM(product_specs.spec_stock) AS spec_stock
	FROM products
	LEFT OUTER JOIN product_specs ON products.id=product_specs.product_id
    GROUP BY id;

SELECT COUNT(id), name, SUM(product_specs.spec_stock) AS spec_stock
	FROM products
	LEFT OUTER JOIN product_specs ON products.id=product_specs.product_id
    GROUP BY id;

/*E04-a查詢產品清單選項之一*/
SELECT id, product_id, name, unit_price, products.stock AS p_stock, SUM(product_specs.spec_stock) AS spec_stock, 
		IFNULL(SUM(product_specs.spec_stock), products.stock) AS stock,
		GROUP_CONCAT(spec_name ORDER BY ordinal, spec_name) AS spec_name_list, 
        products.photo_url, category, description, release_date, discount
	FROM products
	LEFT OUTER JOIN product_specs ON products.id=product_specs.product_id
    WHERE id=?
    GROUP BY id;

/*VIEW*/
CREATE VIEW products_view AS
SELECT id, product_id, name, unit_price, products.stock AS p_stock, SUM(product_specs.spec_stock) AS spec_stock, 
		IFNULL(SUM(product_specs.spec_stock), products.stock) AS stock,
		GROUP_CONCAT(spec_name ORDER BY ordinal, spec_name) AS spec_name_list, 
        products.photo_url, category, description, release_date, discount
	FROM products
	LEFT OUTER JOIN product_specs ON products.id=product_specs.product_id
    GROUP BY id;