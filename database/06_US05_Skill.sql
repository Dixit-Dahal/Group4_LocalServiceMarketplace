INSERT INTO provider_entries(active,provider_id,kind,title) SELECT TRUE,user_id,'Skill','Plumber' FROM provider_accounts WHERE user_id=@worker;
SET @skill=IF(ROW_COUNT()=1,LAST_INSERT_ID(),NULL);
UPDATE provider_entries SET title='Plumber updated' WHERE id=@skill AND provider_id=@worker AND kind='Skill';
SELECT id,title,details,active FROM provider_entries WHERE id=@skill AND provider_id=@worker;
SAVEPOINT before_remove;
DELETE FROM provider_entries WHERE id=@skill AND provider_id=@worker AND kind='Skill';
ROLLBACK TO SAVEPOINT before_remove;
