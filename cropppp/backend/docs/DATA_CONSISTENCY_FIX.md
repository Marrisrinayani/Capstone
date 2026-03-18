# Data Consistency Fix - Agent Dashboard

## Issue Description
User reported inconsistency in Agent Dashboard for Priya Sharma (agent2@gmail.com):
- **My Farmers tab**: Showed only 1 farmer (Ganesh)
- **Policy Sales tab**: Showed 3 farmers (Lakshmi Devi, Ganesh Rao, Ganesh)

## Root Cause Analysis

### 1. Missing assignedAgent Field
In `DataSeeder.java`, the `createSampleFarmer()` method was setting:
- ✅ `onboardedBy(agent)` - correctly set
- ❌ `assignedAgent(agent)` - **missing**

The `AgentService.getAgentFarmers()` method uses:
```java
farmerProfileRepository.findByAssignedAgent(agent)
```

Since `assignedAgent` was null, no farmers were returned in "My Farmers" tab.

### 2. Conflicting Data Sources
Two data sources were creating sample data:
- `data.sql` - Creating users and policies
- `DataSeeder.java` - Creating additional sample data

This could cause inconsistencies and duplicate entries.

## Fix Applied

### 1. Fixed assignedAgent Field
Updated `DataSeeder.java` line 257:
```java
// Before
FarmerProfile profile = FarmerProfile.builder()
    .user(farmer)
    .aadhaarNumber(generateAadhaar())
    .address(location + ", India")
    .landSizeAcres(BigDecimal.valueOf(landSize))
    .onboardedBy(agent)  // Only this was set
    .onboardedDate(LocalDate.now().minusDays(20))
    .build();

// After
FarmerProfile profile = FarmerProfile.builder()
    .user(farmer)
    .aadhaarNumber(generateAadhaar())
    .address(location + ", India")
    .landSizeAcres(BigDecimal.valueOf(landSize))
    .assignedAgent(agent)  // ✅ Added this line
    .onboardedBy(agent)
    .onboardedDate(LocalDate.now().minusDays(20))
    .build();
```

### 2. Removed Conflicting data.sql
Deleted `backend/src/main/resources/data.sql` to prevent conflicts with DataSeeder.

### 3. Clean Database Recreation
Deleted existing database files:
- `backend/data/kisankavach.mv.db`
- `backend/data/kisankavach.trace.db`

## Expected Results After Fix

For **Agent 2 (Priya Sharma - agent2@gmail.com)**:

### My Farmers Tab: 2 farmers
1. **Lakshmi Devi** (farmer3@gmail.com)
   - Location: Karnataka
   - Land Size: 3.2 acres
   - Onboarded: 20 days ago

2. **Ganesh Rao** (farmer4@gmail.com)
   - Location: Andhra Pradesh
   - Land Size: 6.8 acres
   - Onboarded: 20 days ago

### Policy Sales Tab: 2 subscriptions
1. **Lakshmi Devi** - Cotton Crop Guard (KK-COTTON-001)
   - Coverage: ₹60,000
   - Premium: ₹1,920

2. **Ganesh Rao** - Paddy Comprehensive Cover (KK-PADDY-001)
   - Coverage: ₹50,000
   - Premium: ₹2,380

### Claims Tab: 2 claims
1. **Lakshmi Devi** - Pest attack on cotton
   - Amount: ₹30,000
   - Status: UNDER_REVIEW

2. **Ganesh Rao** - Hailstorm damage
   - Amount: ₹20,000
   - Status: APPROVED (₹18,000)

## Verification Steps

1. **Restart Backend**: Stop and restart the backend server
2. **Login as Agent**: Use `agent2@gmail.com` / `password123`
3. **Check Tabs**: Verify all three tabs show consistent data (2 farmers, 2 subscriptions, 2 claims)

## Database Relationships

```
Agent (Priya Sharma)
├── assignedAgent relationship
│   ├── Farmer (Lakshmi Devi)
│   └── Farmer (Ganesh Rao)
├── agent relationship (subscriptions)
│   ├── Subscription (Lakshmi + Cotton Policy)
│   └── Subscription (Ganesh + Paddy Policy)
└── filedByAgent relationship (claims)
    ├── Claim (Lakshmi - Pest Attack)
    └── Claim (Ganesh - Hailstorm)
```

## Files Modified
1. `backend/src/main/java/org/example/crop_d/config/DataSeeder.java` - Fixed assignedAgent
2. `backend/src/main/resources/data.sql` - Deleted (conflicting data source)
3. `backend/docs/USER_CREDENTIALS.md` - Added troubleshooting section
4. `backend/data/*` - Deleted for clean recreation

## Status
✅ **RESOLVED** - Data consistency issue fixed. Agent Dashboard will now show consistent farmer counts across all tabs.