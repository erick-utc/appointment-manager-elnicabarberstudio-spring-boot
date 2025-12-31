package com.elnicabarberstudio.security;

import com.elnicabarberstudio.model.User;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Session manager for desktop application.
 * Manages the currently authenticated user and their session.
 */
@Component
public class SessionManager {

    @Getter
    private User currentUser;
    
    @Getter
    private LocalDateTime loginTime;

    /**
     * Login a user
     */
    public void login(User user) {
        this.currentUser = user;
        this.loginTime = LocalDateTime.now();
    }

    /**
     * Logout the current user
     */
    public void logout() {
        this.currentUser = null;
        this.loginTime = null;
    }

    /**
     * Check if a user is authenticated
     */
    public boolean isAuthenticated() {
        return currentUser != null;
    }

    /**
     * Check if current user has a specific role
     */
    public boolean hasRole(String roleName) {
        return currentUser != null && currentUser.hasRole(roleName);
    }

    /**
     * Check if current user has any of the specified roles
     */
    public boolean hasAnyRole(String... roleNames) {
        return currentUser != null && currentUser.hasAnyRole(roleNames);
    }

    /**
     * Check if current user has a specific permission
     */
    public boolean hasPermission(String permissionName) {
        return currentUser != null && currentUser.hasPermission(permissionName);
    }

    /**
     * Check if current user is admin
     */
    public boolean isAdmin() {
        return hasAnyRole("admin", "administrador");
    }

    /**
     * Check if current user is barbero
     */
    public boolean isBarbero() {
        return hasRole("barbero");
    }

    /**
     * Check if current user is cliente
     */
    public boolean isCliente() {
        return hasRole("cliente");
    }

    /**
     * Check if current user is recepcionista
     */
    public boolean isRecepcionista() {
        return hasRole("recepcionista");
    }

    /**
     * Get session duration in minutes
     */
    public long getSessionDurationMinutes() {
        if (loginTime == null) return 0;
        return java.time.Duration.between(loginTime, LocalDateTime.now()).toMinutes();
    }
}
