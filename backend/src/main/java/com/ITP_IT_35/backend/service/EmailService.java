package com.ITP_IT_35.backend.service;

import com.ITP_IT_35.backend.entity.Appointment;
import com.ITP_IT_35.backend.entity.Doctor;

public interface EmailService {
    void sendBookingConfirmation(Appointment appointment);
    void sendAppointmentReminder(Appointment appointment);
    void sendDoctorApprovalNotification(Doctor doctor);
    void sendDoctorRejectionNotification(Doctor doctor, String reason);
}
