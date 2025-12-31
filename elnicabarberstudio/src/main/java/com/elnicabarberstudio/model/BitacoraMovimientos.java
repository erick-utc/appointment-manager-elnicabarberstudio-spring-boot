package com.elnicabarberstudio.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

/**
 * BitacoraMovimientos entity - represents user action logs (CRUD operations).
 * Maps to 'bitacora_movimientos' table in MySQL database.
 */
@Entity
@Table(name = "bitacora_movimientos")
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class BitacoraMovimientos {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "accion", nullable = false)
    private String accion; // e.g., "crear", "editar", "borrar", "ver"

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion; // Detailed description of the action

    @Column(name = "modelo")
    private String modelo; // Entity type (e.g., "Citas", "Paquetes", "User")

    @Column(name = "modelo_id")
    private Long modeloId; // ID of the affected entity

    @Column(name = "datos_anteriores", columnDefinition = "JSON")
    @JdbcTypeCode(SqlTypes.JSON)
    private String datosAnteriores; // Previous state (JSON)

    @Column(name = "datos_nuevos", columnDefinition = "JSON")
    @JdbcTypeCode(SqlTypes.JSON)
    private String datosNuevos; // New state (JSON)

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "user_agent", columnDefinition = "TEXT")
    private String userAgent;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Relationship
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"roles", "horarios", "descansos", "citasComoBarbero", "citasComoCliente"})
    private User user;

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
