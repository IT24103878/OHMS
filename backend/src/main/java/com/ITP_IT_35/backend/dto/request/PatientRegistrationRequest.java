package com.ITP_IT_35.backend.dto.request;

import com.ITP_IT_35.backend.entity.enums.BloodGroupType;
import com.ITP_IT_35.backend.entity.enums.GenderType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PatientRegistrationRequest {

    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 100)
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @Pattern(regexp = "^[+]?[0-9]{7,15}$", message = "Contact number must be valid")
    private String contactNumber;

    private LocalDate dateOfBirth;
    private GenderType gender;
    private String address;
    private BloodGroupType bloodGroup;

    /** Optional — if the patient already has a Supabase account. */
    private UUID supabaseUid;
}
