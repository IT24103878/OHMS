package com.ITP_IT_35.backend.security;

import com.ITP_IT_35.backend.entity.enums.DoctorStatus;
import com.ITP_IT_35.backend.entity.enums.StaffRole;
import com.ITP_IT_35.backend.repository.DoctorRepository;
import com.ITP_IT_35.backend.repository.PatientRepository;
import com.ITP_IT_35.backend.repository.StaffRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * Resolves a Supabase UID → local DB row → UserPrincipal with the correct ROLE.
 *
 * Priority: STAFF (includes ADMIN) → DOCTOR → PATIENT
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtUserResolver {

    private final StaffRepository   staffRepository;
    private final DoctorRepository  doctorRepository;
    private final PatientRepository patientRepository;

    public Optional<UserPrincipal> resolve(UUID supabaseUid, String email) {

        // 1. Check staff table first (includes ADMIN)
        var staffOpt = staffRepository.findBySupabaseUid(supabaseUid);
        if (staffOpt.isPresent()) {
            var staff = staffOpt.get();
            String role = staff.getRole() == StaffRole.ADMIN ? "ROLE_ADMIN" : "ROLE_STAFF";
            return Optional.of(UserPrincipal.builder()
                    .supabaseUid(supabaseUid)
                    .email(email)
                    .role(role)
                    .localId(staff.getStaffId())
                    .build());
        }

        // 2. Check doctors table
        var doctorOpt = doctorRepository.findBySupabaseUid(supabaseUid);
        if (doctorOpt.isPresent()) {
            var doctor = doctorOpt.get();
            // Pending / rejected doctors can authenticate but not access protected routes
            String role = doctor.getStatus() == DoctorStatus.APPROVED
                    ? "ROLE_DOCTOR" : "ROLE_DOCTOR_PENDING";
            return Optional.of(UserPrincipal.builder()
                    .supabaseUid(supabaseUid)
                    .email(email)
                    .role(role)
                    .localId(doctor.getDoctorId())
                    .build());
        }

        // 3. Check patients table
        var patientOpt = patientRepository.findBySupabaseUid(supabaseUid);
        if (patientOpt.isPresent()) {
            var patient = patientOpt.get();
            return Optional.of(UserPrincipal.builder()
                    .supabaseUid(supabaseUid)
                    .email(email)
                    .role("ROLE_PATIENT")
                    .localId(patient.getPatientId())
                    .build());
        }

        log.debug("No local user found for supabase_uid={}", supabaseUid);
        return Optional.empty();
    }
}
