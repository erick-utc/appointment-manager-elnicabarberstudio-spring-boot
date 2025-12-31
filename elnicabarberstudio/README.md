# 💈 El Nica Barber Studio - Appointment Manager

A cross-platform desktop application built with Spring Boot and JavaFX for managing barber shop appointments.

## 🚀 Quick Start

1. **Setup Database**: Update credentials in `application-production.properties` or `application-development.properties`
2. **Build**: `mvn clean package`
3. **Run**: `mvn spring-boot:run -Dspring.profiles.active=development`
4. **Login**: Use credentials from your existing Laravel users (email/password)

📖 **See [SETUP.md](SETUP.md) for detailed setup instructions**

## ✨ Current Status

### ✅ Completed
- All 8 entity models (User, Citas, Paquetes, Horarios, Descansos, Role, Permission, Bitacora)
- All 9 repositories with custom queries
- All 8 services with complete business logic
- Authentication system (SessionManager, AuthenticationService)
- Email service with HTML templates
- Login UI with professional styling
- Dashboard UI with navigation and statistics
- Spring Boot + JavaFX integration

### ⏳ In Development
- CRUD views for entities (Citas, Paquetes, Horarios, Descansos, Usuarios)
- Calendar component for appointment scheduling
- Reports module (PDF/Excel export)
- Email notification integration with Brevo

## 📦 Tech Stack

- **Backend**: Spring Boot 3.2.1, Spring Data JPA, Spring Security, Spring Mail
- **Frontend**: JavaFX 21, ControlsFX 11.1.2, JFoenix 9.0.10
- **Database**: MySQL 8.0+ (connects to existing Hostinger database)
- **PDF/Reports**: iText7 7.2.5, Apache POI 5.2.3
- **Other**: BCrypt (password encryption), Jackson (JSON), Lombok

## Project Structure

```
elnicabarberstudio/
├── src/
│   ├── main/
│   │   ├── java/com/elnicabarberstudio/
│   │   │   ├── AppointmentManagerApplication.java    # Main Spring Boot application
│   │   │   ├── config/
│   │   │   │   └── DatabaseConfig.java               # Database configuration
│   │   │   ├── model/
│   │   │   │   └── Appointment.java                  # Entity classes (add your models here)
│   │   │   ├── repository/
│   │   │   │   └── AppointmentRepository.java        # JPA repositories
│   │   │   ├── service/
│   │   │   │   └── AppointmentService.java           # Business logic layer
│   │   │   └── ui/
│   │   │       ├── JavaFXApplication.java            # JavaFX integration
│   │   │       └── controller/
│   │   │           └── MainViewController.java       # UI controllers
│   │   └── resources/
│   │       ├── application.properties                # Main configuration
│   │       ├── application-development.properties    # Local dev config
│   │       ├── application-production.properties     # Hostinger production config
│   │       └── fxml/
│   │           └── main-view.fxml                    # UI layouts
│   └── test/
│       └── java/                                     # Test classes
└── pom.xml                                           # Maven dependencies
```

## Technologies

- **Java 17**
- **Spring Boot 3.2.1** - Backend framework
- **Spring Data JPA** - Database access
- **MySQL** - Database (Hostinger)
- **JavaFX 21** - Desktop UI
- **HikariCP** - Connection pooling
- **Lombok** - Reduce boilerplate code
- **Maven** - Build tool

## Setup Instructions

### Prerequisites

1. **JDK 17 or higher** installed
2. **Maven 3.6+** installed
3. **MySQL database** (local for development, Hostinger for production)

### Configuration

#### 1. Local Development Database

Edit `src/main/resources/application-development.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/your_local_db
spring.datasource.username=your_local_username
spring.datasource.password=your_local_password
```

#### 2. Hostinger Production Database

Edit `src/main/resources/application-production.properties`:

```properties
spring.datasource.url=jdbc:mysql://your-hostinger-hostname:3306/your_database_name?useSSL=true&serverTimezone=UTC
spring.datasource.username=your_hostinger_username
spring.datasource.password=your_hostinger_password
```

**Finding Hostinger Database Credentials:**
1. Log into your Hostinger control panel
2. Go to "Databases" → "MySQL Databases"
3. Find your database and note:
   - Hostname (e.g., mysql1234.hostinger.com)
   - Database name
   - Username
   - Password (create a new user if needed)

### Running the Application

#### Development Mode (Local Database)

```bash
# Compile the project
mvn clean compile

# Run with development profile
mvn spring-boot:run -Dspring-boot.run.profiles=development
```

#### Production Mode (Hostinger Database)

```bash
# Build the application
mvn clean package

# Run with production profile
java -jar target/appointment-manager-1.0.0.jar --spring.profiles.active=production
```

### Building Executable

To create a standalone executable:

```bash
mvn clean package
```

The JAR file will be in `target/appointment-manager-1.0.0.jar`

## Models Structure

All Laravel models have been converted to Spring Boot JPA entities:

### 1. **User** (`users` table)
- Full user management with authentication fields
- Relationships: `horarios`, `descansos`, `citasComoBarbero`, `citasComoCliente`
- Fields: name, email, nombre, primerApellido, segundoApellido, correo, telefono, desabilitado

### 2. **Paquetes** (`paquetes` table)
- Service packages offered by the barber shop
- Fields: nombre, precio (BigDecimal), descripcion, desactivado
- Helper method: `getPrecioColones()` for Costa Rican currency formatting

### 3. **Horarios** (`horarios` table)
- Working schedules for barbers
- JSON field: `dias` (array of days)
- Time fields: `inicio`, `fin`
- Relationship: belongs to User

### 4. **Descansos** (`descansos` table)
- Break times for barbers
- JSON field: `dias` (array of days)
- Time fields: `inicio`, `fin`
- Relationship: belongs to User

### 5. **Citas** (`citas` table)
- Appointment bookings
- Relationships: cliente (User), barbero (User), paquete (Paquetes)
- Fields: dia, fecha (LocalDate), hora (LocalTime)
- Business logic: automatic time slot availability checking

## Important Notes

- **Database Schema**: The application expects the database to already exist with tables created
- **DDL Auto**: Set to `none` - will NOT create/modify tables automatically
- **Connection Pooling**: HikariCP configured for optimal performance
- **Profiles**: Use `development` for local testing, `production` for deployment
- **Security**: NEVER commit database credentials to version control

## Next Steps

1. ✅ Project structure created
2. ✅ Database configuration ready for Hostinger
3. ✅ All Laravel models converted to Spring Boot JPA entities
4. ✅ Repository and Service layers implemented
5. ⏳ Update Hostinger database credentials in `application-production.properties`
6. ⏳ Customize JavaFX UI to work with the new models
7. ⏳ Add authentication/authorization
8. ⏳ Test database connectivity

## Troubleshooting

### Cannot Connect to Database
- Verify Hostinger credentials are correct
- Check if your IP is whitelisted in Hostinger MySQL settings
- Ensure firewall allows MySQL port (3306)

### Application Won't Start
- Verify Java 17+ is installed: `java -version`
- Check Maven is installed: `mvn -version`
- Review logs for specific errors

## License

Private project for El Nica Barber Studio
