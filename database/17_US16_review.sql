SET @stars=5;
UPDATE bookings b JOIN service_requests s ON s.id=b.request_id SET b.rating=@stars,b.review='Fixture review' WHERE b.request_id=@request AND s.user_id=@customer AND s.status='Completed' AND b.rating IS NULL AND @stars BETWEEN 1 AND 5;
SELECT b.request_id,b.rating,b.review FROM bookings b WHERE b.request_id=@request AND b.provider_id=@worker;
ROLLBACK;
SELECT COUNT(*) AS remaining_demo_users FROM users WHERE id IN (@customer,@worker);
SET @customer=NULL,@worker=NULL,@actor=NULL,@request=NULL,@listing=NULL,@run=NULL,@setyu_demo=NULL;
