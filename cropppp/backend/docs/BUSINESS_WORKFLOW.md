# Kisan Kavach - Business Workflow & Architecture

## 🎯 Business Flow

### 1. Agent Registration & Onboarding
```
Agent applies to work with company
    ↓
Admin reviews application
    ↓
Admin approves/rejects agent
    ↓
Approved agent receives credentials
    ↓
Agent can now onboard farmers
```

### 2. Farmer Onboarding (by Agent)
```
Farmer visits agent (cannot use website)
    ↓
Agent registers farmer in system
    ↓
Agent explains insurance policies
    ↓
Farmer selects policy
    ↓
Agent completes purchase on behalf of farmer
    ↓
Farmer receives policy confirmation
```

### 3. Claim Filing (by Agent on behalf of Farmer)
```
Farmer experiences crop damage
    ↓
Farmer contacts assigned agent
    ↓
Agent visits farm for assessment
    ↓
Agent files claim on behalf of farmer
    ↓
Agent uploads damage photos/documents
    ↓
Claim submitted to Claims Officer
```

### 4. Claim Review & Approval (by Claims Officer)
```
Claims Officer receives claim request
    ↓
Reviews claim details & documents
    ↓
Verifies farmer, agent, policy details
    ↓
Assesses damage evidence
    ↓
Approves/Rejects claim with notes
    ↓
If approved → Payment processed
    ↓
Farmer receives payment
```

---

## 🏗️ Enterprise Architecture

### Layered Architecture
```
┌─────────────────────────────────────┐
│     Presentation Layer              │
│  (Controllers - REST API)           │
├─────────────────────────────────────┤
│     Service Layer                   │
│  (Business Logic)                   │
├─────────────────────────────────────┤
│     Repository Layer                │
│  (Data Access)                      │
├─────────────────────────────────────┤
│     Domain Layer                    │
│  (Entities, DTOs, Enums)           │
└─────────────────────────────────────┘
```

### Package Structure
```
org.kisankavach.insurance/
├── config/                    # Configuration classes
│   ├── security/             # Security configuration
│   ├── database/             # Database configuration
│   └── application/          # Application configuration
├── domain/                    # Domain layer
│   ├── entity/               # JPA entities
│   ├── enums/                # Enumerations
│   └── valueobject/          # Value objects
├── dto/                       # Data Transfer Objects
│   ├── request/              # Request DTOs
│   ├── response/             # Response DTOs
│   └── mapper/               # DTO mappers
├── repository/                # Data access layer
├── service/                   # Business logic layer
│   ├── impl/                 # Service implementations
│   └── specification/        # Query specifications
├── controller/                # REST API controllers
│   ├── admin/                # Admin endpoints
│   ├── agent/                # Agent endpoints
│   ├── claim/                # Claim endpoints
│   └── auth/                 # Authentication endpoints
├── exception/                 # Exception handling
│   ├── custom/               # Custom exceptions
│   └── handler/              # Global exception handler
├── security/                  # Security components
│   ├── jwt/                  # JWT utilities
│   └── userdetails/          # User details service
├── util/                      # Utility classes
│   ├── validator/            # Validators
│   └── helper/               # Helper classes
└── audit/                     # Audit logging
```

---

## 📊 Database Schema (Simplified & Clean)

### Core Tables (8 Essential Tables)

#### 1. users
```sql
user_id (PK)
email (unique)
password_hash
role (ADMIN, AGENT, FARMER, CLAIM_OFFICER)
status (ACTIVE, PENDING, SUSPENDED, REJECTED)
full_name
phone
created_at
updated_at
```

#### 2. agent_profiles
```sql
agent_profile_id (PK)
user_id (FK -> users, unique)
aadhaar_number
address
territory
experience_years
approval_date
approved_by (FK -> users)
created_at
updated_at
```

#### 3. farmer_profiles
```sql
farmer_profile_id (PK)
user_id (FK -> users, unique)
aadhaar_number
address
land_size_acres
assigned_agent_id (FK -> users)
onboarded_by (FK -> users)
onboarded_date
created_at
updated_at
```

#### 4. policies
```sql
policy_id (PK)
policy_code (unique)
policy_name
crop_type
coverage_amount
premium_percentage
description
terms_conditions
is_active
created_by (FK -> users)
created_at
updated_at
```

#### 5. policy_subscriptions
```sql
subscription_id (PK)
farmer_id (FK -> users)
policy_id (FK -> policies)
agent_id (FK -> users)
subscription_date
start_date
end_date
premium_paid
payment_status (PAID, PENDING)
status (ACTIVE, EXPIRED, CANCELLED)
created_at
updated_at
```

#### 6. claims
```sql
claim_id (PK)
claim_number (unique, auto-generated)
subscription_id (FK -> policy_subscriptions)
farmer_id (FK -> users)
filed_by_agent_id (FK -> users)
claim_amount
damage_type (FLOOD, DROUGHT, PEST, FIRE, STORM, OTHER)
damage_description
damage_date
incident_location
filed_date
status (PENDING, UNDER_REVIEW, APPROVED, REJECTED, PAID)
reviewed_by (FK -> users)
reviewed_date
review_notes
rejection_reason
approved_amount
payment_date
payment_reference
created_at
updated_at
```

#### 7. claim_documents
```sql
document_id (PK)
claim_id (FK -> claims)
document_type (DAMAGE_PHOTO, FIELD_REPORT, CERTIFICATE)
document_name
document_url
file_size
uploaded_by (FK -> users)
uploaded_at
```

#### 8. audit_logs
```sql
log_id (PK)
user_id (FK -> users)
action (CREATE, UPDATE, DELETE, APPROVE, REJECT)
entity_type (USER, CLAIM, POLICY, SUBSCRIPTION)
entity_id
description
ip_address
created_at
```

---

## 🔐 Security & Access Control

### Role-Based Permissions

#### ADMIN
- ✅ Approve/reject agent applications
- ✅ Manage all users
- ✅ Create/manage policies
- ✅ View all claims
- ✅ Access audit logs
- ✅ System configuration

#### AGENT
- ✅ Register farmers
- ✅ Sell policies to farmers
- ✅ File claims on behalf of farmers
- ✅ Upload claim documents
- ✅ View assigned farmers
- ✅ View claims filed by them
- ❌ Cannot approve claims
- ❌ Cannot access other agents' data

#### FARMER
- ✅ View own policies
- ✅ View own claims
- ✅ Contact assigned agent
- ❌ Cannot file claims directly (agent does it)
- ❌ Cannot purchase policies directly (agent does it)

#### CLAIM_OFFICER
- ✅ View all pending claims
- ✅ Review claim details & documents
- ✅ Approve/reject claims
- ✅ Add review notes
- ✅ Process payments
- ❌ Cannot create policies
- ❌ Cannot manage users

---

## 🎨 Naming Conventions

### Classes
- **Entities**: `User`, `Claim`, `Policy` (singular, PascalCase)
- **DTOs**: `CreateClaimRequest`, `ClaimResponse` (descriptive, PascalCase)
- **Services**: `ClaimService`, `AgentService` (singular, PascalCase)
- **Controllers**: `ClaimController`, `AgentController` (singular, PascalCase)
- **Repositories**: `ClaimRepository`, `UserRepository` (singular, PascalCase)

### Methods
- **CRUD**: `create()`, `findById()`, `update()`, `delete()`
- **Business Logic**: `approveAgent()`, `fileClaimForFarmer()`, `reviewClaim()`
- **Queries**: `findPendingClaims()`, `findFarmersByAgent()`
- **Validation**: `validateClaimEligibility()`, `isAgentActive()`

### Variables
- **camelCase**: `claimId`, `farmerProfile`, `subscriptionDate`
- **Constants**: `MAX_CLAIM_AMOUNT`, `DEFAULT_POLICY_DURATION`
- **Boolean**: `isActive`, `hasPermission`, `canApprove`

### Database
- **Tables**: `users`, `claims`, `policy_subscriptions` (plural, snake_case)
- **Columns**: `user_id`, `created_at`, `full_name` (snake_case)
- **Foreign Keys**: `FK_claims_farmer_id`, `FK_subscriptions_policy_id`
- **Indexes**: `IDX_claims_status`, `IDX_users_email`

---

## 📋 API Endpoint Structure

### Authentication
```
POST   /api/v1/auth/login
POST   /api/v1/auth/register/agent
POST   /api/v1/auth/logout
POST   /api/v1/auth/refresh-token
```

### Admin - Agent Management
```
GET    /api/v1/admin/agents/pending
PUT    /api/v1/admin/agents/{id}/approve
PUT    /api/v1/admin/agents/{id}/reject
GET    /api/v1/admin/agents
```

### Agent - Farmer Management
```
POST   /api/v1/agent/farmers
GET    /api/v1/agent/farmers
GET    /api/v1/agent/farmers/{id}
PUT    /api/v1/agent/farmers/{id}
```

### Agent - Policy Sales
```
GET    /api/v1/agent/policies
POST   /api/v1/agent/subscriptions
GET    /api/v1/agent/subscriptions
```

### Agent - Claim Filing
```
POST   /api/v1/agent/claims
POST   /api/v1/agent/claims/{id}/documents
GET    /api/v1/agent/claims
GET    /api/v1/agent/claims/{id}
```

### Claim Officer - Claim Review
```
GET    /api/v1/claims/pending
GET    /api/v1/claims/{id}
PUT    /api/v1/claims/{id}/review
PUT    /api/v1/claims/{id}/approve
PUT    /api/v1/claims/{id}/reject
```

---

## 🔄 Transaction Management

### Critical Transactions
1. **Policy Subscription**: Atomic (farmer + subscription + payment)
2. **Claim Approval**: Atomic (claim status + payment + notification)
3. **Agent Approval**: Atomic (user status + agent profile + notification)

### Rollback Scenarios
- Payment failure → Rollback subscription
- Document upload failure → Rollback claim creation
- Validation failure → Rollback entire transaction

---

## 📊 Performance Optimization

### Database Indexes
```sql
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role_status ON users(role, status);
CREATE INDEX idx_claims_status ON claims(status);
CREATE INDEX idx_claims_farmer_id ON claims(farmer_id);
CREATE INDEX idx_claims_agent_id ON claims(filed_by_agent_id);
CREATE INDEX idx_subscriptions_farmer ON policy_subscriptions(farmer_id);
CREATE INDEX idx_subscriptions_agent ON policy_subscriptions(agent_id);
```

### Caching Strategy
- Policy catalog (rarely changes)
- User roles & permissions
- Active agent list
- Claim statistics

### Query Optimization
- Use pagination for large datasets
- Fetch only required fields
- Use JOIN FETCH for associations
- Implement query specifications

---

## 🧪 Testing Strategy

### Unit Tests
- Service layer business logic
- Validation logic
- Utility methods

### Integration Tests
- Controller endpoints
- Repository queries
- Transaction management

### End-to-End Tests
- Complete workflows
- Agent onboarding farmer
- Claim filing and approval
- Policy subscription

---

## 📝 Documentation Standards

### Code Comments
```java
/**
 * Files a claim on behalf of a farmer.
 * 
 * @param farmerId The ID of the farmer
 * @param agentId The ID of the agent filing the claim
 * @param request The claim details
 * @return The created claim
 * @throws FarmerNotFoundException if farmer not found
 * @throws AgentNotAuthorizedException if agent not assigned to farmer
 */
```

### API Documentation
- Swagger/OpenAPI 3.0
- Request/response examples
- Error codes and messages
- Authentication requirements

---

## 🚀 Deployment Considerations

### Environment Profiles
- `dev` - Development
- `test` - Testing
- `staging` - Pre-production
- `prod` - Production

### Configuration Management
- Externalized configuration
- Environment variables
- Secrets management
- Feature flags

### Monitoring & Logging
- Application logs (SLF4J + Logback)
- Audit logs (database)
- Performance metrics
- Error tracking

---

This architecture ensures:
✅ Clean separation of concerns
✅ Scalable and maintainable
✅ Secure and auditable
✅ Testable and documented
✅ Production-ready
