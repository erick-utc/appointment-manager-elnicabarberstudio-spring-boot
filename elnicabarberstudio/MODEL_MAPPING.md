# Laravel to Spring Boot Model Mapping

This document shows the exact mapping between your Laravel models and the new Spring Boot JPA entities.

## Model Comparison

### 1. User Model

| Laravel (PHP) | Spring Boot (Java) | Type | Notes |
|---------------|-------------------|------|-------|
| `id` | `id` | Long | Auto-increment primary key |
| `name` | `name` | String | User name |
| `email` | `email` | String | Unique email |
| `email_verified_at` | `emailVerifiedAt` | LocalDateTime | Email verification timestamp |
| `password` | `password` | String | Hashed password |
| `nombre` | `nombre` | String | First name (Spanish) |
| `primerApellido` | `primerApellido` | String | First surname |
| `segundoApellido` | `segundoApellido` | String | Second surname |
| `correo` | `correo` | String | Alternative email |
| `telefono` | `telefono` | String | Phone number |
| `desabilitado` | `desabilitado` | Boolean | Disabled flag |
| `remember_token` | `rememberToken` | String | Remember me token |
| `current_team_id` | `currentTeamId` | Long | Team ID (Jetstream) |
| `profile_photo_path` | `profilePhotoPath` | String | Profile photo path |
| `two_factor_secret` | `twoFactorSecret` | String | 2FA secret |
| `two_factor_recovery_codes` | `twoFactorRecoveryCodes` | String | 2FA recovery codes |
| `two_factor_confirmed_at` | `twoFactorConfirmedAt` | LocalDateTime | 2FA confirmation time |
| `created_at` | `createdAt` | LocalDateTime | Creation timestamp |
| `updated_at` | `updatedAt` | LocalDateTime | Update timestamp |

**Relationships:**
- `horarios()` → `horarios` (List<Horarios>)
- `descansos()` → `descansos` (List<Descansos>)
- `citasComoBarbero()` → `citasComoBarbero` (List<Citas>)
- `citasComoCliente()` → `citasComoCliente` (List<Citas>)

**Helper Methods:**
- `getFullName()` - Concatenates nombre, primerApellido, segundoApellido
- `isEnabled()` - Returns true if user is not disabled

---

### 2. Paquetes Model

| Laravel (PHP) | Spring Boot (Java) | Type | Notes |
|---------------|-------------------|------|-------|
| `id` | `id` | Long | Auto-increment primary key |
| `nombre` | `nombre` | String | Package name |
| `precio` | `precio` | BigDecimal | Price (decimal with 2 precision) |
| `descripcion` | `descripcion` | String | Description |
| `desactivado` | `desactivado` | Boolean | Deactivated flag |
| `created_at` | `createdAt` | LocalDateTime | Creation timestamp |
| `updated_at` | `updatedAt` | LocalDateTime | Update timestamp |

**Helper Methods:**
- Laravel: `getPrecioColonesAttribute()` (accessor)
- Spring Boot: `getPrecioColones()` (@Transient method)
- Both format price in Costa Rican colones (₡)

---

### 3. Horarios Model

| Laravel (PHP) | Spring Boot (Java) | Type | Notes |
|---------------|-------------------|------|-------|
| `id` | `id` | Long | Auto-increment primary key |
| `user_id` | `userId` | Long | Foreign key to users |
| `dias` | `dias` | List<String> | JSON array of days |
| `inicio` | `inicio` | LocalTime | Start time |
| `fin` | `fin` | LocalTime | End time |
| `created_at` | `createdAt` | LocalDateTime | Creation timestamp |
| `updated_at` | `updatedAt` | LocalDateTime | Update timestamp |

**Relationships:**
- `user()` → `user` (ManyToOne to User)

**Helper Methods:**
- Laravel: `getFormattedDaysAttribute()` (accessor)
- Spring Boot: `getFormattedDays()` (@Transient method)
- Both return comma-separated, capitalized list of days

**JSON Field Handling:**
- Laravel: Uses `TimeCast` for time fields, automatic JSON casting for `dias`
- Spring Boot: Uses `@JdbcTypeCode(SqlTypes.JSON)` for `dias` field

---

### 4. Descansos Model

| Laravel (PHP) | Spring Boot (Java) | Type | Notes |
|---------------|-------------------|------|-------|
| `id` | `id` | Long | Auto-increment primary key |
| `user_id` | `userId` | Long | Foreign key to users |
| `dias` | `dias` | List<String> | JSON array of days |
| `inicio` | `inicio` | LocalTime | Start time |
| `fin` | `fin` | LocalTime | End time |
| `created_at` | `createdAt` | LocalDateTime | Creation timestamp |
| `updated_at` | `updatedAt` | LocalDateTime | Update timestamp |

**Relationships:**
- `user()` → `user` (ManyToOne to User)

**Helper Methods:**
- Laravel: `getFormattedDaysAttribute()` (accessor)
- Spring Boot: `getFormattedDays()` (@Transient method)
- Both return comma-separated, capitalized list of days

**Note:** Identical structure to Horarios but represents break times instead of working hours

---

### 5. Citas Model

| Laravel (PHP) | Spring Boot (Java) | Type | Notes |
|---------------|-------------------|------|-------|
| `id` | `id` | Long | Auto-increment primary key |
| `cliente_id` | `clienteId` | Long | Foreign key to users (client) |
| `barbero_id` | `barberoId` | Long | Foreign key to users (barber) |
| `paquete_id` | `paqueteId` | Long | Foreign key to paquetes |
| `dia` | `dia` | String | Day of week |
| `fecha` | `fecha` | LocalDate | Appointment date |
| `hora` | `hora` | LocalTime | Appointment time |
| `created_at` | `createdAt` | LocalDateTime | Creation timestamp |
| `updated_at` | `updatedAt` | LocalDateTime | Update timestamp |

**Relationships:**
- `cliente()` → `cliente` (ManyToOne to User)
- `barbero()` → `barbero` (ManyToOne to User)
- `paquete()` → `paquete` (ManyToOne to Paquetes)

**Business Logic:**
- Spring Boot includes automatic time slot availability checking in `CitasService`
- Method: `isTimeSlotAvailable(barberoId, fecha, hora)`

---

## Key Differences & Considerations

### 1. **Naming Conventions**
- Laravel: `snake_case` for database columns
- Spring Boot: `camelCase` for Java properties, `@Column(name="snake_case")` for mapping

### 2. **Timestamps**
- Laravel: Uses `Carbon` (extends DateTime)
- Spring Boot: Uses `LocalDateTime`, `LocalDate`, `LocalTime` from `java.time`

### 3. **JSON Fields**
- Laravel: Uses custom `TimeCast` and automatic JSON casting
- Spring Boot: Uses `@JdbcTypeCode(SqlTypes.JSON)` with Hibernate 6+

### 4. **Relationships**
- Laravel: Uses Eloquent's magic methods (`hasMany`, `belongsTo`)
- Spring Boot: Uses JPA annotations (`@OneToMany`, `@ManyToOne`, `@JoinColumn`)

### 5. **Lazy Loading**
- Laravel: Lazy loads by default, use `with()` to eager load
- Spring Boot: Configured with `FetchType.LAZY` on relationships, `@JsonIgnoreProperties` to prevent recursion

### 6. **Soft Deletes**
- Laravel: Built-in with `SoftDeletes` trait
- Spring Boot: Not implemented (uses `desabilitado`/`desactivado` flags instead)

### 7. **Validation**
- Laravel: Uses Form Requests and validation rules
- Spring Boot: Use `@Valid`, `@NotNull`, `@Size`, etc. (Bean Validation)

---

## Database Configuration

Both applications connect to the same MySQL database:

```properties
# Spring Boot (application-production.properties)
spring.datasource.url=jdbc:mysql://your-hostinger-hostname:3306/your_database_name
spring.datasource.username=your_hostinger_username
spring.datasource.password=your_hostinger_password

# Important: ddl-auto set to "none" - will NOT modify existing tables
spring.jpa.hibernate.ddl-auto=none
```

---

## Service Layer Methods

Each entity has a full CRUD service with additional query methods matching Laravel's Eloquent capabilities:

### UserService
- `createUser`, `getUserById`, `getAllUsers`, `updateUser`, `deleteUser`
- `getUserByEmail`, `getUserByCorreo`
- `getAllEnabledUsers`, `getAllDisabledUsers`
- `searchUsersByName`, `searchUsersByPhone`
- `getAllBarbers`, `getAllClients`
- `enableUser`, `disableUser`

### PaquetesService
- `createPaquete`, `getPaqueteById`, `getAllPaquetes`, `updatePaquete`, `deletePaquete`
- `getAllActivePaquetes`, `getAllInactivePaquetes`
- `searchPaquetesByName`
- `getPaquetesByPriceRange`, `getPaquetesCheaperThan`, `getPaquetesMoreExpensiveThan`
- `activatePaquete`, `deactivatePaquete`

### HorariosService
- `createHorario`, `getHorarioById`, `getAllHorarios`, `updateHorario`, `deleteHorario`
- `getHorariosByUserId`, `getHorariosByUserIdOrderByInicio`
- `getHorariosByDay`, `getHorariosByUserIdAndDay`
- `getHorariosStartingAfter`, `getHorariosEndingBefore`, `getHorariosByTimeRange`
- `deleteHorariosByUserId`

### DescansosService
- `createDescanso`, `getDescansoById`, `getAllDescansos`, `updateDescanso`, `deleteDescanso`
- `getDescansosByUserId`, `getDescansosByUserIdOrderByInicio`
- `getDescansosByDay`, `getDescansosByUserIdAndDay`
- `getDescansosStartingAfter`, `getDescansosEndingBefore`, `getDescansosByTimeRange`
- `deleteDescansosByUserId`

### CitasService
- `createCita`, `getCitaById`, `getAllCitas`, `updateCita`, `deleteCita`
- `getCitasByClienteId`, `getCitasByBarberoId`, `getCitasByPaqueteId`
- `getCitasByFecha`, `getCitasByFechaRange`
- `getCitasByBarberoAndFecha`, `getCitasByClienteAndFechaRange`, `getCitasByBarberoAndFechaRange`
- `getTodaysCitas`, `getTodaysCitasByBarbero`
- `getUpcomingCitas`, `getPastCitas`
- `isTimeSlotAvailable` (validates no double-booking)
- `countCitasByBarbero`, `countCitasByCliente`

---

## Testing Queries

You can verify the models work correctly by using these example queries in your services:

```java
// Find all enabled barbers
List<User> barbers = userService.getAllBarbers();

// Get today's appointments
List<Citas> todaysCitas = citasService.getTodaysCitas();

// Find active packages ordered by price
List<Paquetes> packages = paquetesService.getActivePaquetesOrderByPriceAsc();

// Get a barber's schedule for Monday
List<Horarios> mondaySchedule = horariosService.getHorariosByUserIdAndDay(1L, "lunes");

// Check if time slot is available
boolean available = citasService.isTimeSlotAvailable(1L, LocalDate.now(), LocalTime.of(10, 0));
```

---

## Important Notes

1. **Database Schema**: The Spring Boot application expects your existing MySQL database structure. It will NOT create or modify tables.

2. **JSON Fields**: MySQL 5.7.8+ required for JSON column type support.

3. **Time Zones**: Configured to use UTC in connection string. Adjust if needed.

4. **Lazy Loading**: All relationships use `FetchType.LAZY` to prevent N+1 queries. Fetch relationships explicitly when needed.

5. **Circular References**: `@JsonIgnoreProperties` prevents infinite recursion when serializing related entities.

6. **Transaction Management**: All write operations are wrapped in `@Transactional` for data consistency.
