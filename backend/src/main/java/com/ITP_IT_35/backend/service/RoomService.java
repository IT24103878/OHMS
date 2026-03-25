package com.ITP_IT_35.backend.service;

import com.ITP_IT_35.backend.dto.response.RoomResponse;
import com.ITP_IT_35.backend.entity.enums.RoomStatus;
import com.ITP_IT_35.backend.entity.enums.RoomType;

import java.util.List;
import java.util.UUID;

public interface RoomService {
    RoomResponse getById(UUID roomId);
    List<RoomResponse> getAll();
    List<RoomResponse> getAvailable();
    List<RoomResponse> getByType(RoomType type);
    RoomResponse updateStatus(UUID roomId, RoomStatus newStatus);
}
