# 🚀 SETUP INSTRUCTIONS

## Prerequisites

Before running the application, ensure you have:

1. **Java 17 or higher**
   ```bash
   java -version
   ```

2. **Maven 3.6+**
   ```bash
   mvn -version
   ```

3. **MySQL 8.0+** running on Hostinger (or locally for development)

## Database Setup

### 1. Production Database (Hostinger)

Update `src/main/resources/application-production.properties` with your Hostinger credentials:

```properties
spring.datasource.url=jdbc:mysql://YOUR_HOSTINGER_HOST:3306/YOUR_DATABASE_NAME?useSSL=true&allowPublicKeyRetrieval=true
spring.datasource.username=YOUR_DATABASE_USER
spring.datasource.password=YOUR_DATABASE_PASSWORD
```

### 2. Development Database (Local)

Update `src/main/resources/application-development.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/elnicabarberstudio?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=your_password
```

### 3. Create Initial Data

The application expects the following tables to already exist (from your Laravel app):
- users
- roles
- permissions
- model_has_roles
- role_has_permissions
- paquetes
- citas
- horarios
- descansos
- bitacora_accesos
- bitacora_movimientos

**Important**: The app uses `spring.jpa.hibernate.ddl-auto=none` to prevent modifying existing tables.

## Email Configuration (Optional)

To enable email notifications, update `src/main/resources/application.properties`:

```properties
# Change to true when ready
spring.mail.enabled=true
spring.mail.username=your-brevo-email@example.com
spring.mail.password=your-brevo-smtp-key
```

Get Brevo SMTP credentials from: https://www.brevo.com/

## Building the Application

### 1. Clean and Build

```bash
cd /Users/eespinoz/Desktop/elnicabarberstudio
mvn clean package
```

### 2. Run Development Mode

```bash
mvn spring-boot:run -Dspring.profiles.active=development
```

### 3. Run Production Mode

```bash
mvn spring-boot:run -Dspring.profiles.active=production
```

## Creating Initial Admin User

Since the app requires authentication, you need at least one user in the database with admin role.

### Option 1: Use Existing Laravel User

If you have users from your Laravel app, they should work directly. The password encoder is compatible with Laravel's BCrypt.

### Option 2: Create User via MySQL

```sql
-- Create admin user
INSERT INTO users (name, email, password, nombre, primerApellido, correo, desabilitado, created_at, updated_at) 
VALUES (
    'Administrator',
    'admin@elnicabarberstudio.com',
    '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', -- password: "password"
    'Admin',
    'System',
    'admin@elnicabarberstudio.com',
    0,
    NOW(),
    NOW()
);

-- Get the user ID
SET @user_id = LAST_INSERT_ID();

-- Create admin role if not exists
INSERT IGNORE INTO roles (name, guard_name, created_at, updated_at) 
VALUES ('admin', 'web', NOW(), NOW());

-- Get role ID
SET @role_id = (SELECT id FROM roles WHERE name = 'admin' LIMIT 1);

-- Assign role to user
INSERT INTO model_has_roles (role_id, model_type, model_id) 
VALUES (@role_id, 'App\\Models\\User', @user_id);
```

Default credentials:
- Email: `admin@elnicabarberstudio.com`
- Password: `password`

**⚠️ IMPORTANT: Change this password immediately after first login!**

## Running the Application

### Development Mode (Local MySQL)

```bash
# Set active profile to development
export SPRING_PROFILES_ACTIVE=development

# Run application
mvn spring-boot:run
```

### Production Mode (Hostinger MySQL)

```bash
# Set active profile to production
export SPRING_PROFILES_ACTIVE=production

# Run application
mvn spring-boot:run
```

## Creating Executable JAR

To create a standalone JAR file:

```bash
mvn clean package

# The JAR will be in target/
java -jar target/elnicabarberstudio-1.0.0.jar --spring.profiles.active=production
```

## Troubleshooting

### Issue: "Cannot connect to database"

**Solution**: Verify database credentials and that MySQL server is running.

```bash
# Test MySQL connection
mysql -h YOUR_HOST -u YOUR_USER -p YOUR_DATABASE
```

### Issue: "Login failed - invalid credentials"

**Solution**: 
1. Verify user exists in database
2. Ensure password is BCrypt encoded
3. Check user is not disabled (`desabilitado = 0`)

### Issue: "JavaFX components not loading"

**Solution**: Ensure JavaFX dependencies are correctly configured in `pom.xml`. Maven should download them automatically.

### Issue: "Email not sending"

**Solution**: 
1. Verify `spring.mail.enabled=true`
2. Check Brevo credentials are correct
3. Look at logs for SMTP errors

## Project Structure

```
src/
├── main/
│   ├── java/com/elnicabarberstudio/
│   │   ├── model/              # Entity models (User, Citas, etc.)
│   │   ├── repository/         # Data access layer
│   │   ├── service/            # Business logic
│   │   ├── security/           # Authentication (SessionManager)
│   │   ├── ui/controller/      # JavaFX controllers
│   │   └── MainApplication.java
│   └── resources/
│       ├── fxml/               # JavaFX views
│       ├── css/                # Stylesheets
│       └── application*.properties
```

## Next Steps

After successful setup:

1. ✅ Login with admin credentials
2. ✅ Verify dashboard loads with statistics
3. ⏳ Create CRUD views for Citas (highest priority)
4. ⏳ Create CRUD views for Paquetes, Horarios, Descansos
5. ⏳ Create Calendar view for appointments
6. ⏳ Implement Reports module
7. ⏳ Test email notifications

## Development Roadmap

### Phase 1: Core CRUD (Weeks 1-3)
- [x] Entities, Repositories, Services
- [x] Authentication system
- [x] Login and Dashboard UI
- [ ] Citas CRUD views
- [ ] Paquetes CRUD views
- [ ] Usuarios CRUD views

### Phase 2: Scheduling (Weeks 4-5)
- [ ] Horarios CRUD views
- [ ] Descansos CRUD views
- [ ] Calendar component
- [ ] Time slot validation UI

### Phase 3: Admin & Reports (Weeks 6-8)
- [ ] Roles & Permissions UI
- [ ] Bitácora viewer
- [ ] PDF report generation
- [ ] Excel export
- [ ] Charts and statistics

### Phase 4: Polish (Weeks 9-10)
- [ ] Email notifications
- [ ] UI improvements
- [ ] User manual
- [ ] Testing & bug fixes

## Support

For issues or questions:
- Check logs in `logs/` directory
- Review `MIGRATION_GUIDE.md` for architecture details
- Check `MODEL_MAPPING.md` for Laravel↔Spring Boot mappings

---

**Last Updated**: 2024
**Version**: 1.0.0
