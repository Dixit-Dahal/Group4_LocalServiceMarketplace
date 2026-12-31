INSERT INTO service_requests(user_id,category,title,description,preferred_date,time_window,location)
SELECT u.id,c.label,'Fixture tap','Repair a tap',CURRENT_DATE,'Morning','Demo Street' FROM users u JOIN market_categories c ON c.label=@category WHERE u.id=@customer AND NOT EXISTS(SELECT 1 FROM provider_accounts p WHERE p.user_id=u.id);
SET @request=IF(ROW_COUNT()=1,LAST_INSERT_ID(),NULL);
UPDATE service_requests SET location='Demo Square' WHERE id=@request AND user_id=@customer AND status='Pending';
SELECT id,category,title,description,preferred_date,time_window,location,status FROM service_requests WHERE id=@request AND user_id=@customer;
