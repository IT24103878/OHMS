-- ============================================================
--   HOSPITAL MANAGEMENT SYSTEM — PostgreSQL Schema
--   Database : Neon PostgreSQL
--   Author   : ITP-IT-35
--   Created  : 2025
-- ============================================================

-- ============================================================
-- EXTENSIONS
-- ============================================================

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";


-- ============================================================
-- ENUM TYPES
-- ============================================================

DO $$ BEGIN
    CREATE TYPE doctor_status      AS ENUM ('PENDING', 'APPROVED', 'REJECTED');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

DO $$ BEGIN
    CREATE TYPE room_type          AS ENUM ('GENERAL', 'PRIVATE', 'ICU', 'EMERGENCY', 'CONSULTATION', 'OPERATION', 'PHARMACY');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

DO $$ BEGIN
    CREATE TYPE room_status        AS ENUM ('AVAILABLE', 'OCCUPIED', 'MAINTENANCE');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

DO $$ BEGIN
    CREATE TYPE session_status     AS ENUM ('UPCOMING', 'ACTIVE', 'COMPLETED', 'CANCELLED');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

DO $$ BEGIN
    CREATE TYPE appointment_status AS ENUM ('BOOKED', 'CONFIRMED', 'COMPLETED', 'CANCELLED', 'NO_SHOW');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

DO $$ BEGIN
    CREATE TYPE payment_status     AS ENUM ('PENDING', 'PAID', 'CASH');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

DO $$ BEGIN
    CREATE TYPE payment_method_type AS ENUM ('CASH', 'CARD', 'ONLINE_TRANSFER', 'INSURANCE');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

DO $$ BEGIN
    CREATE TYPE staff_role         AS ENUM ('ADMIN', 'RECEPTIONIST', 'PHARMACIST', 'NURSE', 'STAFF');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

DO $$ BEGIN
    CREATE TYPE gender_type        AS ENUM ('MALE', 'FEMALE', 'OTHER');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

DO $$ BEGIN
    CREATE TYPE blood_group_type   AS ENUM ('A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-');
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

DO $$ BEGIN
    CREATE TYPE chatbot_intent     AS ENUM (
        'BOOK_APPOINTMENT', 'VIEW_APPOINTMENT', 'CANCEL_APPOINTMENT',
        'VIEW_QUEUE', 'FIND_DOCTOR', 'GENERAL_INQUIRY', 'UNKNOWN'
    );
EXCEPTION WHEN duplicate_object THEN NULL; END $$;


-- ============================================================
-- SHARED updated_at TRIGGER FUNCTION
-- ============================================================

CREATE OR REPLACE FUNCTION fn_set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;


-- ============================================================
-- TABLE: staff
--   Admins, receptionists, pharmacists, nurses, etc.
-- ============================================================

CREATE TABLE IF NOT EXISTS staff (
    staff_id        UUID            PRIMARY KEY DEFAULT uuid_generate_v4(),
    name            VARCHAR(100)    NOT NULL,
    email           VARCHAR(150)    NOT NULL,
    password        VARCHAR(255)    NOT NULL,
    role            staff_role      NOT NULL DEFAULT 'STAFF',
    contact_number  VARCHAR(20),
    supabase_uid    UUID            UNIQUE,                 -- Supabase Auth UID link
    is_active       BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_staff_email         UNIQUE (email)
);

CREATE TRIGGER trg_staff_updated_at
    BEFORE UPDATE ON staff
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

-- Indexes
CREATE INDEX IF NOT EXISTS idx_staff_email    ON staff (email);
CREATE INDEX IF NOT EXISTS idx_staff_role     ON staff (role);
CREATE INDEX IF NOT EXISTS idx_staff_supabase ON staff (supabase_uid);


-- ============================================================
-- TABLE: doctors
-- ============================================================

CREATE TABLE IF NOT EXISTS doctors (
    doctor_id           UUID            PRIMARY KEY DEFAULT uuid_generate_v4(),
    full_name           VARCHAR(100)    NOT NULL,
    email               VARCHAR(150)    NOT NULL,
    password            VARCHAR(255)    NOT NULL,
    nic                 VARCHAR(20)     NOT NULL,
    specialization      VARCHAR(100)    NOT NULL,
    contact_number      VARCHAR(20)     NOT NULL,
    years_of_experience INT             NOT NULL DEFAULT 0 CHECK (years_of_experience >= 0),
    license_number      VARCHAR(50)     NOT NULL,
    profile_image_url   TEXT,
    supabase_uid        UUID            UNIQUE,             -- Supabase Auth UID link
    status              doctor_status   NOT NULL DEFAULT 'PENDING',
    is_active           BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMPTZ     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMPTZ     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_doctor_email          UNIQUE (email),
    CONSTRAINT uq_doctor_nic            UNIQUE (nic),
    CONSTRAINT uq_doctor_license        UNIQUE (license_number)
);

CREATE TRIGGER trg_doctors_updated_at
    BEFORE UPDATE ON doctors
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

-- Indexes
CREATE INDEX IF NOT EXISTS idx_doctors_email          ON doctors (email);
CREATE INDEX IF NOT EXISTS idx_doctors_status         ON doctors (status);
CREATE INDEX IF NOT EXISTS idx_doctors_specialization ON doctors (specialization);
CREATE INDEX IF NOT EXISTS idx_doctors_supabase       ON doctors (supabase_uid);


-- ============================================================
-- TABLE: patients
-- ============================================================

CREATE TABLE IF NOT EXISTS patients (
    patient_id      UUID            PRIMARY KEY DEFAULT uuid_generate_v4(),
    full_name       VARCHAR(100)    NOT NULL,
    email           VARCHAR(150)    NOT NULL,
    password        VARCHAR(255)    NOT NULL,
    contact_number  VARCHAR(20),
    date_of_birth   DATE,
    gender          gender_type,
    address         TEXT,
    blood_group     blood_group_type,
    supabase_uid    UUID            UNIQUE,                 -- Supabase Auth UID link
    is_active       BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_patient_email UNIQUE (email)
);

CREATE TRIGGER trg_patients_updated_at
    BEFORE UPDATE ON patients
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

-- Indexes
CREATE INDEX IF NOT EXISTS idx_patients_email    ON patients (email);
CREATE INDEX IF NOT EXISTS idx_patients_supabase ON patients (supabase_uid);


-- ============================================================
-- TABLE: rooms
-- ============================================================

CREATE TABLE IF NOT EXISTS rooms (
    room_id         UUID            PRIMARY KEY DEFAULT uuid_generate_v4(),
    room_number     VARCHAR(20)     NOT NULL,
    type            room_type       NOT NULL DEFAULT 'CONSULTATION',
    status          room_status     NOT NULL DEFAULT 'AVAILABLE',
    floor           SMALLINT,
    capacity        SMALLINT        NOT NULL DEFAULT 1 CHECK (capacity > 0),
    description     TEXT,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_room_number UNIQUE (room_number)
);

CREATE TRIGGER trg_rooms_updated_at
    BEFORE UPDATE ON rooms
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

-- Indexes
CREATE INDEX IF NOT EXISTS idx_rooms_status ON rooms (status);
CREATE INDEX IF NOT EXISTS idx_rooms_type   ON rooms (type);


-- ============================================================
-- TABLE: sessions
--   A doctor-room time block during which patients are seen.
-- ============================================================

CREATE TABLE IF NOT EXISTS sessions (
    session_id      UUID            PRIMARY KEY DEFAULT uuid_generate_v4(),
    doctor_id       UUID            NOT NULL,
    room_id         UUID            NOT NULL,
    date            DATE            NOT NULL,
    start_time      TIME            NOT NULL,
    end_time        TIME            NOT NULL,
    status          session_status  NOT NULL DEFAULT 'UPCOMING',
    max_patients    SMALLINT        NOT NULL DEFAULT 20 CHECK (max_patients > 0),
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_session_doctor    FOREIGN KEY (doctor_id) REFERENCES doctors (doctor_id) ON DELETE RESTRICT,
    CONSTRAINT fk_session_room      FOREIGN KEY (room_id)   REFERENCES rooms   (room_id)   ON DELETE RESTRICT,
    CONSTRAINT chk_session_time     CHECK (end_time > start_time)
);

CREATE TRIGGER trg_sessions_updated_at
    BEFORE UPDATE ON sessions
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

-- Indexes
CREATE INDEX IF NOT EXISTS idx_sessions_doctor_id ON sessions (doctor_id);
CREATE INDEX IF NOT EXISTS idx_sessions_room_id   ON sessions (room_id);
CREATE INDEX IF NOT EXISTS idx_sessions_date      ON sessions (date);
CREATE INDEX IF NOT EXISTS idx_sessions_status    ON sessions (status);


-- ============================================================
-- TABLE: appointments
-- ============================================================

CREATE TABLE IF NOT EXISTS appointments (
    appointment_id  UUID                PRIMARY KEY DEFAULT uuid_generate_v4(),
    patient_id      UUID                NOT NULL,
    session_id      UUID                NOT NULL,
    queue_number    SMALLINT            NOT NULL CHECK (queue_number > 0),
    status          appointment_status  NOT NULL DEFAULT 'BOOKED',
    booked_via      VARCHAR(20)         NOT NULL DEFAULT 'MANUAL'
                                        CHECK (booked_via IN ('MANUAL', 'CHATBOT', 'SELF_SERVICE')),
    notes           TEXT,
    created_at      TIMESTAMPTZ         NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMPTZ         NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_appointment_patient   FOREIGN KEY (patient_id)  REFERENCES patients  (patient_id)  ON DELETE RESTRICT,
    CONSTRAINT fk_appointment_session   FOREIGN KEY (session_id)  REFERENCES sessions  (session_id)  ON DELETE RESTRICT,
    -- Each queue slot within a session is unique
    CONSTRAINT uq_session_queue_number  UNIQUE (session_id, queue_number),
    -- A patient cannot book the same session twice
    CONSTRAINT uq_session_patient       UNIQUE (session_id, patient_id)
);

CREATE TRIGGER trg_appointments_updated_at
    BEFORE UPDATE ON appointments
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

-- Indexes
CREATE INDEX IF NOT EXISTS idx_appointments_patient_id  ON appointments (patient_id);
CREATE INDEX IF NOT EXISTS idx_appointments_session_id  ON appointments (session_id);
CREATE INDEX IF NOT EXISTS idx_appointments_status      ON appointments (status);
CREATE INDEX IF NOT EXISTS idx_appointments_created_at  ON appointments (created_at DESC);


-- ============================================================
-- TABLE: queue
--   One row per active session — tracks the live current number.
--   Updated in real-time via WebSocket / Spring Boot events.
-- ============================================================

CREATE TABLE IF NOT EXISTS queue (
    queue_id        UUID        PRIMARY KEY DEFAULT uuid_generate_v4(),
    session_id      UUID        NOT NULL,
    current_number  SMALLINT    NOT NULL DEFAULT 0 CHECK (current_number >= 0),
    last_called_at  TIMESTAMPTZ,
    last_updated    TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_queue_session FOREIGN KEY (session_id) REFERENCES sessions (session_id) ON DELETE CASCADE,
    CONSTRAINT uq_queue_session UNIQUE (session_id)
);

-- Indexes
CREATE INDEX IF NOT EXISTS idx_queue_session_id ON queue (session_id);


-- ============================================================
-- TABLE: prescriptions
-- ============================================================

CREATE TABLE IF NOT EXISTS prescriptions (
    prescription_id UUID        PRIMARY KEY DEFAULT uuid_generate_v4(),
    doctor_id       UUID        NOT NULL,
    patient_id      UUID        NOT NULL,
    staff_id        UUID,                                   -- staff who issued / printed it
    session_id      UUID        NOT NULL,
    appointment_id  UUID,
    diagnosis       TEXT,
    notes           TEXT,
    is_dispensed    BOOLEAN     NOT NULL DEFAULT FALSE,     -- TRUE once pharmacy has dispensed
    created_at      TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_prescription_doctor       FOREIGN KEY (doctor_id)      REFERENCES doctors       (doctor_id)      ON DELETE RESTRICT,
    CONSTRAINT fk_prescription_patient      FOREIGN KEY (patient_id)     REFERENCES patients      (patient_id)     ON DELETE RESTRICT,
    CONSTRAINT fk_prescription_staff        FOREIGN KEY (staff_id)       REFERENCES staff         (staff_id)       ON DELETE SET NULL,
    CONSTRAINT fk_prescription_session      FOREIGN KEY (session_id)     REFERENCES sessions      (session_id)     ON DELETE RESTRICT,
    CONSTRAINT fk_prescription_appointment  FOREIGN KEY (appointment_id) REFERENCES appointments  (appointment_id) ON DELETE SET NULL
);

CREATE TRIGGER trg_prescriptions_updated_at
    BEFORE UPDATE ON prescriptions
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

-- Indexes
CREATE INDEX IF NOT EXISTS idx_prescriptions_doctor_id      ON prescriptions (doctor_id);
CREATE INDEX IF NOT EXISTS idx_prescriptions_patient_id     ON prescriptions (patient_id);
CREATE INDEX IF NOT EXISTS idx_prescriptions_session_id     ON prescriptions (session_id);
CREATE INDEX IF NOT EXISTS idx_prescriptions_appointment_id ON prescriptions (appointment_id);


-- ============================================================
-- TABLE: prescription_items
--   Line-level medicines / dosages within a prescription.
-- ============================================================

CREATE TABLE IF NOT EXISTS prescription_items (
    item_id             UUID        PRIMARY KEY DEFAULT uuid_generate_v4(),
    prescription_id     UUID        NOT NULL,
    medicine_name       VARCHAR(200) NOT NULL,
    dosage              VARCHAR(100) NOT NULL,
    frequency           VARCHAR(100) NOT NULL,
    duration            VARCHAR(100),
    quantity            SMALLINT    CHECK (quantity > 0),
    instructions        TEXT,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_item_prescription FOREIGN KEY (prescription_id) REFERENCES prescriptions (prescription_id) ON DELETE CASCADE
);

-- Indexes
CREATE INDEX IF NOT EXISTS idx_prescription_items_prescription_id ON prescription_items (prescription_id);


-- ============================================================
-- TABLE: payments
-- ============================================================

CREATE TABLE IF NOT EXISTS payments (
    payment_id          UUID                PRIMARY KEY DEFAULT uuid_generate_v4(),
    appointment_id      UUID                NOT NULL,
    amount              NUMERIC(10, 2)      NOT NULL CHECK (amount >= 0),
    status              payment_status      NOT NULL DEFAULT 'PENDING',
    payment_method      payment_method_type,
    transaction_ref     VARCHAR(150),                       -- external gateway reference / receipt
    paid_at             TIMESTAMPTZ,
    created_at          TIMESTAMPTZ         NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMPTZ         NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_payment_appointment   FOREIGN KEY (appointment_id) REFERENCES appointments (appointment_id) ON DELETE RESTRICT,
    CONSTRAINT uq_payment_appointment   UNIQUE (appointment_id)      -- one payment record per appointment
);

CREATE TRIGGER trg_payments_updated_at
    BEFORE UPDATE ON payments
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

-- Indexes
CREATE INDEX IF NOT EXISTS idx_payments_appointment_id ON payments (appointment_id);
CREATE INDEX IF NOT EXISTS idx_payments_status         ON payments (status);
CREATE INDEX IF NOT EXISTS idx_payments_paid_at        ON payments (paid_at DESC);


-- ============================================================
-- TABLE: pharmacies
-- ============================================================

CREATE TABLE IF NOT EXISTS pharmacies (
    pharmacy_id     UUID        PRIMARY KEY DEFAULT uuid_generate_v4(),
    name            VARCHAR(150) NOT NULL,
    location        VARCHAR(255) NOT NULL,
    available       BOOLEAN     NOT NULL DEFAULT TRUE,
    contact_number  VARCHAR(20),
    opening_hours   VARCHAR(100),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TRIGGER trg_pharmacies_updated_at
    BEFORE UPDATE ON pharmacies
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

-- Indexes
CREATE INDEX IF NOT EXISTS idx_pharmacies_available ON pharmacies (available);


-- ============================================================
-- TABLE: pharmacy_inventory
--   Medicines stocked at each pharmacy.
-- ============================================================

CREATE TABLE IF NOT EXISTS pharmacy_inventory (
    inventory_id    UUID            PRIMARY KEY DEFAULT uuid_generate_v4(),
    pharmacy_id     UUID            NOT NULL,
    medicine_name   VARCHAR(200)    NOT NULL,
    generic_name    VARCHAR(200),
    category        VARCHAR(100),
    quantity        INT             NOT NULL DEFAULT 0 CHECK (quantity >= 0),
    unit            VARCHAR(50),
    unit_price      NUMERIC(10, 2)  CHECK (unit_price >= 0),
    expiry_date     DATE,
    reorder_level   INT             DEFAULT 10 CHECK (reorder_level >= 0),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_inventory_pharmacy FOREIGN KEY (pharmacy_id) REFERENCES pharmacies (pharmacy_id) ON DELETE CASCADE
);

CREATE TRIGGER trg_pharmacy_inventory_updated_at
    BEFORE UPDATE ON pharmacy_inventory
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

-- Indexes
CREATE INDEX IF NOT EXISTS idx_pharmacy_inventory_pharmacy_id   ON pharmacy_inventory (pharmacy_id);
CREATE INDEX IF NOT EXISTS idx_pharmacy_inventory_medicine_name ON pharmacy_inventory (medicine_name);
CREATE INDEX IF NOT EXISTS idx_pharmacy_inventory_expiry        ON pharmacy_inventory (expiry_date);


-- ============================================================
-- TABLE: chatbot_sessions
--   One logical conversation per patient / guest interaction.
-- ============================================================

CREATE TABLE IF NOT EXISTS chatbot_sessions (
    chatbot_session_id  UUID        PRIMARY KEY DEFAULT uuid_generate_v4(),
    patient_id          UUID,                               -- NULL = unauthenticated guest
    session_token       VARCHAR(255) NOT NULL,
    started_at          TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ended_at            TIMESTAMPTZ,
    is_active           BOOLEAN     NOT NULL DEFAULT TRUE,

    CONSTRAINT fk_chatbot_session_patient FOREIGN KEY (patient_id) REFERENCES patients (patient_id) ON DELETE SET NULL,
    CONSTRAINT uq_chatbot_session_token   UNIQUE (session_token)
);

-- Indexes
CREATE INDEX IF NOT EXISTS idx_chatbot_sessions_patient_id    ON chatbot_sessions (patient_id);
CREATE INDEX IF NOT EXISTS idx_chatbot_sessions_session_token ON chatbot_sessions (session_token);
CREATE INDEX IF NOT EXISTS idx_chatbot_sessions_is_active     ON chatbot_sessions (is_active);


-- ============================================================
-- TABLE: chatbot_messages
--   Individual turns within a chatbot session.
-- ============================================================

CREATE TABLE IF NOT EXISTS chatbot_messages (
    message_id          UUID            PRIMARY KEY DEFAULT uuid_generate_v4(),
    chatbot_session_id  UUID            NOT NULL,
    sender              VARCHAR(10)     NOT NULL CHECK (sender IN ('USER', 'BOT')),
    intent              chatbot_intent  DEFAULT 'UNKNOWN',
    message_text        TEXT            NOT NULL,
    metadata            JSONB,                              -- extracted entities, appointment refs, etc.
    created_at          TIMESTAMPTZ     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_chatbot_message_session FOREIGN KEY (chatbot_session_id) REFERENCES chatbot_sessions (chatbot_session_id) ON DELETE CASCADE
);

-- Indexes
CREATE INDEX IF NOT EXISTS idx_chatbot_messages_session_id ON chatbot_messages (chatbot_session_id);
CREATE INDEX IF NOT EXISTS idx_chatbot_messages_intent     ON chatbot_messages (intent);
CREATE INDEX IF NOT EXISTS idx_chatbot_messages_created_at ON chatbot_messages (created_at DESC);


-- ============================================================
-- VIEWS (convenience — optional but handy for the backend)
-- ============================================================

-- Live queue status joined with session & doctor info
CREATE OR REPLACE VIEW vw_live_queue AS
SELECT
    q.queue_id,
    q.session_id,
    q.current_number,
    q.last_called_at,
    q.last_updated,
    s.date            AS session_date,
    s.start_time,
    s.end_time,
    s.status          AS session_status,
    s.max_patients,
    d.doctor_id,
    d.full_name       AS doctor_name,
    d.specialization,
    r.room_number,
    r.type            AS room_type
FROM queue       q
JOIN sessions    s ON s.session_id = q.session_id
JOIN doctors     d ON d.doctor_id  = s.doctor_id
JOIN rooms       r ON r.room_id    = s.room_id;


-- Patient appointments with doctor and session details
CREATE OR REPLACE VIEW vw_patient_appointments AS
SELECT
    a.appointment_id,
    a.queue_number,
    a.status          AS appointment_status,
    a.booked_via,
    a.created_at      AS booked_at,
    p.patient_id,
    p.full_name       AS patient_name,
    p.email           AS patient_email,
    p.contact_number  AS patient_contact,
    d.doctor_id,
    d.full_name       AS doctor_name,
    d.specialization,
    s.session_id,
    s.date            AS session_date,
    s.start_time,
    s.end_time,
    s.status          AS session_status,
    r.room_number,
    py.payment_id,
    py.amount,
    py.status         AS payment_status,
    py.payment_method
FROM appointments   a
JOIN patients       p  ON p.patient_id  = a.patient_id
JOIN sessions       s  ON s.session_id  = a.session_id
JOIN doctors        d  ON d.doctor_id   = s.doctor_id
JOIN rooms          r  ON r.room_id     = s.room_id
LEFT JOIN payments  py ON py.appointment_id = a.appointment_id;


-- Doctor sessions overview
CREATE OR REPLACE VIEW vw_doctor_sessions AS
SELECT
    s.session_id,
    s.date,
    s.start_time,
    s.end_time,
    s.status          AS session_status,
    s.max_patients,
    d.doctor_id,
    d.full_name       AS doctor_name,
    d.specialization,
    r.room_id,
    r.room_number,
    r.type            AS room_type,
    COUNT(a.appointment_id)                                                 AS total_booked,
    COUNT(a.appointment_id) FILTER (WHERE a.status = 'COMPLETED')          AS total_completed,
    COUNT(a.appointment_id) FILTER (WHERE a.status = 'CANCELLED')          AS total_cancelled,
    COUNT(a.appointment_id) FILTER (WHERE a.status = 'NO_SHOW')            AS total_no_show
FROM sessions       s
JOIN doctors        d  ON d.doctor_id = s.doctor_id
JOIN rooms          r  ON r.room_id   = s.room_id
LEFT JOIN appointments a ON a.session_id = s.session_id
GROUP BY s.session_id, d.doctor_id, d.full_name, d.specialization,
         r.room_id, r.room_number, r.type;


-- ============================================================
-- SEED DATA — minimal bootstrapping
-- ============================================================

-- Default Admin account (password should be changed immediately)
INSERT INTO staff (staff_id, name, email, password, role)
VALUES (
    uuid_generate_v4(),
    'System Administrator',
    'admin@hospital.lk',
    '$2a$12$CHANGE_THIS_BCRYPT_HASH',          -- replace with a real bcrypt hash
    'ADMIN'
)
ON CONFLICT (email) DO NOTHING;

-- Default consultation rooms
INSERT INTO rooms (room_number, type, status, floor, capacity) VALUES
    ('C-01', 'CONSULTATION', 'AVAILABLE', 1, 1),
    ('C-02', 'CONSULTATION', 'AVAILABLE', 1, 1),
    ('C-03', 'CONSULTATION', 'AVAILABLE', 1, 1),
    ('G-01', 'GENERAL',      'AVAILABLE', 2, 4),
    ('G-02', 'GENERAL',      'AVAILABLE', 2, 4),
    ('ICU-1','ICU',          'AVAILABLE', 3, 2),
    ('PH-01','PHARMACY',     'AVAILABLE', 0, 1)
ON CONFLICT (room_number) DO NOTHING;

-- Default pharmacy
INSERT INTO pharmacies (name, location, contact_number, opening_hours, available)
VALUES (
    'Main Pharmacy',
    'Ground Floor, Block A',
    '+94 11 000 0000',
    '08:00 - 20:00',
    TRUE
)
ON CONFLICT DO NOTHING;
