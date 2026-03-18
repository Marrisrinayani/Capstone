# Backend Reorganization Status

## ✅ Completed

### 1. Directory Structure
```
✅ backend/
   ├── src/              # Moved from root
   ├── target/           # Moved from root
   ├── .mvn/             # Moved from root
   ├── pom.xml           # Moved from root
   ├── mvnw, mvnw.cmd    # Moved from root
   ├── data/             # Moved from root
   ├── Crop.iml          # Moved from root
   ├── docs/             # Backend documentation
   └── README.md         # Backend guide

✅ docs/                 # Project-level documentation

✅ frontend/             # Unchanged

✅ Root files:
   ├── README.md         # Project overview
   ├── .gitignore        # Updated paths
   └── .gitattributes    # Unchanged
```

### 2. Documentation Organized
- Backend docs → `backend/docs/`
- Project docs → `docs/`
- Root README created
- Backend README created

### 3. .gitignore Updated
- Updated paths for backend/target
- Updated paths for backend/data
- Added frontend/node_modules
- Added frontend/dist

## ⚠️ Pending Issues

### Compilation Errors (50 errors)
The new entity structure (Role, User, UserProfile, PolicyAssignment, Claim, etc.) has been created, but the services and controllers are still using the old structure.

### Issues to Fix:

#### 1. User Entity Changes
**Old:**
```java
- user.getName()
- user.getPhone()
- user.getAddress()
- user.getAadhaarNumber()
- user.getRole() returns UserRole enum
- user.getStatus() returns UserStatus enum
- user.setAssignedAgentId()
```

**New:**
```java
- user.getProfile().getFullName()
- user.getProfile().getPhone()
- user.getProfile().getAddress()
- user.getProfile().getAadhaarNumber()
- user.getRole() returns Role entity
- user.getStatus() returns String
- Use AgentAssignment entity instead
```

#### 2. Role Entity Changes
**Old:**
```java
UserRole.ADMIN  // Enum
role.name()     // String method
```

**New:**
```java
Role entity with roleName field
role.getRoleName()  // String getter
```

#### 3. Claim Entity Changes
**Old:**
```java
claim.setPolicyPurchase()
claim.getClaimStatus() // Returns ClaimStatus enum
claim.setClaimStatus(ClaimStatus.PENDING)
claim.setReviewedBy(Long)
claim.setReviewedDate()
claim.setRejectionReason()
claim.setPaymentDate()
```

**New:**
```java
claim.setPolicyAssignment()
claim.getStatus() // Returns String
claim.setStatus("PENDING")
// Use ClaimReview entity for review data
// Use Payment entity for payment data
```

#### 4. Status Fields
**Old:** Enums (UserStatus, ClaimStatus)
**New:** Strings ("ACTIVE", "PENDING", "APPROVED", etc.)

## 🔧 Required Fixes

### Files Needing Updates:

1. **CustomUserDetailsService.java**
   - Update role.name() → role.getRoleName()

2. **UserService.java**
   - Update user field access to use UserProfile
   - Update role comparisons (Role entity vs UserRole enum)
   - Update status (String vs UserStatus enum)
   - Remove setAssignedAgentId, use AgentAssignment entity

3. **All Controllers** (Admin, Agent, Farmer, ClaimOfficer, Auth)
   - Update role comparisons
   - Update status comparisons
   - Update user field access

4. **ClaimService.java**
   - Update setPolicyPurchase → setPolicyAssignment
   - Update claim status (String vs enum)
   - Move review fields to ClaimReview entity
   - Move payment fields to Payment entity

5. **PolicyPurchaseService.java**
   - Update role comparisons
   - Update status comparisons

6. **AuthController.java**
   - Update role.name() → role.getRoleName()
   - Update user.getName() → user.getProfile().getFullName()
   - Update status comparisons

## 📋 Next Steps

### Option 1: Complete New Schema Migration
1. Update all services to use new entities
2. Update all controllers
3. Create new repositories for new entities
4. Update DTOs
5. Test compilation
6. Test application

### Option 2: Revert to Old Schema
1. Delete new entities (Role, UserProfile, PolicyAssignment, etc.)
2. Restore old entities (User with embedded fields)
3. Keep current services and controllers
4. Test compilation

### Option 3: Hybrid Approach
1. Keep User entity with embedded fields (no UserProfile)
2. Keep Role as enum (no Role entity)
3. Use new entities for Claim workflow (ClaimReview, ClaimDocument, Payment)
4. Minimal changes to existing code

## 🎯 Recommendation

**Option 3: Hybrid Approach** is recommended because:
- Minimal disruption to working code
- Adds new features (claim workflow, documents, payments)
- Easier to test and deploy
- Can migrate to full new schema later

## 📝 Commands

### From Backend Directory
```bash
cd backend
./mvnw clean compile    # Test compilation
./mvnw spring-boot:run  # Run application
```

### From Project Root
```bash
cd backend && ./mvnw spring-boot:run
```

## 📊 Current Status

- **Directory Structure**: ✅ Complete
- **Documentation**: ✅ Complete
- **Compilation**: ❌ 50 errors
- **Application**: ❌ Cannot run
- **Database**: ✅ Seed data ready
- **Frontend**: ✅ Unchanged

## 🔗 Related Documentation

- [New Insurance Schema](./NEW_INSURANCE_SCHEMA.md)
- [Controller Updates](./CONTROLLER_UPDATE_COMPLETE.md)
- [Seed Data Reference](./SEED_DATA_REFERENCE.md)
- [Backend README](../README.md)
- [Project README](../../README.md)
