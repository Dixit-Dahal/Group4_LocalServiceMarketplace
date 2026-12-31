INSERT INTO provider_entries(active,provider_id,kind,title,details,start_year,end_year) SELECT TRUE,user_id,'Experience','Repairs','Repairs',2020,2021 FROM provider_accounts WHERE user_id=@worker;
SET @experience=IF(ROW_COUNT()=1,LAST_INSERT_ID(),NULL);
UPDATE provider_entries SET title='Repairs updated' WHERE id=@experience AND provider_id=@worker AND kind='Experience';
SELECT id,title,details,active FROM provider_entries WHERE id=@experience AND provider_id=@worker;
SAVEPOINT before_remove;
DELETE FROM provider_entries WHERE id=@experience AND provider_id=@worker AND kind='Experience';
ROLLBACK TO SAVEPOINT before_remove;
