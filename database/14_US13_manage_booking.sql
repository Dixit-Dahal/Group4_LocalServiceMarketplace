SELECT status FROM service_requests WHERE id=@request AND user_id=@customer FOR UPDATE;
INSERT INTO bookings(request_id,provider_id)
SELECT s.id,e.provider_id FROM service_requests s JOIN provider_entries e ON e.category=s.category
WHERE s.id=@request AND s.user_id=@customer AND s.status='Pending' AND s.preferred_date>=CURRENT_DATE AND e.id=@listing AND e.kind='Listing' AND e.active=1 AND e.provider_id=@worker AND EXISTS(SELECT 1 FROM provider_entries sk WHERE sk.provider_id=@worker AND sk.kind='Skill');
INSERT INTO booking_terms(request_id,service_title,amount) SELECT b.request_id,e.title,e.amount FROM bookings b JOIN provider_entries e ON e.provider_id=b.provider_id WHERE b.request_id=@request AND e.id=@listing;
UPDATE service_requests SET status='Assigned' WHERE id=@request AND user_id=@customer AND status='Pending' AND EXISTS(SELECT 1 FROM bookings WHERE request_id=@request);
SAVEPOINT before_cancel;
UPDATE service_requests s JOIN bookings b ON b.request_id=s.id JOIN booking_terms t ON t.request_id=s.id SET s.status='Cancelled',b.cancelled_at=NOW() WHERE s.id=@request AND b.request_id=@request AND s.user_id=@customer AND s.status IN ('Assigned','Confirmed') AND t.checkout_id IS NULL AND t.paid_at IS NULL;
SELECT status FROM service_requests WHERE id=@request;
ROLLBACK TO SAVEPOINT before_cancel;
UPDATE service_requests s JOIN bookings b ON b.request_id=s.id SET s.status='Confirmed',b.confirmed_at=NOW() WHERE s.id=@request AND b.request_id=@request AND b.provider_id=@worker AND s.status='Assigned' AND s.preferred_date>=CURRENT_DATE;
