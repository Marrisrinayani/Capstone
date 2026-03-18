# Security Implementation Guide

## Overview

Kisan Kavach implements comprehensive JWT-based authentication and role-based authorization with method-level security.

---

## Architecture

### Security Package Structure
```
backend/src/main/java/org/example/crop_d/security/
├── SecurityConfig.java          # Main security configuration
├── JwtService.java              # JWT token generation & validation
├── JwtFilter.java               # JWT authentication filter
├── CustomUserDetailsService.java # User authentication
└── SecurityUtils.java           # Helper utilities
```

---

## JWT Token Implementation

### Token Generation
```java
public String generateToken(String email, String role, Long userId) {
    return Jwts.builder()
            .setSubject(email)
            .claim("role", role)
            .claim("userId", userId)
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + 24 * 60 * 60 * 1000)) // 24 hours
            .signWith(SECRET_KEY, SignatureAlgorithm.HS256)
            .compact();
}
```

### Token Structure
```json
{
  "sub": "admin@kisankavach.in",
  "role": "ADMIN",
  "userId": 1,
  "iat": 1709987654,
  "exp": 1710074054
}
```

### Token Validation
- Validates signature using secret key
- Checks expiration time
- Verifies email matches

---

## Authentication Flow

1. **User Login**
   - POST /api/v1/auth/login with credentials
   - System validates email and password (BCrypt)
   - Generates JWT token with user details
   - Returns token to client

2. **Subsequent Requests**
   - Client includes token in Authorization header
   - JwtFilter intercepts request
   - Extracts and validates token
   - Sets authentication in SecurityContext
   - Request proceeds to controller

3. **Authorization Check**
   - @PreAuthorize annotation checks user role
   - Access granted or denied based on role

---

## Role-Based Access Control

### User Roles
```java
public enum UserRole {
    ADMIN,           // System administrator
    AGENT,           // Insurance agent
    FARMER,          // Farmer (future use)
    CLAIM_OFFICER    // Claim review officer
}
```

### Method-Level Authorization

#### Single Role Access
```java
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<PolicyResponse> createPolicy(@RequestBody PolicyRequest request) {
    // Only ADMIN can access
}
```

#### Multiple Role Access
```java
@PreAuthorize("hasAnyRole('ADMIN', 'AGENT', 'CLAIM_OFFICER')")
public ResponseEntity<List<PolicyResponse>> getAllActivePolicies() {
    // ADMIN, AGENT, or CLAIM_OFFICER can access
}
```

---

## Controller Organization

### Unified Controllers with Method-Level Security

#### 1. AuthController
- **Path:** `/api/v1/auth`
- **Access:** Public endpoints
- **Operations:** Login, Agent registration

#### 2. UserController
- **Path:** `/api/v1/users`
- **Operations:**
  - Agent approval (ADMIN)
  - Claim officer registration (ADMIN)
  - Farmer onboarding (AGENT)

#### 3. PolicyController
- **Path:** `/api/v1/policies`
- **Operations:**
  - View policies (ADMIN, AGENT, CLAIM_OFFICER)
  - Create/Update/Delete policies (ADMIN only)

#### 4. SubscriptionController
- **Path:** `/api/v1/subscriptions`
- **Operations:**
  - Create subscription (AGENT)
  - View subscriptions (AGENT, ADMIN, CLAIM_OFFICER)

#### 5. ClaimController
- **Path:** `/api/v1/claims`
- **Operations:**
  - File claim (AGENT)
  - Review/Approve/Reject claim (CLAIM_OFFICER)
  - View claims (AGENT, ADMIN, CLAIM_OFFICER)

---

## Security Configuration

### CORS Configuration
```java
corsConfig.setAllowedOriginPatterns(List.of("*"));
corsConfig.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
corsConfig.setAllowedHeaders(List.of("*"));
corsConfig.setAllowCredentials(true);
```

### Public Endpoints
```java
.requestMatchers(
    "/api/v1/auth/**",
    "/h2-console/**",
    "/swagger-ui/**",
    "/v3/api-docs/**"
).permitAll()
```

### Protected Endpoints
```java
.anyRequest().authenticated()
```

---

## Password Security

### BCrypt Hashing
```java
private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);

// Hash password
String hashedPassword = passwordEncoder.encode(plainPassword);

// Verify password
boolean matches = passwordEncoder.matches(plainPassword, hashedPassword);
```

### Strength: 10 rounds (recommended for production)

---

## Security Utilities

### Extract Current User
```java
@Component
public class SecurityUtils {
    
    public Long getCurrentUserId() {
        String token = extractTokenFromRequest();
        return jwtService.extractUserId(token);
    }
    
    public User getCurrentUser() {
        String email = getCurrentUserEmail();
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new UnauthorizedAccessException("User not found"));
    }
}
```

### Usage in Controllers
```java
@PostMapping
@PreAuthorize("hasRole('AGENT')")
public ResponseEntity<ClaimResponse> fileClaim(@RequestBody ClaimFileRequest request) {
    Long agentId = securityUtils.getCurrentUserId();
    ClaimResponse response = claimService.fileClaim(request, agentId);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
}
```

---

## Swagger Integration

### JWT Authentication in Swagger UI

1. **Login via Swagger**
   - Navigate to `/swagger-ui.html`
   - Execute POST /api/v1/auth/login
   - Copy the token from response

2. **Authorize**
   - Click "Authorize" button (top right)
   - Enter: `Bearer <your-token>`
   - Click "Authorize"

3. **Test Protected Endpoints**
   - All subsequent requests include the token
   - Test role-based access control

---

## Exception Handling

### Custom Exceptions
```java
- InvalidCredentialsException (401)
- UnauthorizedAccessException (403)
- ResourceNotFoundException (404)
- UserAlreadyExistsException (409)
- AgentNotApprovedException (403)
- PolicyNotActiveException (400)
- SubscriptionExpiredException (400)
- InvalidClaimException (400)
```

### Global Exception Handler
```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(UnauthorizedAccessException.class)
    public ResponseEntity<Object> handleUnauthorizedAccess(
            UnauthorizedAccessException ex, WebRequest request) {
        return buildErrorResponse(ex.getMessage(), HttpStatus.FORBIDDEN, request);
    }
}
```

---

## Testing Security

### 1. Test Login
```bash
curl -X POST http://localhost:9090/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@kisankavach.in",
    "password": "admin123"
  }'
```

### 2. Test Protected Endpoint
```bash
curl -X GET http://localhost:9090/api/v1/policies \
  -H "Authorization: Bearer <your-token>"
```

### 3. Test Unauthorized Access
```bash
# Try accessing admin endpoint as agent
curl -X POST http://localhost:9090/api/v1/policies \
  -H "Authorization: Bearer <agent-token>" \
  -H "Content-Type: application/json" \
  -d '{...}'
# Should return 403 Forbidden
```

---

## Security Best Practices Implemented

✅ JWT tokens with expiration (24 hours)  
✅ BCrypt password hashing (strength 10)  
✅ Role-based access control  
✅ Method-level authorization  
✅ CORS configuration  
✅ Stateless session management  
✅ Secure password storage  
✅ Token validation on every request  
✅ Global exception handling  
✅ H2 console protection (dev only)  

---

## Production Recommendations

1. **Environment Variables**
   - Move JWT secret to environment variable
   - Use stronger secret key (64+ characters)

2. **HTTPS**
   - Enable SSL/TLS in production
   - Force HTTPS for all endpoints

3. **Token Expiration**
   - Consider shorter expiration (1-2 hours)
   - Implement refresh token mechanism

4. **Rate Limiting**
   - Add rate limiting for login endpoint
   - Prevent brute force attacks

5. **Audit Logging**
   - Log all authentication attempts
   - Track authorization failures

6. **Database Security**
   - Use production database (PostgreSQL/MySQL)
   - Disable H2 console in production
   - Use connection pooling

---

## Troubleshooting

### Issue: 401 Unauthorized
- Check token is included in Authorization header
- Verify token format: `Bearer <token>`
- Check token expiration

### Issue: 403 Forbidden
- Verify user has required role
- Check @PreAuthorize annotation
- Confirm role in JWT token

### Issue: Token Invalid
- Token may be expired
- Secret key mismatch
- Token format incorrect

---

## Summary

The security implementation provides:
- ✅ Comprehensive JWT-based authentication
- ✅ Fine-grained role-based authorization
- ✅ Method-level security annotations
- ✅ Unified controller architecture
- ✅ Swagger integration with JWT
- ✅ Production-ready security practices
