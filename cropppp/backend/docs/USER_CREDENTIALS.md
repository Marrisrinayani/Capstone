# Kisan Kavach - User Credentials

## Overview
This document contains all the login credentials for the Kisan Kavach system. These are seeded automatically when the application starts.

## 🔐 Admin & Staff Accounts

### Administrator
- **Email**: `admin@kisankavach.in`
- **Password**: `admin123`
- **Role**: ADMIN
- **Access**: Admin Dashboard - Full system management

### Claim Officer
- **Email**: `officer@kisankavach.in`
- **Password**: `admin123`
- **Role**: CLAIM_OFFICER
- **Access**: Claim Officer Dashboard - Review and approve claims

---

## 👨‍💼 Agent Accounts

### Agent 1 - Rajesh Kumar
- **Email**: `agent1@gmail.com`
- **Password**: `password123`
- **Role**: AGENT
- **Territory**: North Region
- **Experience**: 5 years
- **Phone**: +91-9876543220

### Agent 2 - Priya Sharma
- **Email**: `agent2@gmail.com`
- **Password**: `password123`
- **Role**: AGENT
- **Territory**: South Region
- **Experience**: 3 years
- **Phone**: +91-9876543221

### Agent 3 - Amit Singh
- **Email**: `agent3@gmail.com`
- **Password**: `password123`
- **Role**: AGENT
- **Territory**: East Region
- **Experience**: 7 years
- **Phone**: +91-9876543222

---

## 👨‍🌾 Farmer Accounts

### Farmer 1 - Ramesh Patil
- **Email**: `farmer1@gmail.com`
- **Password**: `password123`
- **Role**: FARMER
- **Location**: Maharashtra
- **Land Size**: 5.5 acres
- **Onboarded by**: Rajesh Kumar (agent1@gmail.com)
- **Phone**: +91-9876543230

### Farmer 2 - Suresh Kumar
- **Email**: `farmer2@gmail.com`
- **Password**: `password123`
- **Role**: FARMER
- **Location**: Punjab
- **Land Size**: 8.0 acres
- **Onboarded by**: Rajesh Kumar (agent1@gmail.com)
- **Phone**: +91-9876543231

### Farmer 3 - Lakshmi Devi
- **Email**: `farmer3@gmail.com`
- **Password**: `password123`
- **Role**: FARMER
- **Location**: Karnataka
- **Land Size**: 3.2 acres
- **Onboarded by**: Priya Sharma (agent2@gmail.com)
- **Phone**: +91-9876543232

### Farmer 4 - Ganesh Rao
- **Email**: `farmer4@gmail.com`
- **Password**: `password123`
- **Role**: FARMER
- **Location**: Andhra Pradesh
- **Land Size**: 6.8 acres
- **Onboarded by**: Priya Sharma (agent2@gmail.com)
- **Phone**: +91-9876543233

### Farmer 5 - Ravi Verma
- **Email**: `farmer5@gmail.com`
- **Password**: `password123`
- **Role**: FARMER
- **Location**: Uttar Pradesh
- **Land Size**: 4.5 acres
- **Onboarded by**: Amit Singh (agent3@gmail.com)
- **Phone**: +91-9876543234

---

## 🚪 Login Instructions

### For Admin & Staff (Internal Access)
1. Go to the landing page
2. Click on **"Internal Access"** card
3. Click **"Staff Login"** button
4. Use the admin or officer credentials above

### For Agents & Farmers (Public Access)
1. Go to the landing page
2. Click on **"Public Access"** card
3. Click **"Login"** button
4. Use any of the agent or farmer credentials above

---

## 📊 Sample Data Included

The system also includes:
- **20 Insurance Policies** (various crop types)
- **5 Policy Subscriptions** (farmers with active policies)
- **4 Sample Claims** (different statuses: Approved, Pending, Under Review)

### Sample Claims Status:
- **Ramesh Patil**: Flood damage claim - ₹25,000 → **APPROVED** (₹22,000)
- **Suresh Kumar**: Drought damage claim - ₹18,000 → **PENDING**
- **Lakshmi Devi**: Pest attack claim - ₹30,000 → **UNDER_REVIEW**
- **Ganesh Rao**: Hailstorm damage claim - ₹20,000 → **APPROVED** (₹18,000)

---

## 🔍 Where to Find This Information

The original passwords are defined in:
- **File**: `backend/src/main/java/org/example/crop_d/config/DataSeeder.java`
- **Admin/Officer passwords**: Line 51 & 63 → `"admin123"`
- **Agent/Farmer passwords**: Line 233 & 257 → `"password123"`

## 🔄 Data Consistency Fix

**IMPORTANT**: If you see inconsistent data (e.g., different farmer counts in different tabs), restart the backend application:

1. Stop the backend server (Ctrl+C)
2. Delete database files: `backend/data/kisankavach.mv.db` and `backend/data/kisankavach.trace.db`
3. Restart backend: `cd backend && mvnw.cmd spring-boot:run`
4. Fresh consistent data will be created automatically

**Expected Data for Agent 2 (Priya Sharma)**:
- **My Farmers Tab**: 2 farmers (Lakshmi Devi, Ganesh Rao)
- **Policy Sales Tab**: 2 subscriptions (Lakshmi Devi - Cotton, Ganesh Rao - Paddy)
- **Claims Tab**: 2 claims (Lakshmi Devi - Under Review, Ganesh Rao - Approved)

## 🛡️ Security Notes

- All passwords are hashed using BCrypt with strength 10
- These are demo credentials for development/testing
- In production, users should change their passwords
- Admin accounts use `@kisankavach.in` domain
- Public users use `@gmail.com` domain

---

## 🎯 Quick Test Accounts

**For quick testing, use these accounts:**

| Role | Email | Password | Dashboard |
|------|-------|----------|-----------|
| Admin | admin@kisankavach.in | admin123 | Admin Dashboard |
| Claim Officer | officer@kisankavach.in | admin123 | Claim Officer Dashboard |
| Agent | agent1@gmail.com | password123 | Agent Dashboard |
| Farmer | farmer1@gmail.com | password123 | Farmer Dashboard |