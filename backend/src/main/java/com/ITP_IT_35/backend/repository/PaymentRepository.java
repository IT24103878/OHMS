package com.ITP_IT_35.backend.repository;

import com.ITP_IT_35.backend.entity.Payment;
import com.ITP_IT_35.backend.entity.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    Optional<Payment> findByAppointmentAppointmentId(UUID appointmentId);
    List<Payment> findByStatus(PaymentStatus status);
}
