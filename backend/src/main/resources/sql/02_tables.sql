-- ================================================================
--  HOSPITAL MANAGEMENT SYSTEM
--  FILE 02 — All Core Tables, Constraints & Indexes
--  Run this SECOND in the Supabase SQL Editor
--  (after 01_enums_and_types.sql)
-- ================================================================


-- ----------------------------------------------------------------
-- TABLE: staff
--  Admins, receptionists, pharmacists, nurses, etc.
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS staff (
    staff_id        UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    name            VARCHAR(100)    NOT NULL,
    email           VARCHAR(150)    NOT NULL,
    password        VARCHAR(255)    NOT NULL,
    role            staff_role      NOT NULL DEFAULT 'STAFF',
    contact_number  VARCHAR(20),
    supabase_uid    UUID            UNIQUE,
    is_active       BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_staff_email UNIQUE (email)
);

CREATE OR REPLACE TRIGGER trg_staff_updated_at
    BEFORE UPDATE ON staff
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

CREATE INDEX IF NOT EXISTS idx_staff_email      ON staff (email);
CREATE INDEX IF NOT EXISTS idx_staff_role       ON staff (role);
CREATE INDEX IF NOT EXISTS idx_staff_supabase   ON staff (supabase_uid);


-- ----------------------------------------------------------------
-- TABLE: doctors
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS doctors (
    doctor_id               UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    full_name               VARCHAR(100)    NOT NULL,
    email                   VARCHAR(150)    NOT NULL,
    password                VARCHAR(255)    NOT NULL,
    nic                     VARCHAR(20)     NOT NULL,
    specialization          VARCHAR(100)    NOT NULL,
    contact_number          VARCHAR(20)     NOT NULL,
    years_of_experience     INT             NOT NULL DEFAULT 0,
    license_number          VARCHAR(50)     NOT NULL,
    profile_image_url       TEXT,
    supabase_uid            UUID            UNIQUE,
    status                  doctor_status   NOT NULL DEFAULT 'PENDING',
    is_active               BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at              TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_doctor_email      UNIQUE (email),
    CONSTRAINT uq_doctor_nic        UNIQUE (nic),
    CONSTRAINT uq_doctor_license    UNIQUE (license_number),
    CONSTRAINT chk_doctor_exp       CHECK  (years_of_experience >= 0)
);

CREATE OR REPLACE TRIGGER trg_doctors_updated_at
    BEFORE UPDATE ON doctors
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

CREATE INDEX IF NOT EXISTS idx_doctors_email            ON doctors (email);
CREATE INDEX IF NOT EXISTS idx_doctors_status           ON doctors (status);
CREATE INDEX IF NOT EXISTS idx_doctors_specialization   ON doctors (specialization);
CREATE INDEX IF NOT EXISTS idx_doctors_supabase         ON doctors (supabase_uid);


-- ----------------------------------------------------------------
-- TABLE: patients
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS patients (
    patient_id      UUID                PRIMARY KEY DEFAULT gen_random_uuid(),
    full_name       VARCHAR(100)        NOT NULL,
    email           VARCHAR(150)        NOT NULL,
    password        VARCHAR(255)        NOT NULL,
    contact_number  VARCHAR(20),
    date_of_birth   DATE,
    gender          gender_type,
    address         TEXT,
    blood_group     blood_group_type,
    supabase_uid    UUID                UNIQUE,
    is_active       BOOLEAN             NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ         NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ         NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_patient_email UNIQUE (email)
);

CREATE OR REPLACE TRIGGER trg_patients_updated_at
    BEFORE UPDATE ON patients
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

CREATE INDEX IF NOT EXISTS idx_patients_email       ON patients (email);
CREATE INDEX IF NOT EXISTS idx_patients_supabase    ON patients (supabase_uid);


-- ----------------------------------------------------------------
-- TABLE: rooms
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS rooms (
    room_id         UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    room_number     VARCHAR(20)     NOT NULL,
    type            room_type       NOT NULL DEFAULT 'CONSULTATION',
    status          room_status     NOT NULL DEFAULT 'AVAILABLE',
    floor           SMALLINT,
    capacity        SMALLINT        NOT NULL DEFAULT 1,
    description     TEXT,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT uq_room_number   UNIQUE (room_number),
    CONSTRAINT chk_room_cap     CHECK  (capacity > 0)
);

CREATE OR REPLACE TRIGGER trg_rooms_updated_at
    BEFORE UPDATE ON rooms
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

CREATE INDEX IF NOT EXISTS idx_rooms_status ON rooms (status);
CREATE INDEX IF NOT EXISTS idx_rooms_type   ON rooms (type);


-- ----------------------------------------------------------------
-- TABLE: sessions
--  A doctor-room time block during which patients are seen.
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS sessions (
    session_id      UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    doctor_id       UUID            NOT NULL,
    room_id         UUID            NOT NULL,
    date            DATE            NOT NULL,
    start_time      TIME            NOT NULL,
    end_time        TIME            NOT NULL,
    status          session_status  NOT NULL DEFAULT 'UPCOMING',
    max_patients    SMALLINT        NOT NULL DEFAULT 20,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_session_doctor    FOREIGN KEY (doctor_id) REFERENCES doctors (doctor_id) ON DELETE RESTRICT,
    CONSTRAINT fk_session_room      FOREIGN KEY (room_id)   REFERENCES rooms   (room_id)   ON DELETE RESTRICT,
    CONSTRAINT chk_session_time     CHECK (end_time > start_time),
    CONSTRAINT chk_session_max_pat  CHECK (max_patients > 0)
);

CREATE OR REPLACE TRIGGER trg_sessions_updated_at
    BEFORE UPDATE ON sessions
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

CREATE INDEX IF NOT EXISTS idx_sessions_doctor_id   ON sessions (doctor_id);
CREATE INDEX IF NOT EXISTS idx_sessions_room_id     ON sessions (room_id);
CREATE INDEX IF NOT EXISTS idx_sessions_date        ON sessions (date);
CREATE INDEX IF NOT EXISTS idx_sessions_status      ON sessions (status);


-- ----------------------------------------------------------------
-- TABLE: appointments
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS appointments (
    appointment_id  UUID                PRIMARY KEY DEFAULT gen_random_uuid(),
    patient_id      UUID                NOT NULL,
    session_id      UUID                NOT NULL,
    queue_number    SMALLINT            NOT NULL,
    status          appointment_status  NOT NULL DEFAULT 'BOOKED',
    booked_via      VARCHAR(20)         NOT NULL DEFAULT 'MANUAL',
    notes           TEXT,
    created_at      TIMESTAMPTZ         NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ         NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_appointment_patient   FOREIGN KEY (patient_id)  REFERENCES patients (patient_id)  ON DELETE RESTRICT,
    CONSTRAINT fk_appointment_session   FOREIGN KEY (session_id)  REFERENCES sessions (session_id)  ON DELETE RESTRICT,
    CONSTRAINT uq_session_queue_number  UNIQUE (session_id, queue_number),
    CONSTRAINT uq_session_patient       UNIQUE (session_id, patient_id),
    CONSTRAINT chk_queue_number         CHECK  (queue_number > 0),
    CONSTRAINT chk_booked_via           CHECK  (booked_via IN ('MANUAL', 'CHATBOT', 'SELF_SERVICE'))
);

CREATE OR REPLACE TRIGGER trg_appointments_updated_at
    BEFORE UPDATE ON appointments
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

CREATE INDEX IF NOT EXISTS idx_appointments_patient_id  ON appointments (patient_id);
CREATE INDEX IF NOT EXISTS idx_appointments_session_id  ON appointments (session_id);
CREATE INDEX IF NOT EXISTS idx_appointments_status      ON appointments (status);
CREATE INDEX IF NOT EXISTS idx_appointments_created_at  ON appointments (created_at DESC);


-- ----------------------------------------------------------------
-- TABLE: queue
--  One row per session — tracks the live current queue number.
--  Updated in real-time via WebSocket / Spring Boot events.
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS queue (
    queue_id        UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id      UUID        NOT NULL,
    current_number  SMALLINT    NOT NULL DEFAULT 0,
    last_called_at  TIMESTAMPTZ,
    last_updated    TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_queue_session FOREIGN KEY (session_id) REFERENCES sessions (session_id) ON DELETE CASCADE,
    CONSTRAINT uq_queue_session UNIQUE (session_id),
    CONSTRAINT chk_current_num  CHECK  (current_number >= 0)
);

CREATE INDEX IF NOT EXISTS idx_queue_session_id ON queue (session_id);


-- ----------------------------------------------------------------
-- TABLE: prescriptions
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS prescriptions (
    prescription_id UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    doctor_id       UUID        NOT NULL,
    patient_id      UUID        NOT NULL,
    staff_id        UUID,
    session_id      UUID        NOT NULL,
    appointment_id  UUID,
    diagnosis       TEXT,
    notes           TEXT,
    is_dispensed    BOOLEAN     NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_prescription_doctor       FOREIGN KEY (doctor_id)      REFERENCES doctors       (doctor_id)      ON DELETE RESTRICT,
    CONSTRAINT fk_prescription_patient      FOREIGN KEY (patient_id)     REFERENCES patients      (patient_id)     ON DELETE RESTRICT,
    CONSTRAINT fk_prescription_staff        FOREIGN KEY (staff_id)       REFERENCES staff         (staff_id)       ON DELETE SET NULL,
    CONSTRAINT fk_prescription_session      FOREIGN KEY (session_id)     REFERENCES sessions      (session_id)     ON DELETE RESTRICT,
    CONSTRAINT fk_prescription_appointment  FOREIGN KEY (appointment_id) REFERENCES appointments  (appointment_id) ON DELETE SET NULL
);

CREATE OR REPLACE TRIGGER trg_prescriptions_updated_at
    BEFORE UPDATE ON prescriptions
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

CREATE INDEX IF NOT EXISTS idx_prescriptions_doctor_id      ON prescriptions (doctor_id);
CREATE INDEX IF NOT EXISTS idx_prescriptions_patient_id     ON prescriptions (patient_id);
CREATE INDEX IF NOT EXISTS idx_prescriptions_session_id     ON prescriptions (session_id);
CREATE INDEX IF NOT EXISTS idx_prescriptions_appointment_id ON prescriptions (appointment_id);


-- ----------------------------------------------------------------
-- TABLE: prescription_items
--  Individual medicine lines within a single prescription.
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS prescription_items (
    item_id             UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    prescription_id     UUID            NOT NULL,
    medicine_name       VARCHAR(200)    NOT NULL,
    dosage              VARCHAR(100)    NOT NULL,
    frequency           VARCHAR(100)    NOT NULL,
    duration            VARCHAR(100),
    quantity            SMALLINT,
    instructions        TEXT,
    created_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_item_prescription FOREIGN KEY (prescription_id) REFERENCES prescriptions (prescription_id) ON DELETE CASCADE,
    CONSTRAINT chk_item_quantity    CHECK (quantity IS NULL OR quantity > 0)
);

CREATE INDEX IF NOT EXISTS idx_prescription_items_prescription_id ON prescription_items (prescription_id);


-- ----------------------------------------------------------------
-- TABLE: payments
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS payments (
    payment_id      UUID                    PRIMARY KEY DEFAULT gen_random_uuid(),
    appointment_id  UUID                    NOT NULL,
    amount          NUMERIC(10, 2)          NOT NULL,
    status          payment_status          NOT NULL DEFAULT 'PENDING',
    payment_method  payment_method_type,
    transaction_ref VARCHAR(150),
    paid_at         TIMESTAMPTZ,
    created_at      TIMESTAMPTZ             NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ             NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_payment_appointment   FOREIGN KEY (appointment_id) REFERENCES appointments (appointment_id) ON DELETE RESTRICT,
    CONSTRAINT uq_payment_appointment   UNIQUE  (appointment_id),
    CONSTRAINT chk_payment_amount       CHECK   (amount >= 0)
);

CREATE OR REPLACE TRIGGER trg_payments_updated_at
    BEFORE UPDATE ON payments
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

CREATE INDEX IF NOT EXISTS idx_payments_appointment_id  ON payments (appointment_id);
CREATE INDEX IF NOT EXISTS idx_payments_status          ON payments (status);
CREATE INDEX IF NOT EXISTS idx_payments_paid_at         ON payments (paid_at DESC);


-- ----------------------------------------------------------------
-- TABLE: pharmacies
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS pharmacies (
    pharmacy_id     UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    name            VARCHAR(150)    NOT NULL,
    location        VARCHAR(255)    NOT NULL,
    available       BOOLEAN         NOT NULL DEFAULT TRUE,
    contact_number  VARCHAR(20),
    opening_hours   VARCHAR(100),
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE OR REPLACE TRIGGER trg_pharmacies_updated_at
    BEFORE UPDATE ON pharmacies
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

CREATE INDEX IF NOT EXISTS idx_pharmacies_available ON pharmacies (available);


-- ----------------------------------------------------------------
-- TABLE: pharmacy_inventory
--  Medicines stocked at each pharmacy.
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS pharmacy_inventory (
    inventory_id    UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    pharmacy_id     UUID            NOT NULL,
    medicine_name   VARCHAR(200)    NOT NULL,
    generic_name    VARCHAR(200),
    category        VARCHAR(100),
    quantity        INT             NOT NULL DEFAULT 0,
    unit            VARCHAR(50),
    unit_price      NUMERIC(10, 2),
    expiry_date     DATE,
    reorder_level   INT             NOT NULL DEFAULT 10,
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_inventory_pharmacy    FOREIGN KEY (pharmacy_id) REFERENCES pharmacies (pharmacy_id) ON DELETE CASCADE,
    CONSTRAINT chk_inventory_qty        CHECK (quantity >= 0),
    CONSTRAINT chk_inventory_reorder    CHECK (reorder_level >= 0),
    CONSTRAINT chk_inventory_price      CHECK (unit_price IS NULL OR unit_price >= 0)
);

CREATE OR REPLACE TRIGGER trg_pharmacy_inventory_updated_at
    BEFORE UPDATE ON pharmacy_inventory
    FOR EACH ROW EXECUTE FUNCTION fn_set_updated_at();

CREATE INDEX IF NOT EXISTS idx_pharmacy_inventory_pharmacy_id   ON pharmacy_inventory (pharmacy_id);
CREATE INDEX IF NOT EXISTS idx_pharmacy_inventory_medicine_name ON pharmacy_inventory (medicine_name);
CREATE INDEX IF NOT EXISTS idx_pharmacy_inventory_expiry        ON pharmacy_inventory (expiry_date);


-- ----------------------------------------------------------------
-- TABLE: chatbot_sessions
--  One logical conversation per patient / guest interaction.
--  patient_id is NULL for unauthenticated (guest) users.
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS chatbot_sessions (
    chatbot_session_id  UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    patient_id          UUID,
    session_token       VARCHAR(255) NOT NULL,
    started_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    ended_at            TIMESTAMPTZ,
    is_active           BOOLEAN     NOT NULL DEFAULT TRUE,

    CONSTRAINT fk_chatbot_session_patient   FOREIGN KEY (patient_id) REFERENCES patients (patient_id) ON DELETE SET NULL,
    CONSTRAINT uq_chatbot_session_token     UNIQUE (session_token)
);

CREATE INDEX IF NOT EXISTS idx_chatbot_sessions_patient_id      ON chatbot_sessions (patient_id);
CREATE INDEX IF NOT EXISTS idx_chatbot_sessions_session_token   ON chatbot_sessions (session_token);
CREATE INDEX IF NOT EXISTS idx_chatbot_sessions_is_active       ON chatbot_sessions (is_active);


-- ----------------------------------------------------------------
-- TABLE: chatbot_messages
--  Every individual message turn within a chatbot session.
--  metadata JSONB stores extracted entities such as doctor name,
--  requested date, appointment IDs, etc.
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS chatbot_messages (
    message_id          UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    chatbot_session_id  UUID            NOT NULL,
    sender              VARCHAR(10)     NOT NULL,
    intent              chatbot_intent  DEFAULT 'UNKNOWN',
    message_text        TEXT            NOT NULL,
    metadata            JSONB,
    created_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_chatbot_message_session   FOREIGN KEY (chatbot_session_id) REFERENCES chatbot_sessions (chatbot_session_id) ON DELETE CASCADE,
    CONSTRAINT chk_chatbot_sender           CHECK (sender IN ('USER', 'BOT'))
);

CREATE INDEX IF NOT EXISTS idx_chatbot_messages_session_id  ON chatbot_messages (chatbot_session_id);
CREATE INDEX IF NOT EXISTS idx_chatbot_messages_intent      ON chatbot_messages (intent);
CREATE INDEX IF NOT EXISTS idx_chatbot_messages_created_at  ON chatbot_messages (created_at DESC);
