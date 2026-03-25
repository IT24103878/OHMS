package com.ITP_IT_35.backend.dto.response;

import com.ITP_IT_35.backend.entity.enums.DoctorStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DoctorResponse {

    private UUID doctorId;
    private String fullName;
    private String email;
    private String nic;
    private String specialization;
    private String contactNumber;
    private int yearsOfExperience;
    private String licenseNumber;
    private String profileImageUrl;
    private DoctorStatus status;
    private boolean isActive;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
