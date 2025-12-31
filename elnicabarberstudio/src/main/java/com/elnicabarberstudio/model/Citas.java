package com.elnicabarberstudio.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

/**
 * Citas (Appointments) entity - represents appointments in the barber shop.
 * Maps to 'citas' table in MySQL database.
 */
@Entity
@Table(name = "citas")
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Citas {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;

    @Column(name = "barbero_id", nullable = false)
    private Long barberoId;

    @Column(name = "paquete_id", nullable = false)
    private Long paqueteId;

    @Column(name = "dia")
    private String dia;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "hora", nullable = false)
    private LocalTime hora;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Relationships
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "cliente_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"horarios", "descansos", "citasComoBarbero", "citasComoCliente"})
    private User cliente;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "barbero_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"horarios", "descansos", "citasComoBarbero", "citasComoCliente"})
    private User barbero;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "paquete_id", insertable = false, updatable = false)
    private Paquetes paquete;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
