# Spring Boot Desktop App - Quick Start Implementation Guide

## ✅ What's Already Done

### 1. Entity Models (Complete)
- ✅ User with roles and permissions
- ✅ Paquetes (service packages)
- ✅ Citas (appointments)
- ✅ Horarios (schedules)
- ✅ Descansos (breaks)
- ✅ Role and Permission
- ✅ BitacoraAccesos (access logs)
- ✅ BitacoraMovimientos (action logs)

### 2. Repositories (Complete for main entities)
- ✅ UserRepository
- ✅ PaquetesRepository
- ✅ CitasRepository
- ✅ HorariosRepository
- ✅ DescansosRepository

### 3. Services (Complete for main entities)
- ✅ UserService
- ✅ PaquetesService
- ✅ CitasService
- ✅ HorariosService
- ✅ DescansosService

### 4. Configuration
- ✅ pom.xml with all dependencies
- ✅ Database configuration
- ✅ Application properties (dev and production)

## 🚀 Next Steps to Complete the Application

### Step 1: Create Remaining Repositories (15 minutes)

Create these files in `src/main/java/com/elnicabarberstudio/repository/`:

**RoleRepository.java:**
```java
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String name);
    boolean existsByName(String name);
}
```

**PermissionRepository.java:**
```java
@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {
    Optional<Permission> findByName(String name);
    List<Permission> findByNameIn(List<String> names);
}
```

**BitacoraAccesosRepository.java:**
```java
@Repository
public interface BitacoraAccesosRepository extends JpaRepository<BitacoraAccesos, Long> {
    List<BitacoraAccesos> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<BitacoraAccesos> findByAccion(String accion);
    @Query("SELECT b FROM BitacoraAccesos b WHERE b.createdAt BETWEEN :start AND :end ORDER BY b.createdAt DESC")
    List<BitacoraAccesos> findByDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
```

**BitacoraMovimientosRepository.java:**
```java
@Repository
public interface BitacoraMovimientosRepository extends JpaRepository<BitacoraMovimientos, Long> {
    List<BitacoraMovimientos> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<BitacoraMovimientos> findByModelo(String modelo);
    List<BitacoraMovimientos> findByModeloAndModeloId(String modelo, Long modeloId);
    @Query("SELECT b FROM BitacoraMovimientos b WHERE b.createdAt BETWEEN :start AND :end ORDER BY b.createdAt DESC")
    List<BitacoraMovimientos> findByDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
```

### Step 2: Create Authentication Service (30 minutes)

Create `src/main/java/com/elnicabarberstudio/security/SessionManager.java`:
```java
@Component
public class SessionManager {
    private User currentUser;
    private LocalDateTime loginTime;
    
    public void login(User user) {
        this.currentUser = user;
        this.loginTime = LocalDateTime.now();
    }
    
    public void logout() {
        this.currentUser = null;
        this.loginTime = null;
    }
    
    public User getCurrentUser() { return currentUser; }
    public boolean isAuthenticated() { return currentUser != null; }
    public boolean hasRole(String roleName) { 
        return currentUser != null && currentUser.hasRole(roleName);
    }
    public boolean hasPermission(String permission) {
        return currentUser != null && currentUser.hasPermission(permission);
    }
}
```

Create `src/main/java/com/elnicabarberstudio/service/AuthenticationService.java`:
```java
@Service
@RequiredArgsConstructor
public class AuthenticationService {
    private final UserRepository userRepository;
    private final BitacoraAccesosRepository bitacoraAccesosRepository;
    private final SessionManager sessionManager;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    public boolean login(String email, String password) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            return false;
        }
        
        User user = userOpt.get();
        if (!user.isEnabled()) {
            throw new RuntimeException("Usuario deshabilitado");
        }
        
        if (passwordEncoder.matches(password, user.getPassword())) {
            sessionManager.login(user);
            registrarAcceso(user, "login");
            return true;
        }
        return false;
    }
    
    public void logout() {
        User user = sessionManager.getCurrentUser();
        if (user != null) {
            registrarAcceso(user, "logout");
        }
        sessionManager.logout();
    }
    
    private void registrarAcceso(User user, String accion) {
        BitacoraAccesos log = new BitacoraAccesos();
        log.setUserId(user.getId());
        log.setAccion(accion);
        log.setIpAddress("localhost"); // Desktop app
        log.setUserAgent("Desktop App");
        bitacoraAccesosRepository.save(log);
    }
}
```

### Step 3: Create Bitacora Service (20 minutes)

Create `src/main/java/com/elnicabarberstudio/service/BitacoraService.java`:
```java
@Service
@RequiredArgsConstructor
public class BitacoraService {
    private final BitacoraMovimientosRepository bitacoraMovimientosRepository;
    private final SessionManager sessionManager;
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    public void registrarMovimiento(String accion, String descripcion, String modelo, Long modeloId, Object datosAnteriores, Object datosNuevos) {
        User currentUser = sessionManager.getCurrentUser();
        if (currentUser == null) return;
        
        BitacoraMovimientos log = new BitacoraMovimientos();
        log.setUserId(currentUser.getId());
        log.setAccion(accion);
        log.setDescripcion(descripcion);
        log.setModelo(modelo);
        log.setModeloId(modeloId);
        log.setIpAddress("localhost");
        log.setUserAgent("Desktop App");
        
        try {
            if (datosAnteriores != null) {
                log.setDatosAnteriores(objectMapper.writeValueAsString(datosAnteriores));
            }
            if (datosNuevos != null) {
                log.setDatosNuevos(objectMapper.writeValueAsString(datosNuevos));
            }
        } catch (Exception e) {
            // Log error
        }
        
        bitacoraMovimientosRepository.save(log);
    }
    
    public List<BitacoraMovimientos> getMovimientosByDateRange(LocalDateTime start, LocalDateTime end) {
        return bitacoraMovimientosRepository.findByDateRange(start, end);
    }
    
    public List<BitacoraAccesos> getAccesosByDateRange(LocalDateTime start, LocalDateTime end) {
        return bitacoraAccesosRepository.findByDateRange(start, end);
    }
}
```

### Step 4: Create Email Service (20 minutes)

Create `src/main/java/com/elnicabarberstudio/service/EmailService.java`:
```java
@Service
@RequiredArgsConstructor
public class EmailService {
    private final JavaMailSender mailSender;
    
    @Value("${spring.mail.username}")
    private String fromEmail;
    
    public void sendAppointmentConfirmation(Citas cita, User cliente, User barbero, Paquetes paquete) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(cliente.getEmail());
            helper.setSubject("Confirmación de Cita - El Nica Barber Studio");
            
            String content = buildAppointmentEmail(cita, cliente, barbero, paquete);
            helper.setText(content, true);
            
            mailSender.send(message);
        } catch (Exception e) {
            // Log error
        }
    }
    
    private String buildAppointmentEmail(Citas cita, User cliente, User barbero, Paquetes paquete) {
        return String.format("""
            <html>
            <body>
                <h2>Confirmación de Cita</h2>
                <p>Hola %s,</p>
                <p>Tu cita ha sido confirmada con los siguientes detalles:</p>
                <ul>
                    <li><strong>Fecha:</strong> %s</li>
                    <li><strong>Hora:</strong> %s</li>
                    <li><strong>Barbero:</strong> %s</li>
                    <li><strong>Servicio:</strong> %s</li>
                    <li><strong>Precio:</strong> %s</li>
                </ul>
                <p>¡Te esperamos!</p>
                <p>El Nica Barber Studio</p>
            </body>
            </html>
            """, 
            cliente.getFullName(),
            cita.getFecha(),
            cita.getHora(),
            barbero.getFullName(),
            paquete.getNombre(),
            paquete.getPrecioColones()
        );
    }
}
```

### Step 5: Create Login Screen (45 minutes)

Create `src/main/resources/fxml/login.fxml`:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<?import javafx.geometry.Insets?>
<?import javafx.scene.control.*?>
<?import javafx.scene.layout.*?>
<?import javafx.scene.text.Text?>

<VBox xmlns="http://javafx.com/javafx/21" xmlns:fx="http://javafx.com/fxml/1"
      fx:controller="com.elnicabarberstudio.ui.controller.LoginController"
      alignment="CENTER" spacing="20" style="-fx-background-color: #2c3e50;">
    
    <padding><Insets top="50" right="50" bottom="50" left="50"/></padding>
    
    <VBox alignment="CENTER" spacing="30" style="-fx-background-color: white; -fx-padding: 40; -fx-background-radius: 10;">
        <Text text="El Nica Barber Studio" style="-fx-font-size: 28px; -fx-font-weight: bold; -fx-fill: #2c3e50;"/>
        <Text text="Sistema de Gestión de Citas" style="-fx-font-size: 14px; -fx-fill: #7f8c8d;"/>
        
        <VBox spacing="15" VBox.vgrow="ALWAYS">
            <Label text="Correo Electrónico" style="-fx-font-weight: bold;"/>
            <TextField fx:id="emailField" promptText="correo@ejemplo.com" 
                      style="-fx-pref-width: 300px; -fx-pref-height: 40px;"/>
            
            <Label text="Contraseña" style="-fx-font-weight: bold;"/>
            <PasswordField fx:id="passwordField" promptText="••••••••"
                          style="-fx-pref-width: 300px; -fx-pref-height: 40px;"/>
            
            <Label fx:id="errorLabel" textFill="red" style="-fx-font-size: 12px;" visible="false"/>
            
            <Button fx:id="loginButton" text="Iniciar Sesión" onAction="#handleLogin"
                   style="-fx-background-color: #3498db; -fx-text-fill: white; -fx-pref-width: 300px; -fx-pref-height: 45px; -fx-font-size: 16px; -fx-font-weight: bold;"/>
        </VBox>
    </VBox>
</VBox>
```

Create `src/main/java/com/elnicabarberstudio/ui/controller/LoginController.java`:
```java
@Component
public class LoginController {
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Button loginButton;
    
    @Autowired
    private AuthenticationService authService;
    
    @FXML
    public void handleLogin() {
        String email = emailField.getText();
        String password = passwordField.getText();
        
        if (email.isEmpty() || password.isEmpty()) {
            showError("Por favor ingrese correo y contraseña");
            return;
        }
        
        try {
            if (authService.login(email, password)) {
                // Load main dashboard
                loadDashboard();
            } else {
                showError("Correo o contraseña incorrectos");
            }
        } catch (Exception e) {
            showError("Error: " + e.getMessage());
        }
    }
    
    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
    
    private void loadDashboard() {
        try {
            // Load dashboard FXML
            // Navigate to main application
        } catch (Exception e) {
            showError("Error al cargar la aplicación");
        }
    }
}
```

## 📊 Complete Application Structure Summary

```
Created:  ✅ 8/8 Entity Models
Created:  ✅ 5/5 Main Repositories  
Created:  ✅ 5/5 Main Services
Pending:  ⏳ 4 Additional Repositories
Pending:  ⏳ Authentication System
Pending:  ⏳ Email Service
Pending:  ⏳ Login UI
Pending:  ⏳ Main Dashboard UI
Pending:  ⏳ CRUD UIs (Citas, Paquetes, etc.)
Pending:  ⏳ Calendar Views
Pending:  ⏳ Reports Module
```

## 🎯 Recommended Implementation Order

1. ✅ **Models & Repositories** (DONE)
2. ⏳ **Authentication** (Next - 1 hour)
3. ⏳ **Main UI Framework** (2-3 hours)
4. ⏳ **Citas Module** (4-6 hours)
5. ⏳ **Other CRUD Modules** (6-8 hours)
6. ⏳ **Calendar Views** (3-4 hours)
7. ⏳ **Reports** (4-6 hours)

**Total Estimated Time: 20-28 hours of development**

## 🚧 What You Need To Decide

1. **Do you want me to create all the remaining code files?**
   - I can generate all controllers, services, and UI files
   - Or provide templates for you to customize

2. **Priority features?**
   - Start with appointments (Citas)?
   - Start with user management?
   - Focus on reports?

3. **Email configuration?**
   - Provide your Brevo/SMTP credentials for email service

Let me know how you'd like to proceed, and I'll create the remaining implementation files!
