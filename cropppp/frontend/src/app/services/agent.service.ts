import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { LoadingService } from './loading.service';

export interface FarmerRegistrationRequest {
  email: string;
  password: string;
  fullName: string;
  phone: string;
  aadhaarNumber: string;
  address: string;
  landSizeAcres: number;
}

export interface FarmerResponse {
  userId: number;
  email: string;
  fullName: string;
  phone: string;
  aadhaarNumber: string;
  address: string;
  landSizeAcres: number;
  assignedAgentId: number;
  assignedAgentName: string;
  onboardedDate: string;
  onboardedByName: string;
  activePolicyCount?: number;
  totalPremium?: number;
}

export interface SubscriptionRequest {
  farmerId: number;
  policyId: number;
  landArea: number;
  startDate: string;
  endDate: string;
  numberOfInstallments?: number;
  installmentType?: string;
}

export interface SubscriptionResponse {
  subscriptionId: number;
  farmerId: number;
  farmerName: string;
  policyId: number;
  policyName: string;
  policyCode: string;
  cropType: string;
  landSize: number;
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
export class AgentService {
  private readonly API_URL = 'http://localhost:9090/api/v1';
  private http = inject(HttpClient);

  onboardFarmer(request: FarmerRegistrationRequest): Observable<FarmerResponse> {
    return this.http.post<FarmerResponse>(`${this.API_URL}/users/farmers`, request);
  }

  getAgentFarmers(): Observable<FarmerResponse[]> {
    return this.http.get<FarmerResponse[]>(`${this.API_URL}/users/farmers`);
  }

  // Dashboard data loading without global loading spinner
  getAgentFarmersQuick(): Observable<FarmerResponse[]> {
    return this.http.get<FarmerResponse[]>(`${this.API_URL}/users/farmers`, {
      headers: LoadingService.skipLoadingHeaders()
    });
  }

  createSubscription(request: SubscriptionRequest): Observable<SubscriptionResponse> {
    return this.http.post<SubscriptionResponse>(`${this.API_URL}/subscriptions`, request);
  }

  getAgentSubscriptions(): Observable<SubscriptionResponse[]> {
    return this.http.get<SubscriptionResponse[]>(`${this.API_URL}/subscriptions/agent`);
  }

  // Dashboard data loading without global loading spinner
  getAgentSubscriptionsQuick(): Observable<SubscriptionResponse[]> {
    return this.http.get<SubscriptionResponse[]>(`${this.API_URL}/subscriptions/agent`, {
      headers: LoadingService.skipLoadingHeaders()
    });
  }

  getSubscriptionById(subscriptionId: number): Observable<SubscriptionResponse> {
    return this.http.get<SubscriptionResponse>(`${this.API_URL}/subscriptions/${subscriptionId}`);
  }

  getFarmerSubscriptions(farmerId: number): Observable<SubscriptionResponse[]> {
    return this.http.get<SubscriptionResponse[]>(`${this.API_URL}/subscriptions/farmer/${farmerId}`);
  }
}
