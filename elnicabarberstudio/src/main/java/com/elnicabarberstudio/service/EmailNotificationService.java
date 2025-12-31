package com.elnicabarberstudio.service;

import com.elnicabarberstudio.model.Citas;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

/**
 * Email notification service using Spring Mail
 */
@Service
@Slf4j
public class EmailNotificationService {
    
    @Autowired(required = false)
    private JavaMailSender mailSender;
    
    @Value("${notification.email.from:noreply@elnicabarberstudio.com}")
    private String fromEmail;
    
    @Value("${notification.email.from-name:El Nica Barber Studio}")
    private String fromName;
    
    @PostConstruct
    public void init() {
        log.info("EmailNotificationService initialized");
        log.info("Mail Sender configured: {}", mailSender != null);
        log.info("From Email: {}", fromEmail);
        log.info("From Name: {}", fromName);
    }
    
    public void sendCitaCreatedEmail(Citas cita) {
        log.info("=== Starting sendCitaCreatedEmail ===");
        log.info("Mail Sender configured: {}", mailSender != null);
        
        if (mailSender == null) {
            log.warn("Mail sender not configured. Email notifications disabled.");
            return;
        }
        
        // Check if required relationships are loaded
        if (cita.getCliente() == null || cita.getBarbero() == null || cita.getPaquete() == null) {
            log.warn("Cannot send email - missing relationships. Cliente: {}, Barbero: {}, Paquete: {}",
                    cita.getCliente() != null, cita.getBarbero() != null, cita.getPaquete() != null);
            return;
        }
        
        try {
            log.info("Cita details - Cliente ID: {}, Barbero ID: {}", 
                    cita.getClienteId(), cita.getBarberoId());
            log.info("Cita relaciones - Cliente: {}, Barbero: {}, Paquete: {}", 
                    cita.getCliente() != null, cita.getBarbero() != null, cita.getPaquete() != null);
            
            String clientEmail = cita.getCliente().getCorreo() != null ? 
                cita.getCliente().getCorreo() : cita.getCliente().getEmail();
            
            log.info("Client email (Correo): {}, (Email): {}, Final: {}", 
                    cita.getCliente().getCorreo(), cita.getCliente().getEmail(), clientEmail);
            
            if (clientEmail == null || clientEmail.isEmpty()) {
                log.warn("No email found for client: {}", cita.getCliente().getId());
            } else {
                String subject = "Confirmación de Cita - El Nica Barber Studio";
                String message = String.format(
                    "Estimado/a %s,\n\n" +
                    "Su cita ha sido confirmada exitosamente.\n\n" +
                    "Detalles:\n" +
                    "  Barbero: %s\n" +
                    "  Paquete: %s\n" +
                    "  Precio: ₡%s\n" +
                    "  Fecha: %s\n" +
                    "  Hora: %s\n\n" +
                    "¡Gracias por su confianza!\n\n" +
                    "El Nica Barber Studio",
                    cita.getCliente().getNombre(),
                    cita.getBarbero().getNombre(),
                    cita.getPaquete().getNombre(),
                    cita.getPaquete().getPrecio(),
                    cita.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    cita.getHora().format(DateTimeFormatter.ofPattern("HH:mm"))
                );
                
                log.info("Sending email to client: {}", clientEmail);
                sendEmail(clientEmail, subject, message);
                log.info("Cita created email sent to client: {}", clientEmail);
            }
            
            // Also send to barbero
            String barberoEmail = cita.getBarbero().getCorreo() != null ? 
                cita.getBarbero().getCorreo() : cita.getBarbero().getEmail();
            
            log.info("Barber email (Correo): {}, (Email): {}, Final: {}", 
                    cita.getBarbero().getCorreo(), cita.getBarbero().getEmail(), barberoEmail);
            
            if (barberoEmail == null || barberoEmail.isEmpty()) {
                log.warn("No email found for barber: {}", cita.getBarbero().getId());
            } else {
                String subject = "Nueva Cita Agendada - El Nica Barber Studio";
                String message = String.format(
                    "Estimado/a %s,\n\n" +
                    "Se ha agendado una nueva cita para usted.\n\n" +
                    "Detalles:\n" +
                    "  Cliente: %s\n" +
                    "  Paquete: %s\n" +
                    "  Precio: ₡%s\n" +
                    "  Fecha: %s\n" +
                    "  Hora: %s\n\n" +
                    "El Nica Barber Studio",
                    cita.getBarbero().getNombre(),
                    cita.getCliente().getNombre(),
                    cita.getPaquete().getNombre(),
                    cita.getPaquete().getPrecio(),
                    cita.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    cita.getHora().format(DateTimeFormatter.ofPattern("HH:mm"))
                );
                
                log.info("Sending email to barber: {}", barberoEmail);
                sendEmail(barberoEmail, subject, message);
                log.info("Cita created email sent to barber: {}", barberoEmail);
            }
            log.info("=== Finished sendCitaCreatedEmail successfully ===");
        } catch (Exception e) {
            log.error("Error sending cita created email", e);
            log.error("Exception type: {}", e.getClass().getName());
            log.error("Exception message: {}", e.getMessage());
        }
    }
    
    public void sendCitaUpdatedEmail(Citas cita) {
        if (mailSender == null) {
            log.warn("Mail sender not configured. Email notifications disabled.");
            return;
        }
        
        try {
            String clientEmail = cita.getCliente().getCorreo() != null ? 
                cita.getCliente().getCorreo() : cita.getCliente().getEmail();
            
            if (clientEmail == null || clientEmail.isEmpty()) {
                log.warn("No email found for client: {}", cita.getCliente().getId());
            } else {
                String subject = "Actualización de Cita - El Nica Barber Studio";
                String message = String.format(
                    "Estimado/a %s,\n\n" +
                    "Su cita ha sido actualizada.\n\n" +
                    "Nuevos detalles:\n" +
                    "  Barbero: %s\n" +
                    "  Paquete: %s\n" +
                    "  Precio: ₡%s\n" +
                    "  Fecha: %s\n" +
                    "  Hora: %s\n\n" +
                    "Por favor, confirme que estos cambios sean correctos.\n\n" +
                    "El Nica Barber Studio",
                    cita.getCliente().getNombre(),
                    cita.getBarbero().getNombre(),
                    cita.getPaquete().getNombre(),
                    cita.getPaquete().getPrecio(),
                    cita.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    cita.getHora().format(DateTimeFormatter.ofPattern("HH:mm"))
                );
                
                sendEmail(clientEmail, subject, message);
                log.info("Cita updated email sent to client: {}", clientEmail);
            }
            
            // Also send to barbero
            String barberoEmail = cita.getBarbero().getCorreo() != null ? 
                cita.getBarbero().getCorreo() : cita.getBarbero().getEmail();
            
            if (barberoEmail == null || barberoEmail.isEmpty()) {
                log.warn("No email found for barber: {}", cita.getBarbero().getId());
            } else {
                String subject = "Actualización de Cita - El Nica Barber Studio";
                String message = String.format(
                    "Estimado/a %s,\n\n" +
                    "La cita de %s ha sido actualizada.\n\n" +
                    "Nuevos detalles:\n" +
                    "  Cliente: %s\n" +
                    "  Paquete: %s\n" +
                    "  Precio: ₡%s\n" +
                    "  Fecha: %s\n" +
                    "  Hora: %s\n\n" +
                    "El Nica Barber Studio",
                    cita.getBarbero().getNombre(),
                    cita.getCliente().getNombre(),
                    cita.getCliente().getNombre(),
                    cita.getPaquete().getNombre(),
                    cita.getPaquete().getPrecio(),
                    cita.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    cita.getHora().format(DateTimeFormatter.ofPattern("HH:mm"))
                );
                
                sendEmail(barberoEmail, subject, message);
                log.info("Cita updated email sent to barber: {}", barberoEmail);
            }
        } catch (Exception e) {
            log.error("Error sending cita updated email", e);
        }
    }
    
    public void sendCitaDeletedEmail(Citas cita) {
        if (mailSender == null) {
            log.warn("Mail sender not configured. Email notifications disabled.");
            return;
        }
        
        try {
            String clientEmail = cita.getCliente().getCorreo() != null ? 
                cita.getCliente().getCorreo() : cita.getCliente().getEmail();
            
            if (clientEmail == null || clientEmail.isEmpty()) {
                log.warn("No email found for client: {}", cita.getCliente().getId());
            } else {
                String subject = "Cancelación de Cita - El Nica Barber Studio";
                String message = String.format(
                    "Estimado/a %s,\n\n" +
                    "Informamos que su cita ha sido cancelada.\n\n" +
                    "Cita cancelada:\n" +
                    "  Fecha: %s\n" +
                    "  Hora: %s\n" +
                    "  Barbero: %s\n\n" +
                    "Si desea agendar una nueva cita, por favor contáctenos.\n\n" +
                    "El Nica Barber Studio",
                    cita.getCliente().getNombre(),
                    cita.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    cita.getHora().format(DateTimeFormatter.ofPattern("HH:mm")),
                    cita.getBarbero().getNombre()
                );
                
                sendEmail(clientEmail, subject, message);
                log.info("Cita deleted email sent to client: {}", clientEmail);
            }
            
            // Also send to barbero
            String barberoEmail = cita.getBarbero().getCorreo() != null ? 
                cita.getBarbero().getCorreo() : cita.getBarbero().getEmail();
            
            if (barberoEmail == null || barberoEmail.isEmpty()) {
                log.warn("No email found for barber: {}", cita.getBarbero().getId());
            } else {
                String subject = "Cancelación de Cita - El Nica Barber Studio";
                String message = String.format(
                    "Estimado/a %s,\n\n" +
                    "Se ha cancelado la siguiente cita:\n\n" +
                    "Cita cancelada:\n" +
                    "  Cliente: %s\n" +
                    "  Fecha: %s\n" +
                    "  Hora: %s\n" +
                    "  Paquete: %s\n\n" +
                    "El Nica Barber Studio",
                    cita.getBarbero().getNombre(),
                    cita.getCliente().getNombre(),
                    cita.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    cita.getHora().format(DateTimeFormatter.ofPattern("HH:mm")),
                    cita.getPaquete().getNombre()
                );
                
                sendEmail(barberoEmail, subject, message);
                log.info("Cita deleted email sent to barber: {}", barberoEmail);
            }
        } catch (Exception e) {
            log.error("Error sending cita deleted email", e);
        }
    }
    
    public void sendCitaReminderEmail(Citas cita) {
        if (mailSender == null) {
            log.warn("Mail sender not configured. Email notifications disabled.");
            return;
        }
        
        try {
            String clientEmail = cita.getCliente().getCorreo() != null ? 
                cita.getCliente().getCorreo() : cita.getCliente().getEmail();
            
            if (clientEmail == null || clientEmail.isEmpty()) {
                log.warn("No email found for client: {}", cita.getCliente().getId());
                return;
            }
            
            String subject = "Recordatorio de Cita - El Nica Barber Studio";
            String message = String.format(
                "Estimado/a %s,\n\n" +
                "Le recordamos que tiene una cita en 30 minutos.\n\n" +
                "Detalles de la cita:\n" +
                "  Barbero: %s\n" +
                "  Paquete: %s\n" +
                "  Hora: %s\n\n" +
                "¡No olvide llegar a tiempo!\n\n" +
                "El Nica Barber Studio",
                cita.getCliente().getNombre(),
                cita.getBarbero().getNombre(),
                cita.getPaquete().getNombre(),
                cita.getHora().format(DateTimeFormatter.ofPattern("HH:mm"))
            );
            
            sendEmail(clientEmail, subject, message);
            log.info("Cita reminder email sent to: {}", clientEmail);
        } catch (Exception e) {
            log.error("Error sending cita reminder email", e);
        }
    }
    
    private void sendEmail(String to, String subject, String text) {
        if (mailSender == null) {
            log.warn("Mail sender not configured. Email notification will not be sent to: {}", to);
            return;
        }
        
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);
            
            mailSender.send(message);
            log.info("Email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Error sending email to {}: {}", to, e.getMessage(), e);
        }
    }
}
