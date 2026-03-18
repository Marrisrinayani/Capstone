import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface AgentResponse {
  userId: number;
  email: string;
  fullName: string;
  phone: string;
  role: string;
  status: string;
  aadhaarNumber: string;
  address: string;
  territory: string;
  experienceYears: number;
  approvedBy?: number;
  approvedAt?: string;
  createdAt: string;
}

export interface ClaimOfficerRequest {
  email: string;
  password: string;
  fullName: string;
  phone: string;
}

export interface UserResponse {
  userId: number;
  email: string;
  fullName: string;
  phone: string;
  role: string;
  status: string;
  createdAt: string;
}

export interface SubscriptionResponse {
  subscriptionId: number;
  farmerId: number;
  farmerName: string;
  policyId: number;
  policyName: string;
  policyCode: string;
  cropType: string;
  coverageAmount: number;
  agentId: number;
  agentName: string;
  subscriptionDate: string;
  startDate: string;
  endDate: string;
  premiumPaid: number;
  totalPremium: number;
  numberOfInstallments: number;
  installmentType: string;
  paymentStatus: string;
  status: string;
  
  // Installment-specific fields
  paidInstallments: number;
  nextInstallmentAmount?: number;
  nextInstallmentDueDate?: string;
  allInstallmentsPaid: boolean;
  installmentAmount: number;
}

@Injectable({
  providedIn: 'root'
})
export class AdminService {
  private readonly API_URL = 'http://localhost:9090/api/v1/users';
  private readonly SUBSCRIPTION_URL = 'http://localhost:9090/api/v1/subscriptions';
  private readonly CLAIM_API_URL = 'http://localhost:9090/api/v1/claims';
  private http = inject(HttpClient);

  getPendingAgents(): Observable<AgentResponse[]> {
    return this.http.get<AgentResponse[]>(`${this.API_URL}/agents/pending`, {
      withCredentials: true
    });
  }

  getAllApprovedAgents(): Observable<AgentResponse[]> {
    return this.http.get<AgentResponse[]>(`${this.API_URL}/agents`, {
      withCredentials: true
    });
  }

  removeAgent(agentId: number): Observable<void> {
    return this.http.delete<void>(`${this.API_URL}/agents/${agentId}`, {
      withCredentials: true
    });
  }

  approveAgent(agentId: number): Observable<AgentResponse> {
    return this.http.put<AgentResponse>(`${this.API_URL}/agents/${agentId}/approve`, {}, {
      withCredentials: true
    });
  }

  rejectAgent(agentId: number): Observable<void> {
    return this.http.put<void>(`${this.API_URL}/agents/${agentId}/reject`, {}, {
      withCredentials: true
    });
  }

  registerClaimOfficer(request: ClaimOfficerRequest): Observable<UserResponse> {
    return this.http.post<UserResponse>(`${this.API_URL}/claim-officers`, request, {
      withCredentials: true
    });
  }

  getAllClaimOfficers(): Observable<UserResponse[]> {
    return this.http.get<UserResponse[]>(`${this.API_URL}/claim-officers`, {
      withCredentials: true
    });
  }

  removeClaimOfficer(officerId: number): Observable<void> {
    return this.http.delete<void>(`${this.API_URL}/claim-officers/${officerId}`, {
      withCredentials: true
    });
  }

  getAllSubscriptions(): Observable<SubscriptionResponse[]> {
    return this.http.get<SubscriptionResponse[]>(`${this.SUBSCRIPTION_URL}`, {
      withCredentials: true
    });
  }

  assignClaim(claimId: number, officerId: number): Observable<any> {
    return this.http.put(`${this.CLAIM_API_URL}/${claimId}/assign/${officerId}`, {}, {
      withCredentials: true
    });
  }
}
