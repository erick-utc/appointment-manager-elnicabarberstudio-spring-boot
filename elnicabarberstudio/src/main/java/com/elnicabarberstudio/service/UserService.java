package com.elnicabarberstudio.service;

import com.elnicabarberstudio.model.User;
import com.elnicabarberstudio.repository.UserRepository;
import com.elnicabarberstudio.event.UserChangedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service layer for User business logic.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * Create a new user
     */
    public User createUser(User user) {
        log.info("Creating new user: {}", user.getEmail());
        User savedUser = userRepository.save(user);
        // Publish event for observers (e.g., dashboard refresh)
        eventPublisher.publishEvent(new UserChangedEvent(this, savedUser, UserChangedEvent.ChangeType.CREATED));
        return savedUser;
    }

    /**
     * Get user by ID
     */
    @Transactional(readOnly = true)
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    /**
     * Get user by email
     */
    @Transactional(readOnly = true)
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * Get user by correo (alternative email)
     */
    @Transactional(readOnly = true)
    public Optional<User> getUserByCorreo(String correo) {
        return userRepository.findByCorreo(correo);
    }

    /**
     * Get all users
     */
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Get all enabled users
     */
    @Transactional(readOnly = true)
    public List<User> getAllEnabledUsers() {
        return userRepository.findAllEnabled();
    }

    /**
     * Get all disabled users
     */
    @Transactional(readOnly = true)
    public List<User> getAllDisabledUsers() {
        return userRepository.findAllDisabled();
    }

    /**
     * Search users by name
     */
    @Transactional(readOnly = true)
    public List<User> searchUsersByName(String searchTerm) {
        return userRepository.searchByName(searchTerm);
    }

    /**
     * Search users by phone
     */
    @Transactional(readOnly = true)
    public List<User> searchUsersByPhone(String telefono) {
        return userRepository.findByTelefonoContaining(telefono);
    }

    /**
     * Get all barbers
     */
    @Transactional(readOnly = true)
    public List<User> getAllBarbers() {
        return userRepository.findAllBarbers();
    }

    /**
     * Get all clients
     */
    @Transactional(readOnly = true)
    public List<User> getAllClients() {
        return userRepository.findAllClients();
    }

    /**
     * Update an existing user
     */
    public User updateUser(Long id, User userDetails) {
        log.info("Updating user with ID: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        user.setName(userDetails.getName());
        user.setEmail(userDetails.getEmail());
        user.setNombre(userDetails.getNombre());
        user.setPrimerApellido(userDetails.getPrimerApellido());
        user.setSegundoApellido(userDetails.getSegundoApellido());
        user.setCorreo(userDetails.getCorreo());
        user.setTelefono(userDetails.getTelefono());
        user.setDesabilitado(userDetails.getDesabilitado());

        User updatedUser = userRepository.save(user);
        // Publish event for observers (e.g., dashboard refresh)
        eventPublisher.publishEvent(new UserChangedEvent(this, updatedUser, UserChangedEvent.ChangeType.UPDATED));
        return updatedUser;
    }

    /**
     * Enable a user
     */
    public User enableUser(Long id) {
        log.info("Enabling user with ID: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        user.setDesabilitado(false);
        return userRepository.save(user);
    }

    /**
     * Disable a user
     */
    public User disableUser(Long id) {
        log.info("Disabling user with ID: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        user.setDesabilitado(true);
        return userRepository.save(user);
    }

    /**
     * Delete a user
     */
    public void deleteUser(Long id) {
        log.info("Deleting user with ID: {}", id);
        // Get user before deleting for event publishing
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        userRepository.deleteById(id);
        // Publish event for observers (e.g., dashboard refresh)
        eventPublisher.publishEvent(new UserChangedEvent(this, user, UserChangedEvent.ChangeType.DELETED));
    }

    /**
     * Check if email exists
     */
    @Transactional(readOnly = true)
    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }
}
