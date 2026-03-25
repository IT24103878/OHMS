-- ================================================================
--  HOSPITAL MANAGEMENT SYSTEM
--  FILE 01 — ENUM Types & Shared Trigger Function
--  Run this FIRST in the Supabase SQL Editor
-- ================================================================


-- ----------------------------------------------------------------
-- ENUM: doctor_status
-- ----------------------------------------------------------------
DO $$ BEGIN
    CREATE TYPE doctor_status AS ENUM (
        'PENDING',
        'APPROVED',
        'REJECTED'
    );
EXCEPTION WHEN duplicate_object THEN
    RAISE NOTICE 'TYPE doctor_status already exists, skipping.';
END $$;


-- ----------------------------------------------------------------
-- ENUM: staff_role
-- ----------------------------------------------------------------
DO $$ BEGIN
    CREATE TYPE staff_role AS ENUM (
        'ADMIN',
        'RECEPTIONIST',
        'PHARMACIST',
        'NURSE',
        'STAFF'
    );
EXCEPTION WHEN duplicate_object THEN
    RAISE NOTICE 'TYPE staff_role already exists, skipping.';
END $$;


-- ----------------------------------------------------------------
-- ENUM: room_type
-- ----------------------------------------------------------------
DO $$ BEGIN
    CREATE TYPE room_type AS ENUM (
        'CONSULTATION',
        'GENERAL',
        'PRIVATE',
        'ICU',
        'EMERGENCY',
        'OPERATION',
        'PHARMACY'
    );
EXCEPTION WHEN duplicate_object THEN
    RAISE NOTICE 'TYPE room_type already exists, skipping.';
END $$;


-- ----------------------------------------------------------------
-- ENUM: room_status
-- ----------------------------------------------------------------
DO $$ BEGIN
    CREATE TYPE room_status AS ENUM (
        'AVAILABLE',
        'OCCUPIED',
        'MAINTENANCE'
    );
EXCEPTION WHEN duplicate_object THEN
    RAISE NOTICE 'TYPE room_status already exists, skipping.';
END $$;


-- ----------------------------------------------------------------
-- ENUM: session_status
-- ----------------------------------------------------------------
DO $$ BEGIN
    CREATE TYPE session_status AS ENUM (
        'UPCOMING',
        'ACTIVE',
        'COMPLETED',
        'CANCELLED'
    );
EXCEPTION WHEN duplicate_object THEN
    RAISE NOTICE 'TYPE session_status already exists, skipping.';
END $$;


-- ----------------------------------------------------------------
-- ENUM: appointment_status
-- ----------------------------------------------------------------
DO $$ BEGIN
    CREATE TYPE appointment_status AS ENUM (
        'BOOKED',
        'CONFIRMED',
        'COMPLETED',
        'CANCELLED',
        'NO_SHOW'
    );
EXCEPTION WHEN duplicate_object THEN
    RAISE NOTICE 'TYPE appointment_status already exists, skipping.';
END $$;


-- ----------------------------------------------------------------
-- ENUM: payment_status
-- ----------------------------------------------------------------
DO $$ BEGIN
    CREATE TYPE payment_status AS ENUM (
        'PENDING',
        'PAID',
        'CASH'
    );
EXCEPTION WHEN duplicate_object THEN
    RAISE NOTICE 'TYPE payment_status already exists, skipping.';
END $$;


-- ----------------------------------------------------------------
-- ENUM: payment_method_type
-- ----------------------------------------------------------------
DO $$ BEGIN
    CREATE TYPE payment_method_type AS ENUM (
        'CASH',
        'CARD',
        'ONLINE_TRANSFER',
        'INSURANCE'
    );
EXCEPTION WHEN duplicate_object THEN
    RAISE NOTICE 'TYPE payment_method_type already exists, skipping.';
END $$;


-- ----------------------------------------------------------------
-- ENUM: gender_type
-- ----------------------------------------------------------------
DO $$ BEGIN
    CREATE TYPE gender_type AS ENUM (
        'MALE',
        'FEMALE',
        'OTHER'
    );
EXCEPTION WHEN duplicate_object THEN
    RAISE NOTICE 'TYPE gender_type already exists, skipping.';
END $$;


-- ----------------------------------------------------------------
-- ENUM: blood_group_type
-- ----------------------------------------------------------------
DO $$ BEGIN
    CREATE TYPE blood_group_type AS ENUM (
        'A+',
        'A-',
        'B+',
        'B-',
        'AB+',
        'AB-',
        'O+',
        'O-'
    );
EXCEPTION WHEN duplicate_object THEN
    RAISE NOTICE 'TYPE blood_group_type already exists, skipping.';
END $$;


-- ----------------------------------------------------------------
-- ENUM: chatbot_intent
-- ----------------------------------------------------------------
DO $$ BEGIN
    CREATE TYPE chatbot_intent AS ENUM (
        'BOOK_APPOINTMENT',
        'VIEW_APPOINTMENT',
        'CANCEL_APPOINTMENT',
        'VIEW_QUEUE',
        'FIND_DOCTOR',
        'GENERAL_INQUIRY',
        'UNKNOWN'
    );
EXCEPTION WHEN duplicate_object THEN
    RAISE NOTICE 'TYPE chatbot_intent already exists, skipping.';
END $$;


-- ----------------------------------------------------------------
-- SHARED TRIGGER FUNCTION — auto-updates updated_at column
-- Attached to every table that has an updated_at column.
-- ----------------------------------------------------------------
CREATE OR REPLACE FUNCTION fn_set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;
