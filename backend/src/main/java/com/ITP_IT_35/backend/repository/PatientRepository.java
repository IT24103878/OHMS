package com.ITP_IT_35.backend.repository;

import com.ITP_IT_35.backend.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PatientRepository extends JpaRepository<Patient, UUID> {

    Optional<Patient> findByEmail(String email);

    Optional<Patient> findBySupabaseUid(UUID supabaseUid);

    boolean existsByEmail(String email);
}
