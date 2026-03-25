-- ================================================================
--  HOSPITAL MANAGEMENT SYSTEM
--  FILE 05 — Schema Alterations (Migration)
--  Run this in the Supabase SQL Editor
--  (after 04_seed_data.sql)
--
--  Adds:
--    1. eid column to staff
--    2. Dual-queue columns to queue
--    3. confirmed_at column to appointments
--    4. Indexes for new columns
-- ================================================================


-- ----------------------------------------------------------------
-- 1. STAFF — Add Employee ID (EID)
--    Used for staff login: staff enter EID + password.
--    EID format is managed by the application (e.g. EMP-001).
-- ----------------------------------------------------------------
ALTER TABLE staff
    ADD COLUMN IF NOT EXISTS eid VARCHAR(20) UNIQUE;

-- Back-fill EIDs for existing seed staff so the table is consistent
UPDATE staff SET eid = 'EMP-001' WHERE email = 'admin@hospital.lk'       AND eid IS NULL;
UPDATE staff SET eid = 'EMP-002' WHERE email = 'reception@hospital.lk'   AND eid IS NULL;
UPDATE staff SET eid = 'EMP-003' WHERE email = 'pharmacy@hospital.lk'    AND eid IS NULL;

CREATE INDEX IF NOT EXISTS idx_staff_eid ON staff (eid);


-- ----------------------------------------------------------------
-- 2. QUEUE — Dual-Queue Support
--
--    The queue now has TWO tracks:
--      • Main queue   → patients who CONFIRMED their appointment
--      • Waiting queue → patients who booked but did NOT confirm
--                        (or late-comers)
--
--    Flow:
--      a) All patients receive a queue_number when they book.
--      b) CONFIRMED patients form the main queue (served first).
--      c) After the main queue is exhausted, the waiting queue
--         begins from ascending queue_number order.
--      d) Both queues follow FIFO logic.
-- ----------------------------------------------------------------
ALTER TABLE queue
    ADD COLUMN IF NOT EXISTS waiting_current_number SMALLINT NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS is_in_waiting_queue    BOOLEAN  NOT NULL DEFAULT FALSE;

COMMENT ON COLUMN queue.waiting_current_number IS
    'Tracks the current position within the waiting (unconfirmed) queue.';
COMMENT ON COLUMN queue.is_in_waiting_queue IS
    'TRUE once the main (confirmed) queue is exhausted and the waiting queue has started.';


-- ----------------------------------------------------------------
-- 3. APPOINTMENTS — Confirmation Tracking
--
--    Patients confirm their appointment via a link in the
--    day-before reminder email.  The timestamp is stored here.
--    NULL  = not yet confirmed (goes to waiting queue).
--    NOT NULL = confirmed (goes to main queue).
-- ----------------------------------------------------------------
ALTER TABLE appointments
    ADD COLUMN IF NOT EXISTS confirmed_at TIMESTAMPTZ;

COMMENT ON COLUMN appointments.confirmed_at IS
    'Timestamp when the patient confirmed the appointment via the reminder email link.
     NULL means unconfirmed — patient will be placed in the waiting queue.';

CREATE INDEX IF NOT EXISTS idx_appointments_confirmed_at ON appointments (confirmed_at);


-- ----------------------------------------------------------------
-- 4. SESSIONS — Extension Support
--
--    Stores how many times (and by how much) a session was
--    extended, for audit purposes.
-- ----------------------------------------------------------------
ALTER TABLE sessions
    ADD COLUMN IF NOT EXISTS extended_count  SMALLINT  NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS original_end_time TIME;

-- Back-fill original_end_time with current end_time for existing sessions
UPDATE sessions
SET original_end_time = end_time
WHERE original_end_time IS NULL;

COMMENT ON COLUMN sessions.extended_count IS
    'Number of times the session end-time has been extended.';
COMMENT ON COLUMN sessions.original_end_time IS
    'The originally scheduled end time, preserved when the session is extended.';


-- ----------------------------------------------------------------
-- 5. STAFF — Ensure is_active default is correct
-- ----------------------------------------------------------------
ALTER TABLE staff
    ALTER COLUMN is_active SET DEFAULT TRUE;


-- ================================================================
--  VERIFICATION — run these to confirm the migration succeeded
-- ================================================================

-- SELECT column_name, data_type, is_nullable, column_default
-- FROM information_schema.columns
-- WHERE table_schema = 'public'
--   AND table_name IN ('staff', 'queue', 'appointments', 'sessions')
--   AND column_name IN (
--       'eid',
--       'waiting_current_number', 'is_in_waiting_queue',
--       'confirmed_at',
--       'extended_count', 'original_end_time'
--   )
-- ORDER BY table_name, column_name;
