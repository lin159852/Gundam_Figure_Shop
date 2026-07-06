INSERT INTO orders
			(id, customer_id, created_date, created_time, 
            payment_type, payment_fee, shipping_type, shipping_fee, 
            recipient_name, recipient_email, recipient_phone, shipping_address)
		VALUES(?,?,?,?, ?,?,?,?, ?,?,?,?);

INSERT INTO order_items
			(order_id, product_id, spec_name, color_name, trade_price, quantity)
		VALUES(?,?, ?,?, ?,?);