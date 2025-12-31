package com.elnicabarberstudio.service;

import com.elnicabarberstudio.model.User;
import com.elnicabarberstudio.repository.UserRepository;
import com.elnicabarberstudio.security.SessionManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Service for user authentication.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuthenticationService {

    private final UserRepository userRepository;
    private final BitacoraService bitacoraService;
    private final SessionManager sessionManager;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * Authenticate user with email and password
     */
    public boolean login(String email, String password) {
        try {
            Optional<User> userOpt = userRepository.findByEmail(email);
            if (userOpt.isEmpty()) {
                log.warn("Login attempt for non-existent user: {}", email);
                return false;
            }

            User user = userOpt.get();

            // Check if user is enabled
            if (!user.isEnabled()) {
                log.warn("Login attempt for disabled user: {}", email);
                throw new RuntimeException("Usuario deshabilitado. Contacte al administrador.");
            }

            // Verify password
            if (passwordEncoder.matches(password, user.getPassword())) {
                // Load user relationships
                user.getRoles().size(); // Force lazy loading
                
                sessionManager.login(user);
                // bitacoraService.registrarAcceso(user, "login");
                log.info("User logged in successfully: {}", email);
                return true;
            } else {
                log.warn("Invalid password for user: {}", email);
                return false;
            }
        } catch (Exception e) {
            log.error("Error during login", e);
            throw new RuntimeException("Error al iniciar sesión: " + e.getMessage());
        }
    }

    /**
     * Logout current user
     */
    public void logout() {
        User user = sessionManager.getCurrentUser();
        if (user != null) {
            // bitacoraService.registrarAcceso(user, "logout");
            log.info("User logged out: {}", user.getEmail());
        }
        sessionManager.logout();
    }

    /**
     * Change user password
     */
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("Contraseña actual incorrecta");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        
        // bitacoraService.registrarMovimiento("cambiar contraseña", 
        //     "Usuario cambió su contraseña", "User", userId, null, null);
        
        log.info("Password changed for user: {}", user.getEmail());
    }

    /**
     * Reset user password (admin function)
     */
    public void resetPassword(Long userId, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        
        // bitacoraService.registrarMovimiento("resetear contraseña", 
        //     "Administrador reseteó la contraseña del usuario: " + user.getEmail(), 
        //     "User", userId, null, null);
        
        log.info("Password reset for user: {}", user.getEmail());
    }

    /**
     * Encode password (for user creation)
     */
    public String encodePassword(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    /**
     * Check if current user is authenticated
     */
    public boolean isAuthenticated() {
        return sessionManager.isAuthenticated();
    }

    /**
     * Get current authenticated user
     */
    public User getCurrentUser() {
        return sessionManager.getCurrentUser();
    }
}
