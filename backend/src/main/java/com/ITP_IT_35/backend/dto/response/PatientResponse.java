package com.ITP_IT_35.backend.dto.response;

import com.ITP_IT_35.backend.entity.enums.BloodGroupType;
import com.ITP_IT_35.backend.entity.enums.GenderType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PatientResponse {
    private UUID patientId;
    private String fullName;
    private String email;
    private String contactNumber;
    private LocalDate dateOfBirth;
    private GenderType gender;
    private String address;
    private BloodGroupType bloodGroup;
    private boolean isActive;
    private OffsetDateTime createdAt;
}
