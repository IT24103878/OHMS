-- ================================================================
--  HOSPITAL MANAGEMENT SYSTEM
--  FILE 03 — Views
--  Run this THIRD in the Supabase SQL Editor
--  (after 02_tables.sql)
-- ================================================================


-- ----------------------------------------------------------------
-- VIEW: vw_live_queue
--  Used by the WebSocket live queue feature.
--  Shows the current queue state for every active session,
--  joined with doctor and room details.
-- ----------------------------------------------------------------
CREATE OR REPLACE VIEW vw_live_queue AS
SELECT
    q.queue_id,
    q.session_id,
    q.current_number,
    q.last_called_at,
    q.last_updated,
    s.date                  AS session_date,
    s.start_time,
    s.end_time,
    s.status                AS session_status,
    s.max_patients,
    d.doctor_id,
    d.full_name             AS doctor_name,
    d.specialization,
    d.profile_image_url,
    r.room_id,
    r.room_number,
    r.type                  AS room_type,
    r.floor
FROM       queue      q
JOIN       sessions   s  ON s.session_id = q.session_id
JOIN       doctors    d  ON d.doctor_id  = s.doctor_id
JOIN       rooms      r  ON r.room_id    = s.room_id;


-- ----------------------------------------------------------------
-- VIEW: vw_patient_appointments
--  Full appointment details used by the patient dashboard,
--  the chatbot, and the receptionist screens.
--  Includes doctor, session, room and payment in one query.
-- ----------------------------------------------------------------
CREATE OR REPLACE VIEW vw_patient_appointments AS
SELECT
    a.appointment_id,
    a.queue_number,
    a.status                AS appointment_status,
    a.booked_via,
    a.notes                 AS appointment_notes,
    a.created_at            AS booked_at,
    a.updated_at,

    -- patient
    p.patient_id,
    p.full_name             AS patient_name,
    p.email                 AS patient_email,
    p.contact_number        AS patient_contact,
    p.date_of_birth,
    p.gender,
    p.blood_group,

    -- doctor
    d.doctor_id,
    d.full_name             AS doctor_name,
    d.specialization,
    d.contact_number        AS doctor_contact,
    d.profile_image_url,

    -- session
    s.session_id,
    s.date                  AS session_date,
    s.start_time,
    s.end_time,
    s.status                AS session_status,
    s.max_patients,

    -- room
    r.room_id,
    r.room_number,
    r.type                  AS room_type,
    r.floor,

    -- payment
    py.payment_id,
    py.amount,
    py.status               AS payment_status,
    py.payment_method,
    py.transaction_ref,
    py.paid_at

FROM       appointments   a
JOIN       patients       p   ON p.patient_id       = a.patient_id
JOIN       sessions       s   ON s.session_id       = a.session_id
JOIN       doctors        d   ON d.doctor_id        = s.doctor_id
JOIN       rooms          r   ON r.room_id          = s.room_id
LEFT JOIN  payments       py  ON py.appointment_id  = a.appointment_id;


-- ----------------------------------------------------------------
-- VIEW: vw_doctor_sessions
--  Used by the doctor dashboard and the admin panel.
--  Shows every session with aggregated appointment counts
--  so the UI doesn't need separate COUNT queries.
-- ----------------------------------------------------------------
CREATE OR REPLACE VIEW vw_doctor_sessions AS
SELECT
    s.session_id,
    s.date,
    s.start_time,
    s.end_time,
    s.status                AS session_status,
    s.max_patients,
    s.created_at,

    -- doctor
    d.doctor_id,
    d.full_name             AS doctor_name,
    d.specialization,
    d.profile_image_url,
    d.status                AS doctor_status,

    -- room
    r.room_id,
    r.room_number,
    r.type                  AS room_type,
    r.floor,

    -- appointment counts
    COUNT(a.appointment_id)                                                         AS total_booked,
    COUNT(a.appointment_id) FILTER (WHERE a.status = 'CONFIRMED')                  AS total_confirmed,
    COUNT(a.appointment_id) FILTER (WHERE a.status = 'COMPLETED')                  AS total_completed,
    COUNT(a.appointment_id) FILTER (WHERE a.status = 'CANCELLED')                  AS total_cancelled,
    COUNT(a.appointment_id) FILTER (WHERE a.status = 'NO_SHOW')                    AS total_no_show,
    (s.max_patients - COUNT(a.appointment_id)
        FILTER (WHERE a.status NOT IN ('CANCELLED', 'NO_SHOW')))                    AS slots_remaining

FROM       sessions      s
JOIN       doctors       d   ON d.doctor_id = s.doctor_id
JOIN       rooms         r   ON r.room_id   = s.room_id
LEFT JOIN  appointments  a   ON a.session_id = s.session_id
GROUP BY
    s.session_id,
    d.doctor_id,
    d.full_name,
    d.specialization,
    d.profile_image_url,
    d.status,
    r.room_id,
    r.room_number,
    r.type,
    r.floor;


-- ----------------------------------------------------------------
-- VIEW: vw_prescription_detail
--  Full prescription with all medicine line items.
--  Used by the doctor, pharmacy, and patient screens.
-- ----------------------------------------------------------------
CREATE OR REPLACE VIEW vw_prescription_detail AS
SELECT
    pr.prescription_id,
    pr.diagnosis,
    pr.notes                AS prescription_notes,
    pr.is_dispensed,
    pr.created_at           AS prescribed_at,

    -- doctor
    d.doctor_id,
    d.full_name             AS doctor_name,
    d.specialization,

    -- patient
    p.patient_id,
    p.full_name             AS patient_name,
    p.email                 AS patient_email,
    p.contact_number        AS patient_contact,
    p.date_of_birth,
    p.gender,
    p.blood_group,

    -- session
    s.session_id,
    s.date                  AS session_date,

    -- appointment
    pr.appointment_id,

    -- staff who issued it
    st.staff_id,
    st.name                 AS issued_by,

    -- medicine line items as a JSON array
    COALESCE(
        JSON_AGG(
            JSON_BUILD_OBJECT(
                'item_id',          pi.item_id,
                'medicine_name',    pi.medicine_name,
                'dosage',           pi.dosage,
                'frequency',        pi.frequency,
                'duration',         pi.duration,
                'quantity',         pi.quantity,
                'instructions',     pi.instructions
            )
        ) FILTER (WHERE pi.item_id IS NOT NULL),
        '[]'
    )                       AS medicines

FROM        prescriptions       pr
JOIN        doctors             d   ON d.doctor_id         = pr.doctor_id
JOIN        patients            p   ON p.patient_id        = pr.patient_id
JOIN        sessions            s   ON s.session_id        = pr.session_id
LEFT JOIN   staff               st  ON st.staff_id         = pr.staff_id
LEFT JOIN   prescription_items  pi  ON pi.prescription_id  = pr.prescription_id
GROUP BY
    pr.prescription_id,
    d.doctor_id,
    d.full_name,
    d.specialization,
    p.patient_id,
    p.full_name,
    p.email,
    p.contact_number,
    p.date_of_birth,
    p.gender,
    p.blood_group,
    s.session_id,
    s.date,
    st.staff_id,
    st.name;


-- ----------------------------------------------------------------
-- VIEW: vw_pharmacy_stock_alerts
--  Shows medicines that are low in stock (below reorder_level)
--  or have expired / expiring within the next 30 days.
-- ----------------------------------------------------------------
CREATE OR REPLACE VIEW vw_pharmacy_stock_alerts AS
SELECT
    i.inventory_id,
    ph.pharmacy_id,
    ph.name                 AS pharmacy_name,
    ph.location,
    i.medicine_name,
    i.generic_name,
    i.category,
    i.quantity,
    i.reorder_level,
    i.unit_price,
    i.expiry_date,
    i.updated_at,
    CASE
        WHEN i.quantity <= 0                        THEN 'OUT_OF_STOCK'
        WHEN i.quantity <= i.reorder_level          THEN 'LOW_STOCK'
        ELSE                                             'SUFFICIENT'
    END                     AS stock_status,
    CASE
        WHEN i.expiry_date IS NULL                  THEN 'UNKNOWN'
        WHEN i.expiry_date < CURRENT_DATE           THEN 'EXPIRED'
        WHEN i.expiry_date <= CURRENT_DATE + 30     THEN 'EXPIRING_SOON'
        ELSE                                             'OK'
    END                     AS expiry_status
FROM       pharmacy_inventory  i
JOIN       pharmacies          ph  ON ph.pharmacy_id = i.pharmacy_id
WHERE
    i.quantity <= i.reorder_level
    OR (i.expiry_date IS NOT NULL AND i.expiry_date <= CURRENT_DATE + 30)
ORDER BY
    expiry_status,
    stock_status,
    i.medicine_name;
