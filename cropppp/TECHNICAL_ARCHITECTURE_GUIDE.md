# Kisan Kavach - Technical Architecture Guide

## 🏗️ System Architecture Overview

### High-Level Architecture
```
┌─────────────────────────────────────────────────────────────────┐
│                        PRESENTATION LAYER                       │
├─────────────────────────────────────────────────────────────────┤
│  Angular 21 SPA (Port 4200)                                   │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐│
│  │   Admin     │ │ Claim Officer│ │   Agent     │ │   Farmer    ││
│  │ Dashboard   │ │  Dashboard   │ │ Dashboard   │ │ Dashboard   ││
│  └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘│
└─────────────────────────────────────────────────────────────────┘
                                │
                           HTTP/HTTPS
                                │
┌─────────────────────────────────────────────────────────────────┐
│                        APPLICATION LAYER                        │
├─────────────────────────────────────────────────────────────────┤
│  Spring Boot 3.4.3 (Port 9090)                               │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐│
│  │ Controllers │ │  Services   │ │ Repositories│ │  Security   ││
│  │   (REST)    │ │ (Business)  │ │   (Data)    │ │   (JWT)     ││
│  └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘│
└─────────────────────────────────────────────────────────────────┘
                                │
                              JPA/JDBC
                                │
┌─────────────────────────────────────────────────────────────────┐
│                         DATA LAYER                              │
├─────────────────────────────────────────────────────────────────┤
│  H2 Database (File-based)                                     │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐│
│  │    Users    │ │  Policies   │ │   Claims    │ │ Documents   ││
│  │   Tables    │ │   Tables    │ │   Tables    │ │  Metadata   ││
│  └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘│
└─────────────────────────────────────────────────────────────────┘
                                │
                           File System
                                │
┌─────────────────────────────────────────────────────────────────┐
│                        STORAGE LAYER                            │
├─────────────────────────────────────────────────────────────────┤
│  Local File System (www/uploads/)                             │
│  ┌─────────────────────────────────────────────────────────────┐│
│  │  claims/YYYY/MM/claim_id_timestamp_uuid.ext               ││
│  └─────────────────────────────────────────────────────────────┘│
└─────────────────────────────────────────────────────────────────┘
```

---

## 🔧 Backend Architecture Deep Dive

### Spring Boot Application Structure
```
src/main/java/org/example/crop_d/
├── config/                 # Configuration classes
│   ├── DataSeeder.java    # Database initialization
│   └── SwaggerConfig.java # API documentation
├── controller/            # REST API endpoints
│   ├── AuthController.java
│   ├── ClaimController.java
│   ├── PolicyController.java
│   └── UserController.java
├── service/              # Business logic layer
│   ├── AuthService.java
│   ├── ClaimService.java
│   ├── PolicyService.java
│   └── FileUploadService.java
├── repository/           # Data access layer
│   ├── UserRepository.java
│   ├── ClaimRepository.java
│   └── PolicyRepository.java
├── entity/              # Database entities
│   ├── User.java
│   ├── Claim.java
│   └── Policy.java
├── dto/                 # Data transfer objects
│   ├── auth/
│   ├── claim/
│   └── policy/
├── enums/              # Enumeration classes
│   ├── UserRole.java
│   ├── ClaimStatus.java
│   └── DocumentType.java
├── security/           # Security configuration
│   ├── SecurityConfig.java
│   ├── JwtService.java
│   └── SecurityUtils.java
└── exception/          # Exception handling
    └── GlobalExceptionHandler.java
```

### Key Backend Components

#### 1. **Security Layer**
```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) {
        return http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/v1/auth/**").permitAll()
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
            .build();
    }
}
```

#### 2. **JWT Authentication**
```java
@Component
public class JwtService {
    private final String secretKey = "your-secret-key";
    private final long jwtExpiration = 86400000; // 24 hours
    
    public String generateToken(UserDetails userDetails) {
        return createToken(new HashMap<>(), userDetails);
    }
    
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }
}
```

#### 3. **Database Entities**
```java
@Entity
@Table(name = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;
    
    @Column(unique = true, nullable = false)
    private String email;
    
    @Column(nullable = false)
    private String password;
    
    @Enumerated(EnumType.STRING)
    private UserRole role;
    
    @Enumerated(EnumType.STRING)
    private UserStatus status;
    
    // Relationships
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    private FarmerProfile farmerProfile;
    
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    private AgentProfile agentProfile;
}
```

#### 4. **REST API Controllers**
```java
@RestController
@RequestMapping("/api/v1/claims")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")
public class ClaimController {
    
    @PostMapping
    @PreAuthorize("hasAnyRole('AGENT', 'FARMER')")
    public ResponseEntity<ClaimResponse> fileClaim(@RequestBody ClaimFileRequest request) {
        Long initiatorId = securityUtils.getCurrentUserId();
        ClaimResponse response = claimService.fileClaim(request, initiatorId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('CLAIM_OFFICER', 'ADMIN')")
    public ResponseEntity<List<ClaimResponse>> getPendingClaims() {
        Long initiatorId = securityUtils.getCurrentUserId();
        List<ClaimResponse> claims = claimService.getPendingClaims(initiatorId);
        return ResponseEntity.ok(claims);
    }
}
```

---

## 🎨 Frontend Architecture Deep Dive

### Angular Application Structure
```
src/app/
├── components/              # Reusable components
│   ├── navbar/
│   ├── loading/
│   └── claim-documents/
├── pages/                  # Page components
│   ├── landing/
│   ├── login/
│   ├── register/
│   ├── admin-dashboard/
│   ├── agent-dashboard/
│   ├── farmer-dashboard/
│   └── claim-officer-dashboard/
├── services/              # HTTP services
│   ├── auth.service.ts
│   ├── claim.service.ts
│   ├── policy.service.ts
│   └── admin.service.ts
├── guards/               # Route guards
│   ├── auth.guard.ts
│   └── role.guard.ts
├── interceptors/         # HTTP interceptors
│   ├── auth.interceptor.ts
│   └── loading.interceptor.ts
├── models/              # TypeScript interfaces
│   ├── user.model.ts
│   ├── claim.model.ts
│   └── policy.model.ts
└── app.config.ts        # Application configuration
```

### Key Frontend Components

#### 1. **Angular Signals State Management**
```typescript
@Injectable({
  providedIn: 'root'
})
export class AuthService {
  // Reactive state with signals
  private _isLoggedIn = signal(false);
  private _userRole = signal<string>('');
  private _userName = signal<string>('');
  
  // Public readonly signals
  isLoggedIn = this._isLoggedIn.asReadonly();
  userRole = this._userRole.asReadonly();
  userName = this._userName.asReadonly();
  
  login(credentials: LoginRequest): Observable<LoginResponse> {
    return this.http.post<LoginResponse>('/api/v1/auth/login', credentials)
      .pipe(
        tap(response => {
          this._isLoggedIn.set(true);
          this._userRole.set(response.role);
          this._userName.set(response.fullName);
        })
      );
  }
}
```

#### 2. **Standalone Components**
```typescript
@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class DashboardComponent implements OnInit {
  // Reactive state
  claims = signal<ClaimResponse[]>([]);
  loading = signal(false);
  
  constructor(
    private claimService: ClaimService,
    private authService: AuthService
  ) {}
  
  ngOnInit(): void {
    this.loadClaims();
  }
  
  loadClaims(): void {
    this.loading.set(true);
    this.claimService.getAllClaims().subscribe({
      next: (claims) => {
        this.claims.set(claims);
        this.loading.set(false);
      },
      error: (err) => {
        console.error('Error loading claims:', err);
        this.loading.set(false);
      }
    });
  }
}
```

#### 3. **HTTP Interceptors**
```typescript
@Injectable()
export class AuthInterceptor implements HttpInterceptor {
  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    const token = this.authService.getToken();
    
    if (token) {
      const authReq = req.clone({
        headers: req.headers.set('Authorization', `Bearer ${token}`)
      });
      return next.handle(authReq);
    }
    
    return next.handle(req);
  }
}
```

#### 4. **Route Guards**
```typescript
@Injectable({
  providedIn: 'root'
})
export class RoleGuard implements CanActivate {
  constructor(
    private authService: AuthService,
    private router: Router
  ) {}
  
  canActivate(route: ActivatedRouteSnapshot): boolean {
    const requiredRoles = route.data['roles'] as string[];
    const userRole = this.authService.userRole();
    
    if (requiredRoles && requiredRoles.includes(userRole)) {
      return true;
    }
    
    this.router.navigate(['/unauthorized']);
    return false;
  }
}
```

---

## 🗄️ Database Schema Design

### Entity Relationship Diagram
```
┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│    Users    │    │   Policies  │    │   Claims    │
├─────────────┤    ├─────────────┤    ├─────────────┤
│ userId (PK) │    │ policyId(PK)│    │ claimId(PK) │
│ email       │    │ policyName  │    │ claimNumber │
│ password    │    │ cropType    │    │ claimAmount │
│ role        │    │ premium     │    │ damageType  │
│ status      │    │ coverage    │    │ status      │
│ fullName    │    │ duration    │    │ filedDate   │
│ phone       │    │ isActive    │    │ reviewDate  │
│ address     │    └─────────────┘    └─────────────┘
└─────────────┘           │                   │
       │                  │                   │
       │                  ▼                   │
       │         ┌─────────────┐              │
       │         │Subscription │              │
       │         ├─────────────┤              │
       │         │ subId (PK)  │              │
       │         │ farmerId(FK)│              │
       │         │ policyId(FK)│              │
       │         │ agentId(FK) │              │
       │         │ startDate   │              │
       │         │ endDate     │              │
       │         │ status      │              │
       │         │ premium     │              │
       │         └─────────────┘              │
       │                  │                   │
       │                  ▼                   │
       │         ┌─────────────┐              │
       │         │Installments │              │
       │         ├─────────────┤              │
       │         │installId(PK)│              │
       │         │ subId (FK)  │              │
       │         │ amount      │              │
       │         │ dueDate     │              │
       │         │ paidDate    │              │
       │         │ status      │              │
       │         └─────────────┘              │
       │                                      │
       └──────────────────────────────────────┘
                         │
                         ▼
                ┌─────────────┐
                │ Documents   │
                ├─────────────┤
                │ docId (PK)  │
                │ claimId(FK) │
                │ docType     │
                │ fileName    │
                │ filePath    │
                │ fileSize    │
                │ uploadDate  │
                │ uploadedBy  │
                └─────────────┘
```

### Key Database Tables

#### 1. **Users Table**
```sql
CREATE TABLE users (
    user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'CLAIM_OFFICER', 'AGENT', 'FARMER') NOT NULL,
    status ENUM('ACTIVE', 'INACTIVE', 'PENDING') NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    address TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

#### 2. **Policy Subscriptions Table**
```sql
CREATE TABLE policy_subscriptions (
    subscription_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    farmer_id BIGINT NOT NULL,
    policy_id BIGINT NOT NULL,
    agent_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status ENUM('ACTIVE', 'EXPIRED', 'CANCELLED') NOT NULL,
    premium_amount DECIMAL(10,2) NOT NULL,
    premium_paid DECIMAL(10,2) DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (farmer_id) REFERENCES users(user_id),
    FOREIGN KEY (policy_id) REFERENCES policies(policy_id),
    FOREIGN KEY (agent_id) REFERENCES users(user_id)
);
```

#### 3. **Claims Table**
```sql
CREATE TABLE claims (
    claim_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    claim_number VARCHAR(50) UNIQUE NOT NULL,
    subscription_id BIGINT NOT NULL,
    farmer_id BIGINT NOT NULL,
    filed_by_agent_id BIGINT NOT NULL,
    claim_amount DECIMAL(10,2) NOT NULL,
    approved_amount DECIMAL(10,2),
    damage_type ENUM('FLOOD', 'DROUGHT', 'PEST', 'DISEASE', 'FIRE', 'STORM') NOT NULL,
    damage_description TEXT NOT NULL,
    damage_date DATE NOT NULL,
    incident_location VARCHAR(255) NOT NULL,
    status ENUM('PENDING', 'UNDER_REVIEW', 'APPROVED', 'REJECTED', 'PAID') NOT NULL,
    filed_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    reviewed_date TIMESTAMP,
    reviewed_by BIGINT,
    review_notes TEXT,
    rejection_reason TEXT,
    payment_date DATE,
    payment_reference VARCHAR(100),
    FOREIGN KEY (subscription_id) REFERENCES policy_subscriptions(subscription_id),
    FOREIGN KEY (farmer_id) REFERENCES users(user_id),
    FOREIGN KEY (filed_by_agent_id) REFERENCES users(user_id),
    FOREIGN KEY (reviewed_by) REFERENCES users(user_id)
);
```

---

## 🔐 Security Architecture

### Authentication Flow
```
1. User Login Request
   ↓
2. Credentials Validation
   ↓
3. JWT Token Generation
   ↓
4. Token Sent to Frontend
   ↓
5. Token Stored in Memory
   ↓
6. Token Included in API Requests
   ↓
7. Backend Token Validation
   ↓
8. Request Processing
```

### Authorization Matrix
| Role | Users | Policies | Subscriptions | Claims | Documents |
|------|-------|----------|---------------|--------|-----------|
| **ADMIN** | CRUD | CRUD | Read | Read | Read |
| **CLAIM_OFFICER** | Read | Read | Read | Review/Approve | Read |
| **AGENT** | Create (Farmers) | Read | Create | Create | Upload |
| **FARMER** | Update (Self) | Read | Read (Own) | Create (Own) | Upload |

### Security Features
- **JWT Tokens**: Stateless authentication with 24-hour expiration
- **Password Hashing**: BCrypt with strength 10
- **CORS Configuration**: Restricted to frontend domain
- **Role-based Access**: Method-level security annotations
- **Input Validation**: Comprehensive request validation
- **SQL Injection Prevention**: Parameterized queries
- **File Upload Security**: Type and size validation

---

## 📁 File Management System

### Directory Structure
```
www/uploads/
└── claims/
    ├── 2026/
    │   ├── 01/
    │   │   ├── claim_123_20260115_abc12345.jpg
    │   │   └── claim_124_20260116_def67890.pdf
    │   ├── 02/
    │   └── 03/
    └── 2027/
        └── ...
```

### File Naming Convention
```
Format: claim_{claimId}_{timestamp}_{uuid}.{extension}
Example: claim_123_20260311_a1b2c3d4.jpg

Components:
- claim_: Fixed prefix
- {claimId}: Database claim ID
- {timestamp}: YYYYMMDD_HHmmss format
- {uuid}: 8-character unique identifier
- {extension}: Original file extension
```

### File Upload Process
```
1. Frontend File Selection
   ↓
2. Client-side Validation (size, type)
   ↓
3. FormData Creation
   ↓
4. HTTP POST to Backend
   ↓
5. Server-side Validation
   ↓
6. File Storage to Disk
   ↓
7. Metadata Storage to Database
   ↓
8. Response with File Info
```

---

## 🚀 Performance Optimization

### Backend Optimizations
- **Database Indexing**: Optimized queries with proper indexes
- **Connection Pooling**: HikariCP for efficient database connections
- **Lazy Loading**: JPA lazy loading for related entities
- **Caching**: In-memory caching for frequently accessed data
- **Async Processing**: Non-blocking operations where applicable

### Frontend Optimizations
- **Lazy Loading**: Route-based code splitting
- **Bundle Optimization**: Tree shaking and minification
- **Image Optimization**: Compressed images and lazy loading
- **HTTP Caching**: Browser caching for static assets
- **Signal-based State**: Efficient reactive state management

### Database Performance
```sql
-- Key Indexes for Performance
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_claims_status ON claims(status);
CREATE INDEX idx_claims_farmer ON claims(farmer_id);
CREATE INDEX idx_subscriptions_farmer ON policy_subscriptions(farmer_id);
CREATE INDEX idx_subscriptions_agent ON policy_subscriptions(agent_id);
CREATE INDEX idx_documents_claim ON claim_documents(claim_id);
```

---

## 🔄 API Documentation

### Authentication Endpoints
```
POST /api/v1/auth/login
POST /api/v1/auth/register
POST /api/v1/auth/refresh
POST /api/v1/auth/logout
```

### User Management Endpoints
```
GET    /api/v1/users/profile
PUT    /api/v1/users/profile
GET    /api/v1/users/farmers
POST   /api/v1/users/farmers
GET    /api/v1/users/agents
POST   /api/v1/users/agents/approve/{id}
```

### Policy Management Endpoints
```
GET    /api/v1/policies
POST   /api/v1/policies
PUT    /api/v1/policies/{id}
DELETE /api/v1/policies/{id}
```

### Subscription Endpoints
```
GET    /api/v1/subscriptions
POST   /api/v1/subscriptions
GET    /api/v1/subscriptions/farmer/{farmerId}
GET    /api/v1/subscriptions/agent
```

### Claim Management Endpoints
```
POST   /api/v1/claims
POST   /api/v1/claims/with-documents
GET    /api/v1/claims/pending
GET    /api/v1/claims/agent
GET    /api/v1/claims/farmer/{farmerId}
PUT    /api/v1/claims/{id}/review
PUT    /api/v1/claims/{id}/approve
PUT    /api/v1/claims/{id}/reject
```

### Document Management Endpoints
```
POST   /api/v1/claims/{claimId}/documents
GET    /api/v1/claims/{claimId}/documents
GET    /api/v1/claims/documents/{documentId}/view
GET    /api/v1/claims/documents/{documentId}/download
```

This technical architecture guide provides comprehensive details about the system's technical implementation, suitable for development teams and technical stakeholders.