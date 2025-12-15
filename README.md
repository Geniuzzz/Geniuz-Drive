# Geniuz-Drive

A secure file management system built with Spring Boot that allows users to upload, share, and manage files with robust security features.

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Prerequisites](#prerequisites)
- [Installation](#installation)
- [Configuration](#configuration)
- [Running the Application](#running-the-application)
- [Project Structure](#project-structure)
- [API Endpoints](#api-endpoints)
- [Security Features](#security-features)
- [Contributing](#contributing)
- [License](#license)

## Overview

Geniuz-Drive is a secure web application designed for file management with user authentication, file sharing capabilities, and comprehensive security measures. Built as part of Secure Web Development CA2, it demonstrates modern security practices and clean architecture patterns.

## Features

- **User Authentication & Authorization**
    - User registration and login system
    - BCrypt password hashing
    - Role-based access control (USER/ADMIN)
    - Spring Security integration

- **File Management**
    - File upload (max 100MB per file)
    - File download with proper content-type handling
    - File deletion (owner only)
    - File sharing between users
    - File access revocation

- **Security Features**
    - SQL injection prevention with JPA
    - CSRF protection
    - Secure file storage
    - Environment variable configuration

- **User Interface**
    - Responsive dashboard
    - File details view
    - User-friendly file sharing interface
    - Modern UI with Tailwind CSS
  
- **Admin**
    - Admin Login
    - Suspend and unsuspend user

## Tech Stack

### Backend
- **Java 17** - Programming language
- **Spring Boot 4.0.0** - Framework
- **Spring Security** - Authentication & authorization
- **Spring Data JPA** - Database abstraction
- **Hibernate** - ORM
- **MySQL** - Database
- **Lombok** - Code generation

### Frontend
- **Thymeleaf** - Server-side templating
- **Tailwind CSS** - Styling
- **HTML5/CSS3/JavaScript** - Core web technologies

### Build & Quality
- **Maven** - Build tool
- **Checkstyle** - Code style validation
- **PMD** - Code quality analysis
- **SpotBugs** - Bug detection
- **OWASP Dependency Check** - Security vulnerability scanning

## Prerequisites

- Java 17 or higher
- MySQL 9.5.0 or higher
- Maven 3.9.11 or higher

## Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/Geniuzzz/Geniuz-Drive.git
   cd Geniuz-Drive
   ```

2. **Set up MySQL Database**
   ```sql
   CREATE DATABASE securewebdb;
   ```

3. **Install dependencies**
   ```bash
   ./mvnw clean install
   ```

## Configuration

1. **Create environment file** (`.env`):
   ```bash
   # Database Configuration
   DB_URL=jdbc:mysql://localhost:3306/securewebdb
   DB_USERNAME=root
   DB_PASSWORD=your_password
   
   # Security Configuration
   JWT_SECRET=your_jwt_secret_key
   
   # Server Configuration
   SERVER_PORT=8080
   
   # Profile
   SPRING_PROFILES_ACTIVE=dev
   ```

2. **Configure application properties** (already configured in `src/main/resources/application.properties`):
    - Database connection settings
    - JPA/Hibernate configuration
    - File upload limits
    - Security settings

## Running the Application

### Development Mode
```bash
./mvnw spring-boot:run
```

### Production Build
```bash
./mvnw clean package
java -jar target/secure-web-ca2-0.0.1-SNAPSHOT.jar
```

The application will be available at `http://localhost:8080`

### Default Access
- Visit `http://localhost:8080/` for the welcome page
- Register a new account or login with existing credentials
- Access the dashboard at `http://localhost:8080/home`

### Available Tools
- **Checkstyle**: Google Java Style Guide compliance
- **PMD**: Code quality and best practices
- **SpotBugs**: Bug pattern detection
- **OWASP Dependency Check**: Security vulnerability scanning

## Project Structure

```
src/
├── main/
│   ├── java/com/nci/victory/sam/secure_web_ca2/
│   │   ├── SecureWebCa2Application.java     # Main application class
│   │   ├── config/                          # Configuration classes
│   │   │   ├── ApplicationConfig.java       # Bean configurations
│   │   │   ├── SecurityConfig.java          # Security configuration
│   │   │   └── DotenvConfig.java           # Environment variable loader
│   │   ├── controller/                      # REST controllers
│   │   │   ├── AuthController.java          # Authentication endpoints
│   │   │   ├── HomeController.java          # File management endpoints
│   │   │   ├── FileDetailsController.java   # File detail operations
│   │   │   └── WelcomeController.java       # Landing page
│   │   ├── model/                           # Data models
│   │   │   ├── dto/                         # Data Transfer Objects
│   │   │   ├── entity/                      # JPA entities
│   │   │   └── enums/                       # Enumerations
│   │   ├── repository/                      # Data access layer
│   │   │   ├── FileRepository.java          # File data operations
│   │   │   └── UserRepository.java          # User data operations
│   │   ├── service/                         # Business logic layer
│   │   │   ├── impl/                        # Service implementations
│   │   │   ├── FileManagementService.java   # File operations
│   │   │   └── UserService.java             # User operations
│   │   └── utils/                           # Utility classes
│   │       └── Sha256Util.java             # Hashing utilities
│   └── resources/
│       ├── application.properties           # Application configuration
│       ├── META-INF/spring.factories       # Spring factory configuration
│       └── templates/                       # Thymeleaf templates
│           ├── dashboard.html               # Main dashboard
│           ├── login.html                   # Login page
│           ├── register.html                # Registration page
│           ├── file_details.html            # File details view
│           └── welcome.html                 # Landing page
└── test/
    └── java/                               # Test classes
```

## API Endpoints

### Authentication
- `GET /` - Welcome page
- `GET /login` - Login page
- `POST /login` - Process login
- `GET /register` - Registration page
- `POST /register` - Process registration
- `POST /logout` - Logout user

### File Management
- `GET /home` - Dashboard (authenticated)
- `POST /upload` - Upload file
- `GET /files/{reference}` - Download file
- `POST /files/delete` - Delete file
- `POST /share` - Share file with user
- `GET /file-details` - View file details
- `POST /revoke-access` - Revoke file access

### Admin
- `GET /admin` - Admin Dashboard (authenticated)
- `POST /admin/suspend` - Suspend a user
- `POST /admin/unsuspend` - UnSuspend a user

## Security Features

### Authentication & Authorization
- **BCrypt Password Hashing**: Secure password storage
- **Spring Security**: Comprehensive security framework
- **Role-Based Access Control**: USER and ADMIN roles
- **Session Management**: Secure session handling

### Input Validation & Sanitization
- **JPA Parameterized Queries**: SQL injection prevention
- **File Type Validation**: MIME type checking
- **File Size Limits**: 100MB maximum upload size
- **XSS Protection**: Output encoding with Thymeleaf

### Data Protection
- **Environment Variables**: Sensitive configuration externalized
- **Secure File Storage**: Database BLOB storage
- **Access Control**: File ownership and sharing permissions

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

### Development Guidelines
- Follow Google Java Style Guide (enforced by Checkstyle)
- Add appropriate tests for new features
- Update documentation as needed

## License

This project is part of an academic assignment (Secure Web Development CA2) at National College of Ireland.

## Author

**Victory Sam**
- Academic Project: Secure Web Development CA2
- Institution: National College of Ireland

---

## Quick Start Commands

```bash
# Clone and setup
git clone https://github.com/Geniuzzz/Geniuz-Drive.git
cd Geniuz-Drive

# Update application.properties with db config

# Build and run
./mvnw clean install
./mvnw spring-boot:run

# Access application
open http://localhost:8080
```

For detailed setup instructions, see the [Installation](#installation) section above.