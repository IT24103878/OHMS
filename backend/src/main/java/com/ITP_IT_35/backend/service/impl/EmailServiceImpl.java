package com.ITP_IT_35.backend.service.impl;

import com.ITP_IT_35.backend.entity.Appointment;
import com.ITP_IT_35.backend.entity.Doctor;
import com.ITP_IT_35.backend.entity.Session;
import com.ITP_IT_35.backend.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:noreply@hospital.lk}")
    private String fromEmail;

    @Value("${app.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMMM yyyy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("hh:mm a");

    // ── Booking Confirmation ───────────────────────────────────────

    @Async
    @Override
    public void sendBookingConfirmation(Appointment appointment) {
        Session session = appointment.getSession();
        String to      = appointment.getPatient().getEmail();
        String name    = appointment.getPatient().getFullName();

        String subject = "Appointment Confirmed — Ticket #" + appointment.getQueueNumber();

        String body = buildBookingEmailBody(
                name,
                appointment.getQueueNumber(),
                session.getDoctor().getFullName(),
                session.getDoctor().getSpecialization(),
                session.getDate().format(DATE_FMT),
                session.getStartTime().format(TIME_FMT),
                session.getEndTime().format(TIME_FMT),
                session.getRoom().getRoomNumber(),
                appointment.getAppointmentId().toString()
        );

        sendHtml(to, subject, body);
    }

    // ── Day-Before Reminder ────────────────────────────────────────

    @Async
    @Override
    public void sendAppointmentReminder(Appointment appointment) {
        Session session = appointment.getSession();
        String to      = appointment.getPatient().getEmail();
        String name    = appointment.getPatient().getFullName();

        String subject = "Reminder: Your appointment is tomorrow — Please confirm";

        String confirmLink = frontendUrl + "/appointments/confirm/" + appointment.getAppointmentId();

        String body = buildReminderEmailBody(
                name,
                appointment.getQueueNumber(),
                session.getDoctor().getFullName(),
                session.getDoctor().getSpecialization(),
                session.getDate().format(DATE_FMT),
                session.getStartTime().format(TIME_FMT),
                session.getRoom().getRoomNumber(),
                confirmLink
        );

        sendHtml(to, subject, body);
    }

    // ── Doctor Approval ────────────────────────────────────────────

    @Async
    @Override
    public void sendDoctorApprovalNotification(Doctor doctor) {
        String subject = "Welcome! Your registration has been approved";
        String body = buildDoctorApprovalEmailBody(
                doctor.getFullName(),
                doctor.getSpecialization(),
                frontendUrl + "/doctor/login"
        );
        sendHtml(doctor.getEmail(), subject, body);
    }

    // ── Doctor Rejection ───────────────────────────────────────────

    @Async
    @Override
    public void sendDoctorRejectionNotification(Doctor doctor, String reason) {
        String subject = "Registration Update — Hospital Management System";
        String body = buildDoctorRejectionEmailBody(doctor.getFullName(), reason);
        sendHtml(doctor.getEmail(), subject, body);
    }

    // ── Internal send ─────────────────────────────────────────────

    private void sendHtml(String to, String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail, "Hospital Management System");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(message);
            log.info("Email sent to [{}] subject=[{}]", to, subject);
        } catch (MessagingException | java.io.UnsupportedEncodingException e) {
            log.error("Failed to send email to [{}]: {}", to, e.getMessage());
        }
    }

    // ── HTML Templates ────────────────────────────────────────────

    private String buildBookingEmailBody(String patientName, int ticketNumber,
            String doctorName, String specialization,
            String date, String startTime, String endTime,
            String roomNumber, String appointmentId) {
        return """
            <!DOCTYPE html>
            <html><head><meta charset="UTF-8">
            <style>
              body{font-family:Arial,sans-serif;background:#f4f6f9;margin:0;padding:0}
              .container{max-width:600px;margin:30px auto;background:#fff;border-radius:8px;overflow:hidden;box-shadow:0 2px 8px rgba(0,0,0,.1)}
              .header{background:#1a73e8;color:#fff;padding:24px 32px}
              .header h1{margin:0;font-size:22px}
              .body{padding:32px}
              .ticket{background:#e8f0fe;border-left:4px solid #1a73e8;padding:16px 20px;border-radius:4px;margin:20px 0}
              .ticket h2{margin:0;color:#1a73e8;font-size:28px}
              .detail-row{display:flex;padding:8px 0;border-bottom:1px solid #eee}
              .detail-label{width:160px;font-weight:600;color:#555}
              .detail-value{color:#333}
              .footer{background:#f4f6f9;padding:16px 32px;font-size:12px;color:#888;text-align:center}
              .btn{display:inline-block;margin-top:20px;padding:12px 28px;background:#1a73e8;color:#fff;text-decoration:none;border-radius:4px;font-weight:600}
            </style></head><body>
            <div class="container">
              <div class="header"><h1>🏥 Appointment Confirmation</h1></div>
              <div class="body">
                <p>Dear <strong>%s</strong>,</p>
                <p>Your appointment has been successfully booked. Please find your details below.</p>
                <div class="ticket">
                  <div style="font-size:13px;color:#555;margin-bottom:4px">YOUR TICKET NUMBER</div>
                  <h2>#%d</h2>
                </div>
                <div class="detail-row"><span class="detail-label">Doctor</span><span class="detail-value">Dr. %s</span></div>
                <div class="detail-row"><span class="detail-label">Specialization</span><span class="detail-value">%s</span></div>
                <div class="detail-row"><span class="detail-label">Date</span><span class="detail-value">%s</span></div>
                <div class="detail-row"><span class="detail-label">Time</span><span class="detail-value">%s – %s</span></div>
                <div class="detail-row"><span class="detail-label">Room</span><span class="detail-value">%s</span></div>
                <p style="margin-top:20px;color:#555;font-size:14px">
                  You will receive a reminder email the day before your appointment with a confirmation link.
                  <strong>Please confirm your attendance to secure your place in the main queue.</strong>
                </p>
              </div>
              <div class="footer">Hospital Management System &nbsp;|&nbsp; This is an automated email, please do not reply.</div>
            </div>
            </body></html>
            """.formatted(patientName, ticketNumber, doctorName, specialization,
                date, startTime, endTime, roomNumber);
    }

    private String buildReminderEmailBody(String patientName, int ticketNumber,
            String doctorName, String specialization,
            String date, String startTime, String roomNumber, String confirmLink) {
        return """
            <!DOCTYPE html>
            <html><head><meta charset="UTF-8">
            <style>
              body{font-family:Arial,sans-serif;background:#f4f6f9;margin:0;padding:0}
              .container{max-width:600px;margin:30px auto;background:#fff;border-radius:8px;overflow:hidden;box-shadow:0 2px 8px rgba(0,0,0,.1)}
              .header{background:#f9a825;color:#fff;padding:24px 32px}
              .header h1{margin:0;font-size:22px}
              .body{padding:32px}
              .ticket{background:#fff8e1;border-left:4px solid #f9a825;padding:16px 20px;border-radius:4px;margin:20px 0}
              .ticket h2{margin:0;color:#f57f17;font-size:28px}
              .detail-row{display:flex;padding:8px 0;border-bottom:1px solid #eee}
              .detail-label{width:160px;font-weight:600;color:#555}
              .detail-value{color:#333}
              .footer{background:#f4f6f9;padding:16px 32px;font-size:12px;color:#888;text-align:center}
              .btn{display:inline-block;margin-top:20px;padding:14px 32px;background:#1a73e8;color:#fff;text-decoration:none;border-radius:4px;font-weight:700;font-size:16px}
              .warning{background:#fff3e0;border:1px solid #ffb300;border-radius:4px;padding:12px 16px;margin:20px 0;color:#e65100;font-size:14px}
            </style></head><body>
            <div class="container">
              <div class="header"><h1>⏰ Appointment Reminder</h1></div>
              <div class="body">
                <p>Dear <strong>%s</strong>,</p>
                <p>This is a friendly reminder that you have an appointment <strong>tomorrow</strong>.</p>
                <div class="ticket">
                  <div style="font-size:13px;color:#777;margin-bottom:4px">YOUR TICKET NUMBER</div>
                  <h2>#%d</h2>
                </div>
                <div class="detail-row"><span class="detail-label">Doctor</span><span class="detail-value">Dr. %s</span></div>
                <div class="detail-row"><span class="detail-label">Specialization</span><span class="detail-value">%s</span></div>
                <div class="detail-row"><span class="detail-label">Date</span><span class="detail-value">%s</span></div>
                <div class="detail-row"><span class="detail-label">Time</span><span class="detail-value">%s</span></div>
                <div class="detail-row"><span class="detail-label">Room</span><span class="detail-value">%s</span></div>
                <div class="warning">
                  ⚠️ <strong>Action Required:</strong> Please confirm your attendance by clicking the button below.
                  Unconfirmed patients will be placed in the <em>waiting queue</em> and served after confirmed patients.
                </div>
                <div style="text-align:center">
                  <a href="%s" class="btn">✓ Confirm My Appointment</a>
                </div>
                <p style="margin-top:24px;font-size:13px;color:#888">
                  If you cannot attend, please cancel through the patient portal to free up your slot for others.
                </p>
              </div>
              <div class="footer">Hospital Management System &nbsp;|&nbsp; This is an automated email, please do not reply.</div>
            </div>
            </body></html>
            """.formatted(patientName, ticketNumber, doctorName, specialization,
                date, startTime, roomNumber, confirmLink);
    }

    private String buildDoctorApprovalEmailBody(String doctorName, String specialization, String loginUrl) {
        return """
            <!DOCTYPE html>
            <html><head><meta charset="UTF-8">
            <style>
              body{font-family:Arial,sans-serif;background:#f4f6f9;margin:0;padding:0}
              .container{max-width:600px;margin:30px auto;background:#fff;border-radius:8px;overflow:hidden;box-shadow:0 2px 8px rgba(0,0,0,.1)}
              .header{background:#34a853;color:#fff;padding:24px 32px}
              .header h1{margin:0;font-size:22px}
              .body{padding:32px}
              .success{background:#e8f5e9;border-left:4px solid #34a853;padding:16px 20px;border-radius:4px;margin:20px 0}
              .footer{background:#f4f6f9;padding:16px 32px;font-size:12px;color:#888;text-align:center}
              .btn{display:inline-block;margin-top:20px;padding:14px 32px;background:#34a853;color:#fff;text-decoration:none;border-radius:4px;font-weight:700;font-size:16px}
            </style></head><body>
            <div class="container">
              <div class="header"><h1>✅ Registration Approved</h1></div>
              <div class="body">
                <p>Dear <strong>Dr. %s</strong>,</p>
                <div class="success">
                  <strong>Congratulations!</strong> Your registration as a <em>%s</em> has been reviewed and approved by our administration team.
                </div>
                <p>You can now log in to the doctor portal to:</p>
                <ul>
                  <li>View and manage your sessions</li>
                  <li>Assign consultation rooms</li>
                  <li>Create prescriptions for patients</li>
                  <li>Monitor your live queue</li>
                </ul>
                <div style="text-align:center">
                  <a href="%s" class="btn">→ Log in to Doctor Portal</a>
                </div>
              </div>
              <div class="footer">Hospital Management System &nbsp;|&nbsp; This is an automated email, please do not reply.</div>
            </div>
            </body></html>
            """.formatted(doctorName, specialization, loginUrl);
    }

    private String buildDoctorRejectionEmailBody(String doctorName, String reason) {
        return """
            <!DOCTYPE html>
            <html><head><meta charset="UTF-8">
            <style>
              body{font-family:Arial,sans-serif;background:#f4f6f9;margin:0;padding:0}
              .container{max-width:600px;margin:30px auto;background:#fff;border-radius:8px;overflow:hidden;box-shadow:0 2px 8px rgba(0,0,0,.1)}
              .header{background:#ea4335;color:#fff;padding:24px 32px}
              .header h1{margin:0;font-size:22px}
              .body{padding:32px}
              .reason{background:#fce8e6;border-left:4px solid #ea4335;padding:16px 20px;border-radius:4px;margin:20px 0}
              .footer{background:#f4f6f9;padding:16px 32px;font-size:12px;color:#888;text-align:center}
            </style></head><body>
            <div class="container">
              <div class="header"><h1>Registration Update</h1></div>
              <div class="body">
                <p>Dear <strong>Dr. %s</strong>,</p>
                <p>Thank you for applying to join our hospital network. After careful review, we regret to inform you that your registration application has not been approved at this time.</p>
                <div class="reason"><strong>Reason:</strong><br>%s</div>
                <p>If you believe this decision was made in error, or if you would like to reapply with updated information, please contact our administration team.</p>
              </div>
              <div class="footer">Hospital Management System &nbsp;|&nbsp; This is an automated email, please do not reply.</div>
            </div>
            </body></html>
            """.formatted(doctorName, reason);
    }
}
