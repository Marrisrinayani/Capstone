# Claim Validation Rules

## Overview
This document outlines all validation rules applied to claims in the Kisan Kavach system.

## 1. Filing a Claim (Agent)

### Validation Rules:

#### 1.1 Agent Authorization
- Agent must exist in the system
- Agent role must be `AGENT`
- Agent status must be `ACTIVE`
- **Error**: "Agent is not approved to file claims"

#### 1.2 Subscription Validation
- Subscription must exist
- Subscription status must be `ACTIVE`
- **Error**: "Subscription not found" or "Subscription is not active"

#### 1.3 Damage Date Validation
- Damage date must be within the subscription period
- `damageDate >= subscription.startDate`
- `damageDate <= subscription.endDate`
- **Error**: "Damage date must be within subscription period"

#### 1.4 Claim Amount Validation
- Claim amount must not be null
- Claim amount must be greater than zero
- Claim amount must not exceed policy coverage amount
- **Validation**:
  - `claimAmount > 0`
  - `claimAmount <= policy.coverageAmount`
- **Errors**:
  - "Claim amount must be greater than zero"
  - "Claim amount (₹X) exceeds policy coverage (₹Y)"

### Example Valid Claim:
```json
{
  "subscriptionId": 1,
  "claimAmount": 25000,
  "damageType": "FLOOD",
  "damageDescription": "Heavy rainfall damaged 60% of the crop",
  "damageDate": "2026-03-05",
  "incidentLocation": "Field A, Village XYZ"
}
```

## 2. Approving a Claim (Claim Officer)

### Validation Rules:

#### 2.1 Officer Authorization
- Officer must exist in the system
- Officer role must be `CLAIM_OFFICER`
- **Error**: "Only claim officers can approve claims"

#### 2.2 Claim Status Validation
- Claim must not already be `APPROVED`
- Claim must not already be `REJECTED`
- **Error**: "Claim has already been processed"

#### 2.3 Approved Amount Validation
- Approved amount cannot be negative
- Approved amount cannot exceed the original claim amount
- Approved amount cannot exceed the policy coverage amount
- **Validation**:
  - `approvedAmount >= 0`
  - `approvedAmount <= claimAmount`
  - `approvedAmount <= policy.coverageAmount`
- **Errors**:
  - "Approved amount cannot be negative"
  - "Approved amount cannot exceed the original claim amount of ₹X"
  - "Approved amount cannot exceed policy coverage of ₹Y"

#### 2.4 Default Approved Amount
- If no approved amount is provided, the system uses the original claim amount
- `approvedAmount = claimAmount` (if not specified)

### Example Valid Approval:
```json
{
  "approvedAmount": 20000,
  "reviewNotes": "Verified damage through field inspection. Approved 80% of claim amount."
}
```

### Example Invalid Approvals:

#### Case 1: Approved Amount > Claim Amount
```json
{
  "claimAmount": 25000,
  "approvedAmount": 30000  // ❌ INVALID
}
```
**Error**: "Approved amount cannot exceed the original claim amount of ₹25000"

#### Case 2: Approved Amount > Coverage
```json
{
  "coverageAmount": 50000,
  "claimAmount": 45000,
  "approvedAmount": 55000  // ❌ INVALID
}
```
**Error**: "Approved amount cannot exceed policy coverage of ₹50000"

#### Case 3: Negative Approved Amount
```json
{
  "approvedAmount": -5000  // ❌ INVALID
}
```
**Error**: "Approved amount cannot be negative"

## 3. Rejecting a Claim (Claim Officer)

### Validation Rules:

#### 3.1 Officer Authorization
- Same as approval (must be CLAIM_OFFICER)

#### 3.2 Claim Status Validation
- Same as approval (cannot be already processed)

#### 3.3 Rejection Reason
- Rejection reason should be provided (recommended)
- Helps maintain audit trail

### Example Valid Rejection:
```json
{
  "rejectionReason": "Damage occurred before policy start date. Not covered under current policy."
}
```

## 4. Business Logic Summary

### Claim Amount Flow:
1. **Agent files claim**: Enters `claimAmount` (must be > 0 and <= coverage)
2. **Officer reviews**: Can approve full amount or partial amount
3. **System validates**: `0 <= approvedAmount <= claimAmount <= coverageAmount`

### Status Transitions:
```
PENDING → UNDER_REVIEW → APPROVED
                       → REJECTED
```

### Key Constraints:
- **Claim Amount**: `0 < claimAmount <= coverageAmount`
- **Approved Amount**: `0 <= approvedAmount <= min(claimAmount, coverageAmount)`
- **Damage Date**: `startDate <= damageDate <= endDate`

## 5. Error Handling

All validation errors throw `InvalidClaimException` with descriptive messages that include:
- The validation rule that failed
- The actual values involved
- Guidance on what is expected

### HTTP Response:
```json
{
  "timestamp": "2026-03-10T11:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Approved amount cannot exceed the original claim amount of ₹25000",
  "path": "/api/claims/123/approve"
}
```

## 6. Best Practices

### For Agents:
1. Always verify the policy coverage amount before filing a claim
2. Enter accurate claim amounts based on actual damage assessment
3. Ensure damage date is within the policy period
4. Provide detailed damage description and location

### For Claim Officers:
1. Review all supporting documents before approval
2. Approved amount should reflect actual verified damage
3. Provide clear review notes for audit purposes
4. Use rejection reason to explain why a claim was denied

## 7. Future Enhancements

Potential improvements to consider:
1. **Automatic Calculation**: Calculate claim amount based on damage percentage
2. **Multiple Claims**: Validate total claims don't exceed coverage
3. **Time-based Rules**: Different validation for seasonal crops
4. **Document Requirements**: Mandatory documents based on claim amount
5. **Approval Limits**: Different approval limits for different officer levels
