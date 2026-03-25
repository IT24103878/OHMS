package com.ITP_IT_35.backend.dto.response;

import com.ITP_IT_35.backend.entity.enums.RoomStatus;
import com.ITP_IT_35.backend.entity.enums.RoomType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RoomResponse {
    private UUID        roomId;
    private String      roomNumber;
    private RoomType    type;
    private RoomStatus  status;
    private Short       floor;
    private short       capacity;
    private String      description;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
