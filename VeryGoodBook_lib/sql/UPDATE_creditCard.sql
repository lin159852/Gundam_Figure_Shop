UPDATE orders 
	SET trade_status=2, payment_note=? 
    WHERE customer_id=? AND id=? AND status=0 AND payment_type="CARD";