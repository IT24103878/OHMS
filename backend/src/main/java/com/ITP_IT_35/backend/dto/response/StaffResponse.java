package com.ITP_IT_35.backend.dto.response;

import com.ITP_IT_35.backend.entity.enums.StaffRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class StaffResponse {
    private UUID       staffId;
    private String     name;
    private String     email;
    private String     eid;
    private StaffRole  role;
    private String     contactNumber;
    private boolean    isActive;
    private OffsetDateTime createdAt;
}
