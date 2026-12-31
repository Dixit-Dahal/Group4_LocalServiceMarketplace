-- Database lifecycle only. Production payment status must come from a verified Stripe response.
SELECT t.amount,t.paid_at FROM booking_terms t JOIN service_requests s ON s.id=t.request_id WHERE s.user_id=@customer AND s.id=@request AND s.status='Confirmed' FOR UPDATE;
UPDATE booking_terms SET checkout_id=CONCAT('cs_test_',REPLACE(@run,'-','')) WHERE request_id=@request AND checkout_id IS NULL AND paid_at IS NULL;
SAVEPOINT before_expiry;
UPDATE booking_terms SET checkout_id=NULL,attempt=attempt+1 WHERE request_id=@request AND paid_at IS NULL AND checkout_id IS NOT NULL;
ROLLBACK TO SAVEPOINT before_expiry;
UPDATE booking_terms SET paid_at=NOW() WHERE request_id=@request AND checkout_id=CONCAT('cs_test_',REPLACE(@run,'-','')) AND paid_at IS NULL;
SELECT paid_at IS NOT NULL AS simulated_paid FROM booking_terms WHERE request_id=@request;
