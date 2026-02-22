-- Set room types manually (STANDARD | COMPUTER | AMPHI | OTHER)
-- Run inside the running postgres container:
-- docker exec -i edt-db psql -U admin -d edt < backend/scripts/set_room_types.sql

BEGIN;

UPDATE edt_rooms
SET type = CASE name
    WHEN '026-Langues' THEN 'STANDARD'
    WHEN '028' THEN 'STANDARD'
    WHEN '037-Conseil' THEN 'OTHER'
    WHEN '040' THEN 'STANDARD'
    WHEN 'Amphi1' THEN 'AMPHI'
    WHEN 'Amphi2' THEN 'AMPHI'
    WHEN 'Bibliothèque' THEN 'OTHER'
    WHEN 'H20' THEN 'OTHER'
    WHEN 'H21' THEN 'OTHER'
    WHEN 'S01' THEN 'COMPUTER'
    WHEN 'S03' THEN 'COMPUTER'
    WHEN 'S04 - Petite salle de réunion' THEN 'OTHER'
    WHEN 'S04-Salle DS' THEN 'OTHER'
    WHEN 'S10' THEN 'STANDARD'
    WHEN 'S11' THEN 'STANDARD'
    WHEN 'S12' THEN 'STANDARD'
    WHEN 'S13' THEN 'COMPUTER'
    WHEN 'S14' THEN 'COMPUTER'
    WHEN 'S15' THEN 'STANDARD'
    WHEN 'S16' THEN 'COMPUTER'
    WHEN 'S17' THEN 'COMPUTER'
    WHEN 'S18 - TP Réseau' THEN 'COMPUTER'
    WHEN 'S21' THEN 'STANDARD'
    WHEN 'S22' THEN 'COMPUTER'
    WHEN 'S23 - TP réseau' THEN 'COMPUTER'
    WHEN 'S24' THEN 'STANDARD'
    WHEN 'S25' THEN 'STANDARD'
    WHEN 'S26' THEN 'COMPUTER'
    WHEN 'S27' THEN 'COMPUTER'
    ELSE type
END;

COMMIT;

-- Verify result:
-- SELECT type, COUNT(*) FROM edt_rooms GROUP BY type ORDER BY type;
