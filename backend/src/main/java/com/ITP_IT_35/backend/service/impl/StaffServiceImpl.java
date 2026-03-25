package com.ITP_IT_35.backend.service.impl;

import com.ITP_IT_35.backend.dto.request.StaffRegistrationRequest;
import com.ITP_IT_35.backend.dto.response.StaffResponse;
import com.ITP_IT_35.backend.entity.Staff;
import com.ITP_IT_35.backend.exception.BadRequestException;
import com.ITP_IT_35.backend.exception.ResourceNotFoundException;
import com.ITP_IT_35.backend.repository.StaffRepository;
import com.ITP_IT_35.backend.service.StaffService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StaffServiceImpl implements StaffService {

    private final StaffRepository staffRepository;

    @Override
    @Transactional
    public StaffResponse register(StaffRegistrationRequest request) {
        if (staffRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email '" + request.getEmail() + "' is already registered.");
        }
        // Auto-generate EID: EMP-XXX
        String eid = generateNextEid();

        Staff staff = Staff.builder()
                .name(request.getName())
                .email(request.getEmail())
                .eid(eid)
                .role(request.getRole())
                .contactNumber(request.getContactNumber())
                .supabaseUid(request.getSupabaseUid())
                .isActive(true)
                .build();

        Staff saved = staffRepository.save(staff);
        log.info("Staff registered [id={}, eid={}, role={}]", saved.getStaffId(), eid, saved.getRole());
        return mapToResponse(saved);
    }

    @Override
    public StaffResponse getById(UUID staffId) {
        return mapToResponse(findById(staffId));
    }

    @Override
    public List<StaffResponse> getAll() {
        return staffRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public String getEmailByEid(String eid) {
        return staffRepository.findByEid(eid)
                .map(Staff::getEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Staff", "EID", eid));
    }

    @Override
    @Transactional
    public StaffResponse update(UUID staffId, StaffRegistrationRequest request) {
        Staff staff = findById(staffId);
        if (request.getName()          != null) staff.setName(request.getName());
        if (request.getContactNumber() != null) staff.setContactNumber(request.getContactNumber());
        if (request.getRole()          != null) staff.setRole(request.getRole());
        if (request.getSupabaseUid()   != null) staff.setSupabaseUid(request.getSupabaseUid());
        return mapToResponse(staffRepository.save(staff));
    }

    @Override
    @Transactional
    public void deactivate(UUID staffId) {
        Staff staff = findById(staffId);
        staff.setActive(false);
        staffRepository.save(staff);
        log.info("Staff deactivated [id={}]", staffId);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Staff findById(UUID id) {
        return staffRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Staff", "id", id));
    }

    private String generateNextEid() {
        long count = staffRepository.count() + 1;
        return String.format("EMP-%03d", count);
    }

    private StaffResponse mapToResponse(Staff s) {
        return StaffResponse.builder()
                .staffId(s.getStaffId())
                .name(s.getName())
                .email(s.getEmail())
                .eid(s.getEid())
                .role(s.getRole())
                .contactNumber(s.getContactNumber())
                .isActive(s.isActive())
                .createdAt(s.getCreatedAt())
                .build();
    }
}
