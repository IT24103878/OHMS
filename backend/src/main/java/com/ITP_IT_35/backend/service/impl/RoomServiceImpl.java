package com.ITP_IT_35.backend.service.impl;

import com.ITP_IT_35.backend.dto.response.RoomResponse;
import com.ITP_IT_35.backend.entity.Room;
import com.ITP_IT_35.backend.entity.enums.RoomStatus;
import com.ITP_IT_35.backend.entity.enums.RoomType;
import com.ITP_IT_35.backend.exception.ResourceNotFoundException;
import com.ITP_IT_35.backend.repository.RoomRepository;
import com.ITP_IT_35.backend.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;

    @Override
    public RoomResponse getById(UUID roomId) {
        return map(findById(roomId));
    }

    @Override
    public List<RoomResponse> getAll() {
        return roomRepository.findAll().stream().map(this::map).collect(Collectors.toList());
    }

    @Override
    public List<RoomResponse> getAvailable() {
        return roomRepository.findByStatus(RoomStatus.AVAILABLE).stream().map(this::map).collect(Collectors.toList());
    }

    @Override
    public List<RoomResponse> getByType(RoomType type) {
        return roomRepository.findByType(type).stream().map(this::map).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public RoomResponse updateStatus(UUID roomId, RoomStatus newStatus) {
        Room room = findById(roomId);
        room.setStatus(newStatus);
        return map(roomRepository.save(room));
    }

    private Room findById(UUID id) {
        return roomRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Room", "id", id));
    }

    private RoomResponse map(Room r) {
        return RoomResponse.builder()
                .roomId(r.getRoomId()).roomNumber(r.getRoomNumber())
                .type(r.getType()).status(r.getStatus())
                .floor(r.getFloor()).capacity(r.getCapacity())
                .description(r.getDescription())
                .createdAt(r.getCreatedAt()).updatedAt(r.getUpdatedAt())
                .build();
    }
}
