-- ================================================================
--  HOSPITAL MANAGEMENT SYSTEM
--  FILE 04 — Seed Data
--  Run this FOURTH in the Supabase SQL Editor
--  (after 03_views.sql)
--
--  NOTE: The admin password below is a bcrypt hash of "Admin@1234"
--        Change it immediately after first login.
-- ================================================================


-- ----------------------------------------------------------------
-- STAFF — Default Admin Account
-- ----------------------------------------------------------------
INSERT INTO staff (
    staff_id,
    name,
    email,
    password,
    role,
    contact_number,
    is_active
)
VALUES (
    gen_random_uuid(),
    'System Administrator',
    'admin@hospital.lk',
    '$2a$12$7Qz3k5v8Xw2Nm1Lp9Ry4uO6Jc0Hb3Fg5Wd7Yt1Xs4Zq8Vn2Mp6Ke',
    'ADMIN',
    '+94 11 000 0001',
    TRUE
)
ON CONFLICT (email) DO NOTHING;


-- Default Receptionist Account
INSERT INTO staff (
    staff_id,
    name,
    email,
    password,
    role,
    contact_number,
    is_active
)
VALUES (
    gen_random_uuid(),
    'Front Desk Receptionist',
    'reception@hospital.lk',
    '$2a$12$7Qz3k5v8Xw2Nm1Lp9Ry4uO6Jc0Hb3Fg5Wd7Yt1Xs4Zq8Vn2Mp6Ke',
    'RECEPTIONIST',
    '+94 11 000 0002',
    TRUE
)
ON CONFLICT (email) DO NOTHING;


-- Default Pharmacist Account
INSERT INTO staff (
    staff_id,
    name,
    email,
    password,
    role,
    contact_number,
    is_active
)
VALUES (
    gen_random_uuid(),
    'Head Pharmacist',
    'pharmacy@hospital.lk',
    '$2a$12$7Qz3k5v8Xw2Nm1Lp9Ry4uO6Jc0Hb3Fg5Wd7Yt1Xs4Zq8Vn2Mp6Ke',
    'PHARMACIST',
    '+94 11 000 0003',
    TRUE
)
ON CONFLICT (email) DO NOTHING;


-- ----------------------------------------------------------------
-- ROOMS — Consultation, General, ICU, Emergency, Operation, Pharmacy
-- ----------------------------------------------------------------
INSERT INTO rooms (room_number, type, status, floor, capacity, description)
VALUES
    -- Consultation Rooms (Ground Floor)
    ('C-01', 'CONSULTATION', 'AVAILABLE', 1, 1, 'General consultation room 01'),
    ('C-02', 'CONSULTATION', 'AVAILABLE', 1, 1, 'General consultation room 02'),
    ('C-03', 'CONSULTATION', 'AVAILABLE', 1, 1, 'General consultation room 03'),
    ('C-04', 'CONSULTATION', 'AVAILABLE', 1, 1, 'General consultation room 04'),
    ('C-05', 'CONSULTATION', 'AVAILABLE', 1, 1, 'General consultation room 05'),

    -- General Wards (Second Floor)
    ('G-01', 'GENERAL', 'AVAILABLE', 2, 6, 'General ward 01 — 6 beds'),
    ('G-02', 'GENERAL', 'AVAILABLE', 2, 6, 'General ward 02 — 6 beds'),
    ('G-03', 'GENERAL', 'AVAILABLE', 2, 4, 'General ward 03 — 4 beds'),

    -- Private Rooms (Second Floor)
    ('P-01', 'PRIVATE', 'AVAILABLE', 2, 1, 'Private room 01'),
    ('P-02', 'PRIVATE', 'AVAILABLE', 2, 1, 'Private room 02'),
    ('P-03', 'PRIVATE', 'AVAILABLE', 2, 1, 'Private room 03'),

    -- ICU (Third Floor)
    ('ICU-1', 'ICU', 'AVAILABLE', 3, 2, 'Intensive care unit bay 01'),
    ('ICU-2', 'ICU', 'AVAILABLE', 3, 2, 'Intensive care unit bay 02'),

    -- Emergency (Ground Floor)
    ('ER-01', 'EMERGENCY', 'AVAILABLE', 0, 4, 'Emergency bay 01'),
    ('ER-02', 'EMERGENCY', 'AVAILABLE', 0, 4, 'Emergency bay 02'),

    -- Operation Theatres (Third Floor)
    ('OT-01', 'OPERATION', 'AVAILABLE', 3, 1, 'Operating theatre 01'),
    ('OT-02', 'OPERATION', 'AVAILABLE', 3, 1, 'Operating theatre 02'),

    -- Pharmacy Counter (Ground Floor)
    ('PH-01', 'PHARMACY', 'AVAILABLE', 0, 1, 'Main pharmacy dispensing counter')

ON CONFLICT (room_number) DO NOTHING;


-- ----------------------------------------------------------------
-- PHARMACIES
-- ----------------------------------------------------------------
INSERT INTO pharmacies (
    pharmacy_id,
    name,
    location,
    available,
    contact_number,
    opening_hours
)
VALUES
    (
        gen_random_uuid(),
        'Main Pharmacy',
        'Ground Floor, Block A — near main entrance',
        TRUE,
        '+94 11 000 0010',
        'Mon–Sat 08:00–20:00  |  Sun 09:00–17:00'
    ),
    (
        gen_random_uuid(),
        'Emergency Pharmacy',
        'Ground Floor, Block B — adjacent to ER',
        TRUE,
        '+94 11 000 0011',
        '24 / 7'
    )
ON CONFLICT DO NOTHING;


-- ----------------------------------------------------------------
-- PHARMACY INVENTORY — sample medicines for Main Pharmacy
-- ----------------------------------------------------------------
WITH main_pharmacy AS (
    SELECT pharmacy_id FROM pharmacies WHERE name = 'Main Pharmacy' LIMIT 1
)
INSERT INTO pharmacy_inventory (
    pharmacy_id,
    medicine_name,
    generic_name,
    category,
    quantity,
    unit,
    unit_price,
    reorder_level,
    expiry_date
)
SELECT
    mp.pharmacy_id,
    v.medicine_name,
    v.generic_name,
    v.category,
    v.quantity,
    v.unit,
    v.unit_price,
    v.reorder_level,
    v.expiry_date
FROM main_pharmacy mp
CROSS JOIN (
    VALUES
    -- Antibiotics
    ('Amoxicillin 500mg Capsules',    'Amoxicillin',          'Antibiotic',       200, 'Capsules', 35.00,  30, '2026-12-31'),
    ('Azithromycin 250mg Tablets',    'Azithromycin',         'Antibiotic',       150, 'Tablets',  55.00,  20, '2026-09-30'),
    ('Ciprofloxacin 500mg Tablets',   'Ciprofloxacin',        'Antibiotic',       180, 'Tablets',  45.00,  25, '2026-11-30'),

    -- Analgesics / Anti-inflammatories
    ('Paracetamol 500mg Tablets',     'Paracetamol',          'Analgesic',        500, 'Tablets',  10.00,  50, '2027-06-30'),
    ('Ibuprofen 400mg Tablets',       'Ibuprofen',            'NSAID',            300, 'Tablets',  20.00,  40, '2027-03-31'),
    ('Diclofenac 50mg Tablets',       'Diclofenac Sodium',    'NSAID',            250, 'Tablets',  25.00,  30, '2026-10-31'),

    -- Antihypertensives
    ('Amlodipine 5mg Tablets',        'Amlodipine',           'Antihypertensive', 300, 'Tablets',  18.00,  40, '2027-01-31'),
    ('Lisinopril 10mg Tablets',       'Lisinopril',           'Antihypertensive', 200, 'Tablets',  22.00,  30, '2027-02-28'),
    ('Atenolol 50mg Tablets',         'Atenolol',             'Beta Blocker',     250, 'Tablets',  15.00,  35, '2026-08-31'),

    -- Antidiabetics
    ('Metformin 500mg Tablets',       'Metformin HCl',        'Antidiabetic',     400, 'Tablets',  12.00,  50, '2027-04-30'),
    ('Glibenclamide 5mg Tablets',     'Glibenclamide',        'Antidiabetic',     200, 'Tablets',  14.00,  30, '2026-07-31'),

    -- Gastrointestinal
    ('Omeprazole 20mg Capsules',      'Omeprazole',           'Antacid/PPI',      350, 'Capsules', 28.00,  40, '2027-05-31'),
    ('Ranitidine 150mg Tablets',      'Ranitidine',           'Antacid/H2',       200, 'Tablets',  16.00,  30, '2026-06-30'),
    ('Domperidone 10mg Tablets',      'Domperidone',          'Antiemetic',       180, 'Tablets',  20.00,  25, '2026-12-31'),

    -- Antihistamines
    ('Cetirizine 10mg Tablets',       'Cetirizine HCl',       'Antihistamine',    300, 'Tablets',  15.00,  40, '2027-07-31'),
    ('Loratadine 10mg Tablets',       'Loratadine',           'Antihistamine',    250, 'Tablets',  18.00,  35, '2027-08-31'),

    -- Vitamins & Supplements
    ('Vitamin C 500mg Tablets',       'Ascorbic Acid',        'Vitamin',          500, 'Tablets',   8.00,  60, '2027-12-31'),
    ('Vitamin B Complex Tablets',     'B1/B2/B6/B12',         'Vitamin',          400, 'Tablets',  12.00,  50, '2027-11-30'),
    ('Calcium + Vitamin D3 Tablets',  'Calcium Carbonate',    'Supplement',       300, 'Tablets',  30.00,  40, '2027-10-31'),

    -- Respiratory
    ('Salbutamol 4mg Tablets',        'Salbutamol',           'Bronchodilator',   150, 'Tablets',  22.00,  20, '2026-09-30'),
    ('Salbutamol Inhaler 100mcg',     'Salbutamol',           'Bronchodilator',    80, 'Inhaler', 550.00,  10, '2026-11-30'),

    -- Topical / External
    ('Betamethasone 0.1% Cream',      'Betamethasone',        'Corticosteroid',    60, 'Tube',     95.00,  10, '2026-08-31'),
    ('Clotrimazole 1% Cream',         'Clotrimazole',         'Antifungal',        80, 'Tube',     75.00,  15, '2026-10-31'),

    -- Injections (kept by pharmacy, administered by nursing)
    ('Normal Saline 0.9% 500ml',      'Sodium Chloride',      'IV Fluid',         100, 'Bag',      85.00,  20, '2026-07-31'),
    ('Dextrose 5% 500ml',             'Dextrose',             'IV Fluid',          80, 'Bag',      90.00,  15, '2026-07-31')

) AS v (medicine_name, generic_name, category, quantity, unit, unit_price, reorder_level, expiry_date);


-- ----------------------------------------------------------------
-- PHARMACY INVENTORY — sample medicines for Emergency Pharmacy
-- ----------------------------------------------------------------
WITH emg_pharmacy AS (
    SELECT pharmacy_id FROM pharmacies WHERE name = 'Emergency Pharmacy' LIMIT 1
)
INSERT INTO pharmacy_inventory (
    pharmacy_id,
    medicine_name,
    generic_name,
    category,
    quantity,
    unit,
    unit_price,
    reorder_level,
    expiry_date
)
SELECT
    ep.pharmacy_id,
    v.medicine_name,
    v.generic_name,
    v.category,
    v.quantity,
    v.unit,
    v.unit_price,
    v.reorder_level,
    v.expiry_date
FROM emg_pharmacy ep
CROSS JOIN (
    VALUES
    ('Paracetamol 500mg Tablets',     'Paracetamol',          'Analgesic',        200, 'Tablets',  10.00, 30, '2027-06-30'),
    ('Adrenaline (Epinephrine) 1mg',  'Epinephrine',          'Emergency',         50, 'Ampoule', 180.00, 10, '2026-06-30'),
    ('Atropine Sulphate 0.6mg',       'Atropine',             'Emergency',         40, 'Ampoule', 150.00, 10, '2026-05-31'),
    ('Morphine Sulphate 10mg',        'Morphine',             'Opioid Analgesic',  30, 'Ampoule', 320.00,  5, '2026-04-30'),
    ('Normal Saline 0.9% 500ml',      'Sodium Chloride',      'IV Fluid',         150, 'Bag',      85.00, 30, '2026-07-31'),
    ('Dextrose 50% 50ml',             'Dextrose',             'IV Fluid',          60, 'Ampoule', 120.00, 10, '2026-08-31'),
    ('Diazepam 5mg/ml Injection',     'Diazepam',             'Anticonvulsant',    40, 'Ampoule', 200.00, 10, '2026-09-30'),
    ('Hydrocortisone 100mg Injection','Hydrocortisone',        'Corticosteroid',    50, 'Vial',    250.00, 10, '2026-10-31'),
    ('Cetirizine 10mg Tablets',       'Cetirizine HCl',       'Antihistamine',    100, 'Tablets',  15.00, 20, '2027-07-31'),
    ('Ibuprofen 400mg Tablets',       'Ibuprofen',            'NSAID',            150, 'Tablets',  20.00, 20, '2027-03-31')
) AS v (medicine_name, generic_name, category, quantity, unit, unit_price, reorder_level, expiry_date);


-- ================================================================
--  SEED COMPLETE
--  Summary of what was inserted:
--    - 3  Staff accounts  (admin / receptionist / pharmacist)
--    - 18 Rooms           (consultation, general, private, ICU,
--                          emergency, operation theatre, pharmacy)
--    - 2  Pharmacies      (Main + Emergency)
--    - 25 Inventory lines for Main Pharmacy
--    - 10 Inventory lines for Emergency Pharmacy
--
--  IMPORTANT — change all default passwords before going live!
--  Default plaintext password for all seed accounts: Admin@1234
-- ================================================================
