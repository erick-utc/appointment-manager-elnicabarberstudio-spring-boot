package com.elnicabarberstudio.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

/**
 * User entity - represents users (clients and barbers) in the system.
 * Maps to 'users' table in MySQL database.
 */
@Entity
@Table(name = "users")
@Data
@ToString(exclude = {"roles", "horarios", "descansos", "citasComoBarbero", "citasComoCliente"})
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "email", unique = true)
    private String email;

    @Column(name = "email_verified_at")
    private LocalDateTime emailVerifiedAt;

    @Column(name = "password")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "primerApellido")
    private String primerApellido;

    @Column(name = "segundoApellido")
    private String segundoApellido;

    @Column(name = "correo")
    private String correo;

    @Column(name = "telefono")
    private String telefono;

    @Column(name = "desabilitado")
    private Boolean desabilitado = false;

    @Column(name = "remember_token")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String rememberToken;

    @Column(name = "current_team_id")
    private Long currentTeamId;

    @Column(name = "profile_photo_path")
    private String profilePhotoPath;

    @Column(name = "two_factor_secret")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String twoFactorSecret;

    @Column(name = "two_factor_recovery_codes", columnDefinition = "TEXT")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String twoFactorRecoveryCodes;

    @Column(name = "two_factor_confirmed_at")
    private LocalDateTime twoFactorConfirmedAt;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Relationships - Roles (Many-to-Many with Spatie Permission structure)
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "model_has_roles",
        joinColumns = @JoinColumn(name = "model_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    @JsonIgnoreProperties("users")
    private Set<Role> roles = new HashSet<>();

    // Relationships
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties("user")
    private List<Horarios> horarios;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties("user")
    private List<Descansos> descansos;

    @OneToMany(mappedBy = "barbero", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"barbero", "cliente", "paquete"})
    private List<Citas> citasComoBarbero;

    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"barbero", "cliente", "paquete"})
    private List<Citas> citasComoCliente;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (desabilitado == null) {
            desabilitado = false;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Helper method to get full name
    public String getFullName() {
        StringBuilder fullName = new StringBuilder();
        if (nombre != null) fullName.append(nombre);
        if (primerApellido != null) fullName.append(" ").append(primerApellido);
        if (segundoApellido != null) fullName.append(" ").append(segundoApellido);
        return fullName.toString().trim();
    }

    // Helper method to check if user is enabled
    public boolean isEnabled() {
        return desabilitado == null || !desabilitado;
    }

    // Helper methods for roles
    public void addRole(Role role) {
        roles.add(role);
        role.getUsers().add(this);
    }

    public void removeRole(Role role) {
        roles.remove(role);
        role.getUsers().remove(this);
    }

    public boolean hasRole(String roleName) {
        return roles.stream()
            .anyMatch(r -> r.getName().equals(roleName));
    }

    public boolean hasAnyRole(String... roleNames) {
        for (String roleName : roleNames) {
            if (hasRole(roleName)) return true;
        }
        return false;
    }

    public boolean hasPermission(String permissionName) {
        return roles.stream()
            .anyMatch(role -> role.hasPermission(permissionName));
    }
} 
