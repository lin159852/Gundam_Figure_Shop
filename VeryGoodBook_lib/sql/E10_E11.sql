/*E10*/
SELECT id, customer_id, trade_status, created_date, created_time, 
		payment_type, payment_fee, shipping_type, shipping_fee,
        SUM(trade_price * quantity) AS total_amount 
	FROM orders JOIN order_items 
    ON orders.id = order_items.order_id 
    WHERE customer_id="A123456789" 
		AND created_date BETWEEN date_sub(curdate(), INTERVAL 24 MONTH) AND curdate() 
    GROUP BY orders.id 
    ORDER BY created_date DESC, created_time DESC;

/*E11*/
SELECT orders.id, customer_id, trade_status, created_date, created_time, 
		payment_type, payment_fee, payment_note, shipping_type, shipping_fee, shipping_note, 
        recipient_name, recipient_email, recipient_phone, shipping_address, 
        order_id, order_items.product_id, name, order_items.spec_name, order_items.color_name, trade_price, quantity, 
        IFNULL(IFNULL(product_specs_colors.photo_url, product_specs.photo_url), products.photo_url) AS photo_url 
	FROM orders
		JOIN order_items ON orders.id=order_items.order_id 
        JOIN products ON order_items.product_id=products.id 
        LEFT JOIN product_specs ON order_items.product_id=product_specs.product_id 
			AND order_items.spec_name=product_specs.spec_name 
		LEFT JOIN product_specs_colors ON order_items.product_id=product_specs_colors.product_id 
			AND order_items.spec_name=product_specs_colors.spec_name 
            AND order_items.color_name=product_specs_colors.color_name 
		WHERE customer_id="A123456789" AND orders.id="1";