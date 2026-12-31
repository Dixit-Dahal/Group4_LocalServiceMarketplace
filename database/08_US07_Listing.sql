SET @category='Plumbing & Pipework';
INSERT INTO provider_entries(active,provider_id,kind,title,category,amount,details,area) SELECT TRUE,user_id,'Listing','Tap repair',@category,25.00,'Tap service','Patan' FROM provider_accounts WHERE user_id=@worker;
SET @listing=IF(ROW_COUNT()=1,LAST_INSERT_ID(),NULL);
UPDATE provider_entries SET title='Tap repair updated' WHERE id=@listing AND provider_id=@worker AND kind='Listing';
SELECT id,title,details,active FROM provider_entries WHERE id=@listing AND provider_id=@worker;
SAVEPOINT before_remove;
DELETE FROM provider_entries WHERE id=@listing AND provider_id=@worker AND kind='Listing';
ROLLBACK TO SAVEPOINT before_remove;
