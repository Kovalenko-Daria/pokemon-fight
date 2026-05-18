ALTER TABLE skill ADD COLUMN cooldown INTEGER NOT NULL DEFAULT 0;

UPDATE skill
SET cooldown = CASE name
    WHEN 'Thunder stone' THEN 5000
    WHEN 'Sparkling stone' THEN 5000
    WHEN 'Ice stone' THEN 5000
    WHEN 'Iron ball' THEN 5000
    WHEN 'Fire stone' THEN 3000
    WHEN 'Heal ball' THEN 3000
    WHEN 'Nest ball' THEN 3000
    WHEN 'Dawn stone' THEN 3000
    WHEN 'Sun stone' THEN 3000
    WHEN 'Float stone' THEN 3000
    WHEN 'Dream ball' THEN 3000
    WHEN 'Water stone' THEN 2000
    WHEN 'Dark stone' THEN 2000
    WHEN 'Dusk stone' THEN 2000
    WHEN 'Smoke ball' THEN 2000
    WHEN 'Leaf stone' THEN 1000
    WHEN 'Dragon scale' THEN 1000
    WHEN 'Everstone' THEN 1000
    WHEN 'Heat rock' THEN 1000
    ELSE 0
END;