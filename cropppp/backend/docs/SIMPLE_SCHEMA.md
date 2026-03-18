# Simple Insurance App Schema

## 🎯 Core Workflow

1. **Agent Registration** → Admin approves → Agent can work
2. **Farmer Onboarding** → Agent registers farmer → Farmer assigned to agent
3. **Policy Purchase** → Agent sells policy to farmer
4. **Claim Filing** → Agent files claim for farmer with documents
5. **Claim Review** → Claims Officer reviews and approves/rejects

---

## 📊 Database Schema (7 Essential Tables)

### 1. users
Core user table for all roles
```
- user_id (PK)
- email (unique)
- password_hash
- role (ADMIN, AGENT, FARMER, CLAIM_OFFICER)
- status (ACTIVE, PENDING, SUSPENDED, REJECTED)
- full_name
- phone
- created_at, updated_at
```

### 2. agent_profiles
Extended info for agents
```
- agent_profile_id (PK)
- user_id (FK -> users, unique)
- aadhaar_number
- address
- territory
- experience_years
- approval_date
- approved_by (FK -> users)
- created_at, updated_at
```

### 3. farmer_profiles
Extended info for farmers
```
- farmer_profile_id (PK)
- user_id (FK -> users, unique)
- aadhaar_number
- address
- land_size_acres
- assigned_agent_id (FK -> users)
- onboarded_by (FK -> users)
- onboarded_date
- created_at, updated_at
```

### 4. policies
Insurance product catalog
```
- policy_id (PK)
- policy_code (unique)
- policy_name
- crop_type
- coverage_amount
- premium_percentage
- description
- terms_conditions
- is_active
- created_by (FK -> users)
- created_at, updated_at
```

### 5. policy_subscriptions
Farmer's policy purchases
```
- subscription_id (PK)
- farmer_id (FK -> users)
- policy_id (FK -> policies)
- agent_id (FK -> users)
- subscription_date
- start_date, end_date
- premium_paid
- payment_status (PAID, PENDING, FAILED)
- status (ACTIVE, EXPIRED, CANCELLED)
- created_at, updated_at
```

### 6. claims
Insurance claims filed by agents
```
- claim_id (PK)
- claim_number (unique)
- subscription_id (FK -> policy_subscriptions)
- farmer_id (FK -> users)
- filed_by_agent_id (FK -> users)
- claim_amount
- damage_type (FLOOD, DROUGHT, PEST, FIRE, STORM, HAIL, DISEASE, OTHER)
- damage_description
- damage_date
- incident_location
- filed_date
- status (PENDING, UNDER_REVIEW, APPROVED, REJECTED, PAID)
- reviewed_by (FK -> users)
- reviewed_date
- review_notes
- rejection_reason
- approved_amount
- payment_date
- payment_reference
- updated_at
```

### 7. claim_documents
Supporting documents for claims
```
- document_id (PK)
- claim_id (FK -> claims)
- document_type (DAMAGE_PHOTO, FIELD_REPORT, CERTIFICATE, WEATHER_REPORT, OTHER)
- document_name
- document_url
- file_size
- uploaded_by (FK -> users)
- uploaded_at
```

---

## 🔐 User Roles

### ADMIN
- Approve/reject agent applications
- Create policies
- View all data

### AGENT
- Register farmers
- Sell policies to farmers
- File claims for farmers
- Upload claim documents

### FARMER
- View own policies
- View own claims
- (Cannot directly interact with system - agent does everything)

### CLAIM_OFFICER
- Review pending claims
- Approve/reject claims
- Add review notes
- Process payments

---

## 📋 Enumerations

### UserRole
- ADMIN
- AGENT
- FARMER
- CLAIM_OFFICER

### UserStatus
- ACTIVE
- PENDING
- SUSPENDED
- REJECTED

### SubscriptionStatus
- ACTIVE
- EXPIRED
- CANCELLED

### PaymentStatus
- PENDING
- PAID
- FAILED

### ClaimStatus
- PENDING
- UNDER_REVIEW
- APPROVED
- REJECTED
- PAID

### DamageType
- FLOOD
- DROUGHT
- PEST
- FIRE
- STORM
- HAIL
- DISEASE
- OTHER

### DocumentType
- DAMAGE_PHOTO
- FIELD_REPORT
- CERTIFICATE
- WEATHER_REPORT
- OTHER

---

## 🔄 Relationships

```
User (AGENT) ──→ AgentProfile (1:1)
User (FARMER) ──→ FarmerProfile (1:1)
User (AGENT) ──→ FarmerProfile.assignedAgent (1:N)
User (AGENT) ──→ PolicySubscription.agent (1:N)
User (FARMER) ──→ PolicySubscription.farmer (1:N)
Policy ──→ PolicySubscription (1:N)
PolicySubscription ──→ Claim (1:N)
User (AGENT) ──→ Claim.filedByAgent (1:N)
User (CLAIM_OFFICER) ──→ Claim.reviewedBy (1:N)
Claim ──→ ClaimDocument (1:N)
```

---

## ✅ What's Included

✅ User authentication (JWT)
✅ Agent registration & approval
✅ Farmer onboarding by agents
✅ Policy catalog
✅ Policy purchases by agents
✅ Claim filing by agents
✅ Document upload
✅ Claim review by officers
✅ Payment tracking

---

## ❌ What's NOT Included (Simplified)

❌ Audit logs
❌ Notifications
❌ Complex payment processing
❌ Multi-stage claim reviews
❌ Separate role table
❌ User profile separation

---

## 🚀 Next Steps

1. Delete old services and controllers
2. Create new repositories for 7 tables
3. Create new services matching workflow
4. Create new controllers with clean APIs
5. Create DTOs for requests/responses
6. Add seed data
7. Test complete workflow
