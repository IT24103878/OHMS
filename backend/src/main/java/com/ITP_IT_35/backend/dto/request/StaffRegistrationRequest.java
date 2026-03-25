package com.ITP_IT_35.backend.dto.request;

import com.ITP_IT_35.backend.entity.enums.StaffRole;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class StaffRegistrationRequest {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100)
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @NotNull(message = "Role is required")
    private StaffRole role;

    @Pattern(regexp = "^[+]?[0-9]{7,15}$", message = "Contact number must be valid")
    private String contactNumber;

    /** Optional Supabase UID to link to Supabase Auth account. */
    private UUID supabaseUid;
}
