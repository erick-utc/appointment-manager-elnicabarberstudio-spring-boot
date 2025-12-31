package com.elnicabarberstudio.service;

import com.elnicabarberstudio.model.Citas;
import com.elnicabarberstudio.model.Paquetes;
import com.elnicabarberstudio.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;
import java.time.format.DateTimeFormatter;

/**
 * Service for sending emails.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:noreply@elnicabarberstudio.com}")
    private String fromEmail;

    @Value("${spring.mail.enabled:false}")
    private boolean mailEnabled;

    /**
     * Send appointment confirmation email
     */
    public void sendAppointmentConfirmation(Citas cita, User cliente, User barbero, Paquetes paquete) {
        if (!mailEnabled) {
            log.warn("Email service is disabled. Skipping appointment confirmation email.");
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(cliente.getEmail());
            helper.setSubject("Confirmación de Cita - El Nica Barber Studio");

            String content = buildAppointmentConfirmationEmail(cita, cliente, barbero, paquete);
            helper.setText(content, true);

            mailSender.send(message);
            log.info("Appointment confirmation email sent to: {}", cliente.getEmail());
        } catch (Exception e) {
            log.error("Error sending appointment confirmation email", e);
        }
    }

    /**
     * Send appointment reminder email
     */
    public void sendAppointmentReminder(Citas cita, User cliente, User barbero, Paquetes paquete) {
        if (!mailEnabled) {
            log.warn("Email service is disabled. Skipping appointment reminder email.");
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(cliente.getEmail());
            helper.setSubject("Recordatorio de Cita - El Nica Barber Studio");

            String content = buildAppointmentReminderEmail(cita, cliente, barbero, paquete);
            helper.setText(content, true);

            mailSender.send(message);
            log.info("Appointment reminder email sent to: {}", cliente.getEmail());
        } catch (Exception e) {
            log.error("Error sending appointment reminder email", e);
        }
    }

    /**
     * Send appointment cancellation email
     */
    public void sendAppointmentCancellation(Citas cita, User cliente, User barbero, Paquetes paquete) {
        if (!mailEnabled) {
            log.warn("Email service is disabled. Skipping appointment cancellation email.");
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(cliente.getEmail());
            helper.setSubject("Cancelación de Cita - El Nica Barber Studio");

            String content = buildAppointmentCancellationEmail(cita, cliente, barbero, paquete);
            helper.setText(content, true);

            mailSender.send(message);
            log.info("Appointment cancellation email sent to: {}", cliente.getEmail());
        } catch (Exception e) {
            log.error("Error sending appointment cancellation email", e);
        }
    }

    /**
     * Build appointment confirmation email HTML
     */
    private String buildAppointmentConfirmationEmail(Citas cita, User cliente, User barbero, Paquetes paquete) {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background-color: #2c3e50; color: white; padding: 20px; text-align: center; }
                    .content { background-color: #f4f4f4; padding: 20px; }
                    .details { background-color: white; padding: 20px; margin: 20px 0; border-radius: 5px; }
                    .detail-row { padding: 10px 0; border-bottom: 1px solid #eee; }
                    .label { font-weight: bold; color: #2c3e50; }
                    .footer { text-align: center; padding: 20px; color: #7f8c8d; font-size: 12px; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>El Nica Barber Studio</h1>
                        <p>Confirmación de Cita</p>
                    </div>
                    <div class="content">
                        <p>Hola <strong>%s</strong>,</p>
                        <p>Tu cita ha sido confirmada exitosamente. A continuación los detalles:</p>
                        <div class="details">
                            <div class="detail-row">
                                <span class="label">📅 Fecha:</span> %s
                            </div>
                            <div class="detail-row">
                                <span class="label">🕐 Hora:</span> %s
                            </div>
                            <div class="detail-row">
                                <span class="label">💈 Barbero:</span> %s
                            </div>
                            <div class="detail-row">
                                <span class="label">✂️ Servicio:</span> %s
                            </div>
                            <div class="detail-row">
                                <span class="label">💰 Precio:</span> %s
                            </div>
                        </div>
                        <p>¡Te esperamos en El Nica Barber Studio!</p>
                        <p><strong>Nota:</strong> Por favor llega 5 minutos antes de tu cita.</p>
                    </div>
                    <div class="footer">
                        <p>El Nica Barber Studio</p>
                        <p>Este es un correo automático, por favor no responder.</p>
                    </div>
                </div>
            </body>
            </html>
            """,
            cliente.getFullName(),
            cita.getFecha().format(dateFormatter),
            cita.getHora().format(timeFormatter),
            barbero.getFullName(),
            paquete.getNombre(),
            paquete.getPrecioColones()
        );
    }

    /**
     * Build appointment reminder email HTML
     */
    private String buildAppointmentReminderEmail(Citas cita, User cliente, User barbero, Paquetes paquete) {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background-color: #e74c3c; color: white; padding: 20px; text-align: center; }
                    .content { background-color: #f4f4f4; padding: 20px; }
                    .details { background-color: white; padding: 20px; margin: 20px 0; border-radius: 5px; }
                    .detail-row { padding: 10px 0; border-bottom: 1px solid #eee; }
                    .label { font-weight: bold; color: #e74c3c; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>⏰ Recordatorio de Cita</h1>
                    </div>
                    <div class="content">
                        <p>Hola <strong>%s</strong>,</p>
                        <p>Te recordamos que tienes una cita próxima:</p>
                        <div class="details">
                            <div class="detail-row">
                                <span class="label">📅 Fecha:</span> %s
                            </div>
                            <div class="detail-row">
                                <span class="label">🕐 Hora:</span> %s
                            </div>
                            <div class="detail-row">
                                <span class="label">💈 Barbero:</span> %s
                            </div>
                            <div class="detail-row">
                                <span class="label">✂️ Servicio:</span> %s
                            </div>
                        </div>
                        <p>¡Te esperamos!</p>
                    </div>
                </div>
            </body>
            </html>
            """,
            cliente.getFullName(),
            cita.getFecha().format(dateFormatter),
            cita.getHora().format(timeFormatter),
            barbero.getFullName(),
            paquete.getNombre()
        );
    }

    /**
     * Build appointment cancellation email HTML
     */
    private String buildAppointmentCancellationEmail(Citas cita, User cliente, User barbero, Paquetes paquete) {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background-color: #95a5a6; color: white; padding: 20px; text-align: center; }
                    .content { background-color: #f4f4f4; padding: 20px; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>Cancelación de Cita</h1>
                    </div>
                    <div class="content">
                        <p>Hola <strong>%s</strong>,</p>
                        <p>Tu cita del día <strong>%s</strong> a las <strong>%s</strong> ha sido cancelada.</p>
                        <p>Si deseas agendar una nueva cita, por favor contacta con nosotros.</p>
                        <p>Gracias por tu comprensión.</p>
                    </div>
                </div>
            </body>
            </html>
            """,
            cliente.getFullName(),
            cita.getFecha().format(dateFormatter),
            cita.getHora().format(timeFormatter)
        );
    }
}
