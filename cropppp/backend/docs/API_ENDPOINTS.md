# Kisan Kavach API Endpoints

Complete API documentation with JWT-based authentication and role-based access control.

## Base URL
```
http://localhost:9090/api/v1
```

## Authentication

All endpoints except `/auth/**` require JWT token in Authorization header:
```
Authorization: Bearer <your-jwt-token>
```

---

## 1. Authentication Endpoints

### POST /auth/login
**Description:** User login  
**Access:** Public  
**Request Body:**
```json
{
  "email": "admin@kisankavach.in",
  "password": "admin123"
}
```
**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "admin@kisankavach.in",
  "role": "ADMIN",
  "userId": 1,
  "fullName": "System Administrator"
}
```

### POST /auth/register/agent
**Description:** Agent registration (pending approval)  
**Access:** Public  
**Request Body:**
```json
{
  "email": "agent@gmail.com",
  "password": "password123",
  "fullName": "John Doe",
  "phone": "+91-9876543210",
  "aadhaarNumber": "123456789012",
  "address": "123 Main St, City",
  "territory": "North Region",
  "experienceYears": 5
}
```

---

## 2. User Management Endpoints

### GET /users/agents/pending
**Description:** Get all pending agents  
**Access:** ADMIN only  
**Response:** Array of AgentResponse

### PUT /users/agents/{agentId}/approve
**Description:** Approve agent application  
**Access:** ADMIN only  
**Response:** AgentResponse

### PUT /users/agents/{agentId}/reject
**Description:** Reject agent application  
**Access:** ADMIN only  
**Response:** 204 No Content

### POST /users/claim-officers
**Description:** Register new claim officer  
**Access:** ADMIN only  
**Request Body:**
```json
{
  "email": "officer@kisankavach.in",
  "password": "password123",
  "fullName": "Jane Smith",
  "phone": "+91-9876543211"
}
```

### GET /users/claim-officers
**Description:** Get all claim officers  
**Access:** ADMIN only  
**Response:** Array of UserResponse

### POST /users/farmers
**Description:** Onboard new farmer  
**Access:** AGENT only  
**Request Body:**
```json
{
  "email": "farmer@gmail.com",
  "password": "password123",
  "fullName": "Ramesh Kumar",
  "phone": "+91-9876543212",
  "aadhaarNumber": "987654321012",
  "address": "Village, District",
  "landSizeAcres": 5.5
}
```

### GET /users/farmers
**Description:** Get all farmers assigned to logged-in agent  
**Access:** AGENT only  
**Response:** Array of FarmerResponse

---

## 3. Policy Endpoints

### GET /policies
**Description:** Get all active policies  
**Access:** ADMIN, AGENT, CLAIM_OFFICER  
**Response:** Array of PolicyResponse

### GET /policies/all
**Description:** Get all policies including inactive  
**Access:** ADMIN only  
**Response:** Array of PolicyResponse

### GET /policies/{policyId}
**Description:** Get policy by ID  
**Access:** ADMIN, AGENT, CLAIM_OFFICER  
**Response:** PolicyResponse

### GET /policies/search?cropType={cropType}
**Description:** Search policies by crop type  
**Access:** ADMIN, AGENT, CLAIM_OFFICER  
**Response:** Array of PolicyResponse

### POST /policies
**Description:** Create new policy  
**Access:** ADMIN only  
**Request Body:**
```json
{
  "policyCode": "KK-TEST-001",
  "policyName": "Test Policy",
  "cropType": "Rice",
  "coverageAmount": 50000.00,
  "premiumPercentage": 3.5,
  "description": "Test policy description",
  "termsConditions": "Terms and conditions"
}
```

### PUT /policies/{policyId}
**Description:** Update existing policy  
**Access:** ADMIN only  
**Request Body:** Same as POST /policies

### DELETE /policies/{policyId}
**Description:** Soft delete (deactivate) policy  
**Access:** ADMIN only  
**Response:** 204 No Content

### PUT /policies/{policyId}/activate
**Description:** Reactivate deactivated policy  
**Access:** ADMIN only  
**Response:** 204 No Content

---

## 4. Subscription Endpoints

### POST /subscriptions
**Description:** Create policy subscription (sell policy)  
**Access:** AGENT only  
**Request Body:**
```json
{
  "farmerId": 3,
  "policyId": 1,
  "startDate": "2024-01-01",
  "endDate": "2024-12-31"
}
```

### GET /subscriptions/agent
**Description:** Get all subscriptions sold by logged-in agent  
**Access:** AGENT only  
**Response:** Array of SubscriptionResponse

### GET /subscriptions/{subscriptionId}
**Description:** Get subscription by ID  
**Access:** AGENT, ADMIN, CLAIM_OFFICER  
**Response:** SubscriptionResponse

### GET /subscriptions/farmer/{farmerId}
**Description:** Get all subscriptions for a farmer  
**Access:** AGENT, ADMIN, CLAIM_OFFICER  
**Response:** Array of SubscriptionResponse

### GET /subscriptions
**Description:** Get all subscriptions in system  
**Access:** ADMIN only  
**Response:** Array of SubscriptionResponse

---

## 5. Claim Endpoints

### POST /claims
**Description:** File insurance claim  
**Access:** AGENT only  
**Request Body:**
```json
{
  "subscriptionId": 1,
  "claimAmount": 25000.00,
  "damageType": "FLOOD",
  "damageDescription": "Heavy rainfall caused flooding",
  "damageDate": "2024-08-15",
  "incidentLocation": "Field 1, Village"
}
```

### GET /claims/agent
**Description:** Get all claims filed by logged-in agent  
**Access:** AGENT only  
**Response:** Array of ClaimResponse

### GET /claims/pending
**Description:** Get all pending claims  
**Access:** CLAIM_OFFICER only  
**Response:** Array of ClaimResponse

### GET /claims/{claimId}
**Description:** Get claim by ID  
**Access:** CLAIM_OFFICER, ADMIN, AGENT  
**Response:** ClaimResponse

### GET /claims/status/{status}
**Description:** Get claims by status  
**Access:** CLAIM_OFFICER, ADMIN  
**Path Parameters:** status = PENDING | UNDER_REVIEW | APPROVED | REJECTED | PAID  
**Response:** Array of ClaimResponse

### GET /claims/farmer/{farmerId}
**Description:** Get all claims for a farmer  
**Access:** AGENT, ADMIN, CLAIM_OFFICER  
**Response:** Array of ClaimResponse

### GET /claims
**Description:** Get all claims in system  
**Access:** ADMIN, CLAIM_OFFICER  
**Response:** Array of ClaimResponse

### PUT /claims/{claimId}/review
**Description:** Mark claim as under review  
**Access:** CLAIM_OFFICER only  
**Request Body:**
```json
{
  "reviewNotes": "Reviewing claim documents"
}
```

### PUT /claims/{claimId}/approve
**Description:** Approve claim and process payment  
**Access:** CLAIM_OFFICER only  
**Request Body:**
```json
{
  "reviewNotes": "Claim approved after verification",
  "approvedAmount": 25000.00
}
```

### PUT /claims/{claimId}/reject
**Description:** Reject claim with reason  
**Access:** CLAIM_OFFICER only  
**Request Body:**
```json
{
  "rejectionReason": "Insufficient documentation"
}
```

---

## Role-Based Access Summary

| Endpoint | ADMIN | AGENT | CLAIM_OFFICER | FARMER |
|----------|-------|-------|---------------|--------|
| POST /auth/login | ✓ | ✓ | ✓ | ✓ |
| POST /auth/register/agent | ✓ (public) | ✓ (public) | ✓ (public) | ✓ (public) |
| **User Management** |
| GET /users/agents/pending | ✓ | ✗ | ✗ | ✗ |
| PUT /users/agents/{id}/approve | ✓ | ✗ | ✗ | ✗ |
| POST /users/claim-officers | ✓ | ✗ | ✗ | ✗ |
| POST /users/farmers | ✗ | ✓ | ✗ | ✗ |
| GET /users/farmers | ✗ | ✓ | ✗ | ✗ |
| **Policies** |
| GET /policies | ✓ | ✓ | ✓ | ✗ |
| POST /policies | ✓ | ✗ | ✗ | ✗ |
| PUT /policies/{id} | ✓ | ✗ | ✗ | ✗ |
| DELETE /policies/{id} | ✓ | ✗ | ✗ | ✗ |
| **Subscriptions** |
| POST /subscriptions | ✗ | ✓ | ✗ | ✗ |
| GET /subscriptions | ✓ | ✗ | ✗ | ✗ |
| GET /subscriptions/agent | ✗ | ✓ | ✗ | ✗ |
| **Claims** |
| POST /claims | ✗ | ✓ | ✗ | ✗ |
| GET /claims/agent | ✗ | ✓ | ✗ | ✗ |
| GET /claims/pending | ✗ | ✗ | ✓ | ✗ |
| PUT /claims/{id}/approve | ✗ | ✗ | ✓ | ✗ |
| PUT /claims/{id}/reject | ✗ | ✗ | ✓ | ✗ |
| GET /claims | ✓ | ✗ | ✓ | ✗ |

---

## Error Responses

All endpoints return standard error responses:

```json
{
  "timestamp": "2024-03-09T18:00:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid email or password",
  "path": "/api/v1/auth/login"
}
```

**Common HTTP Status Codes:**
- 200: Success
- 201: Created
- 204: No Content
- 400: Bad Request
- 401: Unauthorized
- 403: Forbidden
- 404: Not Found
- 409: Conflict
- 500: Internal Server Error

---

## Swagger UI

Access interactive API documentation at:
```
http://localhost:9090/swagger-ui.html
```

## H2 Console

Access database console at:
```
http://localhost:9090/h2-console
JDBC URL: jdbc:h2:file:./data/kisankavach
Username: sa
Password: (leave empty)
```
