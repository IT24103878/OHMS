package com.ITP_IT_35.backend.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DoctorRegistrationRequest {

    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 150, message = "Email must not exceed 150 characters")
    private String email;

    @NotBlank(message = "NIC is required")
    @Size(min = 9, max = 20, message = "NIC must be between 9 and 20 characters")
    private String nic;

    @NotBlank(message = "Specialization is required")
    @Size(max = 100, message = "Specialization must not exceed 100 characters")
    private String specialization;

    @NotBlank(message = "Contact number is required")
    @Pattern(regexp = "^[+]?[0-9]{7,15}$", message = "Contact number must be valid")
    private String contactNumber;

    @Min(value = 0, message = "Years of experience cannot be negative")
    @Max(value = 70, message = "Years of experience seems too high")
    private int yearsOfExperience;

    @NotBlank(message = "Medical license number is required")
    @Size(max = 50, message = "License number must not exceed 50 characters")
    private String licenseNumber;

    /**
     * Supabase Auth user UUID.
     * The frontend obtains this from Supabase after signUp and passes it here
     * so the backend can link the local doctor record to the Supabase account.
     */
    @NotNull(message = "Supabase UID is required")
    private UUID supabaseUid;
}
