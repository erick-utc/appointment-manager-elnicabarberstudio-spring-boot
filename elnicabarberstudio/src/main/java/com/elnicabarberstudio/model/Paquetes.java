package com.elnicabarberstudio.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Paquetes (Packages/Services) entity - represents services offered by the barber shop.
 * Maps to 'paquetes' table in MySQL database.
 */
@Entity
@Table(name = "paquetes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Paquetes {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "precio", nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "desactivado")
    private Boolean desactivado = false;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (desactivado == null) {
            desactivado = false;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Helper method to format price in Costa Rican colones
    @Transient
    public String getPrecioColones() {
        if (precio == null) return "₡0.00";
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("es", "CR"));
        return formatter.format(precio);
    }

    // Helper method to check if package is active
    public boolean isActive() {
        return desactivado == null || !desactivado;
    }
}
