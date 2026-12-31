SELECT u.username,e.title,e.amount,e.area FROM provider_entries e JOIN users u ON u.id=e.provider_id
WHERE e.provider_id=@worker AND e.kind='Listing' AND e.active=1 AND EXISTS(SELECT 1 FROM provider_entries s WHERE s.provider_id=e.provider_id AND s.kind='Skill');
