package com.ITP_IT_35.backend.repository;

import com.ITP_IT_35.backend.entity.Room;
import com.ITP_IT_35.backend.entity.enums.RoomStatus;
import com.ITP_IT_35.backend.entity.enums.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoomRepository extends JpaRepository<Room, UUID> {

    Optional<Room> findByRoomNumber(String roomNumber);

    List<Room> findByStatus(RoomStatus status);

    List<Room> findByType(RoomType type);

    List<Room> findByTypeAndStatus(RoomType type, RoomStatus status);

    boolean existsByRoomNumber(String roomNumber);
}
