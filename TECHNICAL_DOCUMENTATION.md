# AuthService - Complete Technical Documentation

## Table of Contents
1. [Project Overview](#project-overview)
2. [Architecture & Framework](#architecture--framework)
3. [Dependencies & Libraries](#dependencies--libraries)
4. [Spring Annotations Explained](#spring-annotations-explained)
5. [Dependency Injection Patterns](#dependency-injection-patterns)
6. [Database Configuration & Entity Relationships](#database-configuration--entity-relationships)
7. [JWT Implementation & Security Flow](#jwt-implementation--security-flow)
8. [API Endpoints & Controllers](#api-endpoints--controllers)
9. [Authentication & Authorization](#authentication--authorization)
10. [Project Structure](#project-structure)

---

## Project Overview

This is a **Spring Boot 3.5.5 Authentication Service** that provides:
- User registration and login functionality
- JWT token generation and validation
- Refresh token mechanism for session management
- Secure authentication using BCrypt password encoding
- RESTful API endpoints for authentication operations

**Main Class**: `org.example.App:72` - Standard Spring Boot application entry point

---

## Architecture & Framework

### Core Framework Components
- **Spring Boot 3.5.5**: Main application framework
- **Spring Security 6.x**: Security and authentication
- **Spring Data JPA**: Database operations and ORM
- **Spring Web MVC**: RESTful web services
- **Java 21**: Programming language with modern features

### Application Structure
```
AuthService/
├── entities/           # JPA entities (database models)
├── controllers/        # REST API endpoints
├── services/           # Business logic layer
├── repositories/       # Data access layer
├── auth/              # Security configuration
├── request/           # Request DTOs
├── response/          # Response DTOs
└── utils/             # Utility classes
```

---

## Dependencies & Libraries

### Spring Boot Starters (`build.gradle:36-40`)
- **spring-boot-starter-web**: Enables web applications, REST APIs, embedded Tomcat
- **spring-boot-starter-actuator**: Production monitoring and management endpoints
- **spring-boot-starter-data-jpa**: JPA, Hibernate, database operations
- **spring-boot-starter-oauth2-resource-server**: OAuth2 resource server capabilities
- **spring-boot-starter-security**: Authentication, authorization, security filters

### Database & Persistence (`build.gradle:48`)
- **mysql-connector-j:9.4.0**: MySQL database driver (updated artifact ID)

### JWT Token Handling (`build.gradle:49-51`)
- **jjwt-api:0.13.0**: JWT API interfaces
- **jjwt-impl:0.13.0**: JWT implementation
- **jjwt-jackson:0.13.0**: JSON processing for JWT

### Utility Libraries
- **modelmapper:3.2.4** (`build.gradle:47`): Object mapping between DTOs and entities
- **lombok:1.18.38** (`build.gradle:54-56`): Reduces boilerplate code with annotations

### Development Tools
- **spring-boot-starter-test** (`build.gradle:59`): Testing framework including JUnit

---

## Spring Annotations Explained

### Class-Level Annotations

#### `@SpringBootApplication` (`App.java:9`)
- **Combines**: `@Configuration`, `@EnableAutoConfiguration`, `@ComponentScan`
- **Purpose**: Marks main application class, enables auto-configuration

#### `@Entity` (UserInfo.java:12, RefreshToken.java:13)
- **Purpose**: Marks class as JPA entity (database table)
- **Effect**: Hibernate will create/manage corresponding database table

#### `@RestController` (AuthController.java:18, TokenController.java:19)
- **Combines**: `@Controller` + `@ResponseBody`
- **Purpose**: Handles HTTP requests, returns JSON responses automatically

#### `@Service` (JwtService.java:17, RefreshTokenService.java:15)
- **Purpose**: Marks business logic layer components
- **Effect**: Spring manages lifecycle, enables dependency injection

#### `@Component` (UserDetailsServiceImpl.java:20, JwtAuthFilter.java:21)
- **Purpose**: Generic Spring-managed component
- **Effect**: Registered in application context for dependency injection

#### `@Repository` (UserRepository.java:8)
- **Purpose**: Marks data access layer
- **Effect**: Exception translation, database operations

#### `@Configuration` (SecurityConfig.java:25, UserConfig.java:10)
- **Purpose**: Defines Spring configuration and beans
- **Effect**: Methods with `@Bean` create managed objects

### Method-Level Annotations

#### `@Bean` (SecurityConfig.java:29, 34, 49, 57; UserConfig.java:12)
- **Purpose**: Creates Spring-managed objects
- **Effect**: Objects available for dependency injection

#### `@PostMapping` (AuthController.java:30, TokenController.java:31, 46)
- **Purpose**: Handles HTTP POST requests to specified paths
- **Effect**: Maps methods to REST endpoints

#### `@Transactional` (RefreshTokenService.java:23)
- **Purpose**: Ensures database operation atomicity
- **Effect**: Rollback on exceptions, proper transaction management

#### `@Override` (Multiple files)
- **Purpose**: Indicates method overrides parent class/interface method
- **Effect**: Compile-time checking, better code documentation

### Field-Level Annotations

#### `@Autowired` (Used extensively across services and controllers)
- **Purpose**: Automatic dependency injection
- **Effect**: Spring injects required dependencies at runtime

#### `@Id` (UserInfo.java:20, RefreshToken.java:22)
- **Purpose**: Marks primary key field
- **Effect**: JPA uses this for entity identification

#### `@Column` (UserInfo.java:21)
- **Purpose**: Maps field to specific database column
- **Effect**: Customizes column name and properties

### Lombok Annotations

#### `@Data` (Multiple DTOs and entities)
- **Generates**: getters, setters, toString, equals, hashCode
- **Effect**: Reduces boilerplate code

#### `@AllArgsConstructor` / `@NoArgsConstructor`
- **Purpose**: Generates constructors
- **Effect**: Creates constructor with all/no parameters

#### `@Builder`
- **Purpose**: Implements builder pattern
- **Effect**: Enables fluent object creation

---

## Dependency Injection Patterns

### Constructor Injection Pattern
```java
// SecurityConfig.java:30
@Bean
public UserDetailsService userDetailsService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    return new UserDetailsServiceImpl(userRepository, passwordEncoder);
}
```
**Components Injected**: UserRepository, PasswordEncoder  
**Consumer**: UserDetailsService bean

### Field Injection Pattern
```java
// AuthController.java:21-28
@Autowired private JwtService jwtService;
@Autowired private RefreshTokenService refreshTokenService;  
@Autowired private UserDetailsServiceImpl userDetailsService;
```
**Components Injected**: Business logic services  
**Consumer**: AuthController

### Dependency Chain Analysis

#### Core Dependency Flow
1. **SecurityConfig** creates and configures:
   - UserDetailsService (depends on UserRepository, PasswordEncoder)
   - AuthenticationProvider (depends on PasswordEncoder, UserDetailsService)
   - AuthenticationManager
   - SecurityFilterChain (depends on JwtAuthFilter, AuthenticationProvider)

2. **Controllers** depend on:
   - AuthController → JwtService, RefreshTokenService, UserDetailsServiceImpl
   - TokenController → AuthenticationManager, RefreshTokenService, JwtService

3. **Services** depend on:
   - UserDetailsServiceImpl → UserRepository, PasswordEncoder
   - RefreshTokenService → RefreshTokenRepository, UserRepository
   - JwtService → No dependencies (utility service)

#### Repository Layer
- **UserRepository** (`UserRepository.java:8`): Extends CrudRepository for UserInfo operations
- **RefreshTokenRepository** (`RefreshTokenRepository.java:9`): Manages RefreshToken entities

---

## Database Configuration & Entity Relationships

### Database Connection (`application.properties:1-3`)
```properties
spring.datasource.url=jdbc:mysql://localhost:9898/authservice
spring.datasource.username=newuser
spring.datasource.password=MyNewLocalPassword123!
```

### JPA Configuration (`application.properties:7-9`)
```properties
spring.jpa.hibernate.ddl-auto=update      # Auto-update schema
spring.jpa.show-sql=true                  # Log SQL queries
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
```

### Entity Relationships

#### UserInfo Entity (`UserInfo.java:12-35`)
```java
@Entity
@Table(name = "users")
public class UserInfo {
    @Id
    @Column(name = "user_id")
    private String userId;           // Primary key (UUID)
    
    private String username;         // Unique username
    private String password;         // BCrypt encoded password
    
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "users_roles",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<UserRole> roles;     // User roles relationship
}
```

#### RefreshToken Entity (`RefreshToken.java:13-33`)
```java
@Entity
@Table(name = "tokens")
public class RefreshToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;                  // Auto-generated primary key
    
    private String token;            // UUID refresh token
    private Instant expiryDate;      // Token expiration timestamp
    
    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "user_id")
    private UserInfo userInfo;       // One-to-one relationship with UserInfo
}
```

### Database Schema
1. **users**: Stores user information (userId, username, password)
2. **tokens**: Stores refresh tokens with user association
3. **users_roles**: Join table for user-role many-to-many relationship
4. **user_role**: Role definitions (referenced but not shown in code)

---

## JWT Implementation & Security Flow

### JWT Service (`JwtService.java:18-74`)

#### Secret Key & Configuration
```java
public static final String SECRET = "NDM0NDY1NzU2MzQzNDM2NTIzNDQyMzUzMjM0MzQyNDkwODkxMjM0NTY3ODk=";
```
**Base64 encoded secret** for HMAC SHA-256 signing

#### Token Generation Process (`JwtService.java:69-72`)
1. Create empty claims map
2. Set subject (username)
3. Set issued time (current timestamp)  
4. Set expiration (1 minute: `1000 * 60`)
5. Sign with HMAC-SHA256

#### Token Validation Process (`JwtService.java:39-41`)
1. Extract username from token
2. Check if token is not expired
3. Verify username matches UserDetails

### Security Filter Chain (`SecurityConfig.java:35-47`)

#### Authentication Flow
1. **JwtAuthFilter** (`JwtAuthFilter.java:32-54`):
   - Extracts "Bearer" token from Authorization header
   - Validates JWT token
   - Sets authentication in SecurityContext

2. **Security Configuration**:
   - Permits: `/auth/v1/login`, `/auth/v1/refreshToken`, `/auth/v1/signup`
   - Requires authentication: All other endpoints
   - Stateless session management
   - JWT filter before UsernamePasswordAuthenticationFilter

### Custom User Details (`CustomUserDetails.java`)
Implements Spring Security's `UserDetails` interface:
- Maps UserInfo entity to security context
- Provides user authorities and account status

---

## API Endpoints & Controllers

### AuthController (`AuthController.java:19-51`)

#### POST `/auth/v1/signup`
**Purpose**: User registration  
**Dependencies**: JwtService, RefreshTokenService, UserDetailsServiceImpl  
**Process**:
1. Validate user input (email, password)
2. Check if user already exists
3. Create new user with encoded password
4. Generate JWT and refresh tokens
5. Return tokens in response

### TokenController (`TokenController.java:20-58`)

#### POST `/auth/v1/login` 
**Purpose**: User authentication  
**Dependencies**: AuthenticationManager, RefreshTokenService, JwtService  
**Process**:
1. Authenticate username/password
2. Create refresh token
3. Generate JWT token
4. Return tokens in JwtResponseDto

#### POST `/auth/v1/refreshToken`
**Purpose**: Token refresh mechanism  
**Dependencies**: RefreshTokenService, JwtService  
**Process**:
1. Validate refresh token exists in database
2. Check token expiration
3. Generate new JWT token
4. Return new access token with same refresh token

---

## Authentication & Authorization

### Password Encoding
**BCryptPasswordEncoder** (`UserConfig.java:12`) provides secure password hashing with salt

### Authentication Provider (`SecurityConfig.java:50-55`)
**DaoAuthenticationProvider** configuration:
- Uses custom UserDetailsService
- BCrypt password encoding
- Handles authentication logic

### Security Filter Chain Components
1. **CSRF**: Disabled for REST API
2. **CORS**: Disabled  
3. **Session Management**: Stateless (JWT-based)
4. **Custom Filters**: JwtAuthFilter for token validation

### UserDetailsService Implementation (`UserDetailsServiceImpl.java:23-68`)
**Key Functions**:
- `loadUserByUsername()`: Loads user for authentication
- `signUpUser()`: Handles user registration
- `checkIfUserAlreadyExists()`: Prevents duplicate users

---

## Project Structure

### Layer Architecture
```
Presentation Layer (Controllers)
    ↓
Business Logic Layer (Services)  
    ↓
Data Access Layer (Repositories)
    ↓  
Database Layer (MySQL)
```

### Key Components

#### Security Components
- `SecurityConfig.java`: Main security configuration
- `JwtAuthFilter.java`: JWT token validation filter
- `UserConfig.java`: Password encoder configuration

#### Service Layer
- `JwtService.java`: JWT token operations
- `RefreshTokenService.java`: Refresh token management
- `UserDetailsServiceImpl.java`: User operations

#### Data Layer  
- `UserRepository.java`: User data operations
- `RefreshTokenRepository.java`: Token data operations
- `UserInfo.java`, `RefreshToken.java`: JPA entities

#### DTOs
- Request: `AuthRequestDto.java`, `RefreshTokenRequestDto.java`
- Response: `JwtResponseDto.java`
- Model: `UserInfoDto.java`

### Configuration Files
- `build.gradle`: Dependencies and build configuration
- `application.properties`: Database and JPA configuration

This authentication service implements a complete JWT-based security system with user registration, login, and token refresh capabilities, following Spring Boot best practices and security standards.