SET @keyword='tap';
SELECT e.id,e.title FROM provider_entries e JOIN users u ON u.id=e.provider_id WHERE e.provider_id=@worker AND e.kind='Listing' AND e.active=1 AND LOCATE(LOWER(@keyword),LOWER(CONCAT_WS(' ',e.title,e.details,e.category,u.username)))>0;
