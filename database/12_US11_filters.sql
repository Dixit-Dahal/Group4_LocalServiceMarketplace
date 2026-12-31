SET @maximum=30,@minimum_stars=0,@area='Patan';
SELECT e.id,e.title,e.amount,COALESCE(r.stars,0) AS rating FROM provider_entries e
LEFT JOIN (SELECT provider_id,AVG(rating) AS stars FROM bookings GROUP BY provider_id) r ON r.provider_id=e.provider_id
WHERE e.provider_id=@worker AND e.active=1 AND e.kind='Listing' AND e.amount<=@maximum AND COALESCE(r.stars,0)>=@minimum_stars AND LOCATE(LOWER(@area),LOWER(e.area))>0;
