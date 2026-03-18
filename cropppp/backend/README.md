# Kisan Kavach Backend - Spring Boot REST API

Enterprise-level crop insurance management backend built with Spring Boot 3.4.3 and Java 21.

## 🏗️ Architecture

```
backend/
├── src/
│   ├── main/
│   │   ├── java/org/example/crop_d/
│   │   │   ├── config/          # Security, CORS, JWT configuration
│   │   │   ├── controller/      # REST API endpoints
│   │   │   ├── dto/             # Data Transfer Objects
│   │   │   ├── entity/          # JPA entities (12 tables)
│   │   │   ├── repo/            # Spring Data repositories
│   │   │   ├── service/         # Business logic
│   │   │   └── CropApplication.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── data.sql         # Seed data
│   └── test/                    # Unit & integration tests
├── data/                        # H2 database files
├── docs/                        # Backend documentation
├── target/                      # Build output
└── pom.xml                      # Maven dependencies
```

## 🚀 Getting Started

### Prerequisites
- Java 21 or higher
- Maven 3.8+

### Run Application
```bash
# From backend directory
./mvnw spring-boot:run

# Or from project root
cd backend && ./mvnw spring-boot:run
```

### Build JAR
```bash
./mvnw clean package
java -jar target/Crop-0.0.1-SNAPSHOT.jar
```

### Compile Only
```bash
./mvnw clean compile
```

## 📊 Database

### H2 Console
- URL: http://localhost:9090/h2-console
- JDBC URL: `jdbc:h2:file:./data/kisankavach`
- Username: `sa`
- Password: (leave blank)

### Schema (12 Tables)
1. **roles** - System roles (ADMIN, AGENT, FARMER, CLAIM_OFFICER)
2. **users** - Minimal user data (email, password, role, status)
3. **user_profiles** - Extended user info (name, phone, address, aadhaar)
4. **policies** - Insurance products (20 pre-seeded policies)
5. **policy_assignments** - Policy purchases
6. **claims** - Insurance claims
7. **claim_reviews** - Multi-stage review workflow
8. **claim_documents** - Supporting documents
9. **payments** - Payment tracking
10. **agent_assignments** - Farmer-agent relationships
11. **notifications** - System notifications
12. **audit_logs** - Complete audit trail

### Seed Data
- 4 Roles (ADMIN, AGENT, FARMER, CLAIM_OFFICER)
- 1 Admin user (admin@kisankavach.in / admin123)
- 20 Insurance policies covering 10+ crop types

## 🔐 Security

### JWT Authentication
- Token-based authentication
- Token stored in localStorage (frontend)
- Token sent in Authorization header: `Bearer <token>`

### Password Encryption
- BCrypt with strength 10
- Passwords never stored in plain text

### CORS Configuration
```java
allowedOrigins: http://localhost:4200
allowedMethods: GET, POST, PUT, DELETE
allowCredentials: true
```

## 📡 API Endpoints

### Authentication (`/api/auth`)
```
POST /login                    # User login
POST /register/farmer          # Farmer registration
POST /register/agent           # Agent registration (pending approval)
```

### Users
```
GET    /api/admins             # List admins (ADMIN)
POST   /api/admins             # Create admin (ADMIN)
GET    /api/agents             # List agents (ADMIN, AGENT)
GET    /api/agents/pending     # Pending agents (ADMIN)
POST   /api/agents             # Create agent (ADMIN)
GET    /api/farmers            # List farmers (ADMIN, AGENT)
POST   /api/farmers            # Create farmer (ADMIN, AGENT)
GET    /api/claim-officers     # List officers (ADMIN)
POST   /api/claim-officers     # Create officer (ADMIN)
```

### Agent Approvals (`/api/agent-approvals`)
```
PUT /{agentId}/approve         # Approve agent (ADMIN)
PUT /{agentId}/reject          # Reject agent (ADMIN)
```

### Policies (`/api/policies`)
```
GET    /                       # List all policies
POST   /                       # Create policy (ADMIN)
GET    /{id}                   # Get policy details
PUT    /{id}                   # Update policy (ADMIN)
DELETE /{id}                   # Delete policy (ADMIN)
```

### Policy Assignments (`/api/purchases`)
```
GET    /                       # List all (ADMIN)
POST   /                       # Purchase policy (FARMER, AGENT)
GET    /{id}                   # Get purchase details
GET    /farmer/{farmerId}      # Get farmer's policies
GET    /agent/{agentId}        # Get agent's sales
```

### Claims (`/api/claims`)
```
GET    /                       # List all claims (ADMIN, OFFICER)
POST   /                       # File claim (FARMER, AGENT)
GET    /{id}                   # Get claim details
PUT    /{id}                   # Update claim (ADMIN, OFFICER)
PUT    /{id}/approve           # Approve claim (ADMIN, OFFICER)
PUT    /{id}/reject            # Reject claim (ADMIN, OFFICER)
PUT    /{id}/mark-paid         # Mark as paid (ADMIN, OFFICER)
GET    /farmer/{farmerId}      # Get farmer's claims
GET    /purchase/{purchaseId}  # Get claims for purchase
```

### Farmer Relationships (`/api/farmer-relationships`)
```
GET /agent/{agentId}/count     # Count farmers by agent
GET /agent/{agentId}/farmers   # List farmers by agent
PUT /farmer/{farmerId}/assign-agent/{agentId}  # Assign agent
```

## 🛠️ Technology Stack

### Core
- Spring Boot 3.4.3
- Java 21
- Maven

### Dependencies
- Spring Web
- Spring Data JPA
- Spring Security
- H2 Database
- Lombok
- JWT (jjwt)
- BCrypt

## 📁 Key Files

### Configuration
- `application.properties` - App configuration
- `SecurityConfig.java` - Security & CORS
- `JwtService.java` - JWT token management
- `CustomUserDetailsService.java` - User authentication

### Entities (12)
- `Role.java` - System roles
- `User.java` - Minimal user data
- `UserProfile.java` - Extended user info
- `Policy.java` - Insurance products
- `PolicyAssignment.java` - Policy purchases
- `Claim.java` - Insurance claims
- `ClaimReview.java` - Claim reviews
- `ClaimDocument.java` - Claim documents
- `Payment.java` - Payment tracking
- `AgentAssignment.java` - Agent relationships
- `Notification.java` - Notifications
- `AuditLog.java` - Audit trail

### Services
- `UserService.java` - User management
- `PolicyService.java` - Policy management
- `PolicyPurchaseService.java` - Purchase workflow
- `ClaimService.java` - Claim processing

### Controllers (10)
- `AuthController.java` - Authentication
- `AdminController.java` - Admin management
- `AgentController.java` - Agent management
- `FarmerController.java` - Farmer management
- `ClaimOfficerController.java` - Officer management
- `AgentApprovalController.java` - Agent approvals
- `PolicyController.java` - Policy CRUD
- `PolicyPurchaseController.java` - Purchase workflow
- `ClaimController.java` - Claim processing
- `FarmerRelationshipController.java` - Agent-farmer relations

## 🧪 Testing

### Run Tests
```bash
./mvnw test
```

### Test Coverage
- Unit tests for services
- Integration tests for controllers
- Repository tests

## 📝 Logging

### Application Logs
```properties
logging.level.org.example.crop_d=DEBUG
logging.level.org.springframework.security=DEBUG
```

### SQL Logging
```properties
spring.jpa.show-sql=true
```

## 🔧 Configuration

### Database Path
```properties
spring.datasource.url=jdbc:h2:file:./data/kisankavach
```
Database files stored in `backend/data/`

### Server Port
```properties
server.port=9090
```

### JPA Settings
```properties
spring.jpa.hibernate.ddl-auto=update  # Auto-update schema
spring.jpa.defer-datasource-initialization=true  # Load data.sql after schema
```

## 📚 Documentation

- [Database Schema](./docs/NEW_INSURANCE_SCHEMA.md)
- [API Documentation](./docs/CONTROLLER_UPDATE_COMPLETE.md)
- [Seed Data Reference](./docs/SEED_DATA_REFERENCE.md)
- [Migration Guide](./docs/MIGRATION_STEPS.md)

## 🐛 Troubleshooting

### Port Already in Use
```bash
# Kill process on port 9090
netstat -ano | findstr :9090
taskkill /PID <PID> /F
```

### Database Locked
```bash
# Delete database files and restart
rm -rf data/
./mvnw spring-boot:run
```

### Compilation Errors
```bash
# Clean and rebuild
./mvnw clean compile
```

## 📦 Build for Production

```bash
# Build JAR
./mvnw clean package -DskipTests

# Run JAR
java -jar target/Crop-0.0.1-SNAPSHOT.jar

# With custom port
java -jar target/Crop-0.0.1-SNAPSHOT.jar --server.port=8080
```

## 🔄 Version History

- **v2.0.0** - Complete schema redesign with 12 tables
- **v1.5.0** - Added claim review workflow
- **v1.0.0** - Initial release

---

**Backend Version:** 2.0.0  
**Spring Boot:** 3.4.3  
**Java:** 21  
**Status:** Production Ready ✅
