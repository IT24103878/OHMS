package com.ITP_IT_35.backend.repository;

import com.ITP_IT_35.backend.entity.Staff;
import com.ITP_IT_35.backend.entity.enums.StaffRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StaffRepository extends JpaRepository<Staff, UUID> {

    Optional<Staff> findByEmail(String email);

    Optional<Staff> findBySupabaseUid(UUID supabaseUid);

    List<Staff> findByRole(StaffRole role);

    boolean existsByEmail(String email);

    Optional<Staff> findByEid(String eid);

    boolean existsByEid(String eid);
}
