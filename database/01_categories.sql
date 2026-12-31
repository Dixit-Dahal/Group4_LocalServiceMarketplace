USE localservicemarketplace;
INSERT INTO market_categories(label,position_no) SELECT 'Laptop & IT Repair',1 WHERE NOT EXISTS (SELECT 1 FROM market_categories WHERE label='Laptop & IT Repair');
INSERT INTO market_categories(label,position_no) SELECT 'Electrical & Wiring',2 WHERE NOT EXISTS (SELECT 1 FROM market_categories WHERE label='Electrical & Wiring');
INSERT INTO market_categories(label,position_no) SELECT 'Plumbing & Pipework',3 WHERE NOT EXISTS (SELECT 1 FROM market_categories WHERE label='Plumbing & Pipework');
INSERT INTO market_categories(label,position_no) SELECT 'Home Appliances',4 WHERE NOT EXISTS (SELECT 1 FROM market_categories WHERE label='Home Appliances');
INSERT INTO market_categories(label,position_no) SELECT 'Deep Cleaning',5 WHERE NOT EXISTS (SELECT 1 FROM market_categories WHERE label='Deep Cleaning');
INSERT INTO market_categories(label,position_no) SELECT 'Carpentry & Woodwork',6 WHERE NOT EXISTS (SELECT 1 FROM market_categories WHERE label='Carpentry & Woodwork');