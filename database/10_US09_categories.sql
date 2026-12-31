SELECT label FROM market_categories ORDER BY position_no,label;
SELECT e.id,e.title FROM provider_entries e JOIN market_categories c ON c.label=e.category WHERE e.provider_id=@worker AND e.kind='Listing' AND e.active=1 AND c.label=@category;
