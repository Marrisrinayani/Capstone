# Kisan Kavach - Quick Start Guide

## 🚀 Start the Application

```bash
cd backend
./mvnw spring-boot:run
```

Application starts at: **http://localhost:9090**

---

## 📚 Access Documentation

- **Swagger UI:** http://localhost:9090/swagger-ui.html
- **H2 Console:** http://localhost:9090/h2-console
- **API Docs:** `backend/docs/API_ENDPOINTS.md`

---

## 🔐 Test Authentication

### 1. Login as Admin
```bash
curl -X POST http://localhost:9090/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@kisankavach.in",
    "password": "admin123"
  }'
```

**Copy the token from response!**

### 2. Use Token in Swagger
1. Open http://localhost:9090/swagger-ui.html
2. Click **"Authorize"** button (top right)
3. Enter: `Bearer <your-token>`
4. Click **"Authorize"**
5. Test any endpoint!

---

## 🎯 Quick Test Workflow

### Step 1: Admin Approves Agent
1. Register agent: POST `/api/v1/auth/register/agent`
2. Login as admin
3. View pending: GET `/api/v1/users/agents/pending`
4. Approve: PUT `/api/v1/users/agents/{id}/approve`

### Step 2: Agent Onboards Farmer
1. Login as agent (use approved agent credentials)
2. Onboard farmer: POST `/api/v1/users/farmers`

### Step 3: Agent Sells Policy
1. View policies: GET `/api/v1/policies`
2. Create subscription: POST `/api/v1/subscriptions`

### Step 4: Agent Files Claim
1. File claim: POST `/api/v1/claims`

### Step 5: Officer Reviews Claim
1. Login as claim officer
2. View pending: GET `/api/v1/claims/pending`
3. Approve: PUT `/api/v1/claims/{id}/approve`

---

## 📋 Default Credentials

| Role | Email | Password |
|------|-------|----------|
| Admin | admin@kisankavach.in | admin123 |
| Claim Officer | officer@kisankavach.in | admin123 |

---

## 🗂️ Controller Endpoints

| Controller | Path | Description |
|------------|------|-------------|
| Auth | `/api/v1/auth` | Login, Registration |
| User | `/api/v1/users` | User management |
| Policy | `/api/v1/policies` | Policy catalog |
| Subscription | `/api/v1/subscriptions` | Policy sales |
| Claim | `/api/v1/claims` | Claim management |

---

## 🔒 Role-Based Access

| Role | Can Do |
|------|--------|
| **ADMIN** | Approve agents, Register officers, Manage policies |
| **AGENT** | Onboard farmers, Sell policies, File claims |
| **CLAIM_OFFICER** | Review claims, Approve/Reject claims |

---

## 🛠️ H2 Database

**Access:** http://localhost:9090/h2-console

**Settings:**
- JDBC URL: `jdbc:h2:file:./data/kisankavach`
- Username: `sa`
- Password: (leave empty)

**Pre-loaded Data:**
- 2 Users (Admin, Claim Officer)
- 20 Insurance Policies

---

## 📖 Documentation Files

- `API_ENDPOINTS.md` - Complete API reference
- `SECURITY_IMPLEMENTATION.md` - Security guide
- `FINAL_IMPLEMENTATION_STATUS.md` - Implementation summary
- `BUSINESS_WORKFLOW.md` - Business process flow

---

## ✅ Verify Installation

```bash
# Check compilation
./mvnw clean compile

# Should see: BUILD SUCCESS
```

---

## 🐛 Troubleshooting

**Port 9090 already in use?**
```bash
# Change port in application.properties
server.port=8080
```

**Token expired?**
- Login again to get new token
- Token valid for 24 hours

**403 Forbidden?**
- Check user role matches endpoint requirement
- Verify token is included in Authorization header

---

## 📞 Support

For issues or questions, refer to:
- `backend/docs/` folder for detailed documentation
- Swagger UI for interactive API testing
- H2 Console for database inspection

---

**Happy Testing! 🎉**
