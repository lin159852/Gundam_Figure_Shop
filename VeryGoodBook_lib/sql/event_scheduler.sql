SELECT @@event_scheduler;
SET GLOBAL event_scheduler = ON;
show events;

CREATE EVENT IF NOT EXISTS
    ban_timer
    ON SCHEDULE AT CURRENT_TIMESTAMP + INTERVAL 20 SECOND
    ON COMPLETION NOT PRESERVE
    DO
    UPDATE customers SET status=1, banned=1 WHERE id='A123123123';