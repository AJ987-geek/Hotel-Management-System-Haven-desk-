-- Demo data only. Run after add_staff_details.sql, against the hotel database.
-- Existing non-empty values are preserved. Replace examples with real details later.
UPDATE staff_members
SET phone = CASE WHEN phone IS NULL OR TRIM(phone) = ''
                 THEN CONCAT('DEMO-', staff_id) ELSE phone END,
    salary = COALESCE(salary, 15000.00 + MOD(staff_id, 10) * 1000.00),
    address = CASE WHEN address IS NULL OR TRIM(address) = ''
                   THEN CONCAT('Example address ', staff_id, ', Sample City') ELSE address END
WHERE phone IS NULL OR TRIM(phone) = '' OR salary IS NULL
   OR address IS NULL OR TRIM(address) = '';
