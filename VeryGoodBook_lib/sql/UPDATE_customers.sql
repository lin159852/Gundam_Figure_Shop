UPDATE customers
	SET email=?, phone=?, password=?, name=?, gender=?, birthday=?, address=?, subscribed=?, discount=?
	WHERE id = ?;