package com.ITP_IT_35.backend.repository;

import com.ITP_IT_35.backend.entity.Doctor;
import com.ITP_IT_35.backend.entity.enums.DoctorStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, UUID> {

    Optional<Doctor> findByEmail(String email);

    Optional<Doctor> findByNic(String nic);

    Optional<Doctor> findBySupabaseUid(UUID supabaseUid);

    Optional<Doctor> findByLicenseNumber(String licenseNumber);

    List<Doctor> findByStatus(DoctorStatus status);

    List<Doctor> findByStatusAndIsActive(DoctorStatus status, boolean isActive);

    List<Doctor> findBySpecializationContainingIgnoreCase(String specialization);

    boolean existsByEmail(String email);

    boolean existsByNic(String nic);

    boolean existsByLicenseNumber(String licenseNumber);

    @Query("SELECT d FROM Doctor d WHERE d.isActive = true AND d.status = 'APPROVED' ORDER BY d.fullName")
    List<Doctor> findAllActiveDoctors();

    @Query("SELECT d FROM Doctor d WHERE LOWER(d.fullName) LIKE LOWER(CONCAT('%', :name, '%')) AND d.status = 'APPROVED'")
    List<Doctor> searchByName(@Param("name") String name);
}
