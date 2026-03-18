import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { inject } from '@angular/core';
import { LoadingService } from './loading.service';

export interface PolicyResponse {
  policyId: number;
  policyCode: string;
  policyName: string;
  cropType: string;
  coverageAmount: number;
  premiumPercentage: number;
  description: string;
  isActive: boolean;
}

export interface PolicyRequest {
  policyCode: string;
  policyName: string;
  cropType: string;
  coverageAmount: number;
  premiumPercentage: number;
  description: string;
  termsConditions: string;
}

export interface PageResponse<T> {
  content: T[];
  currentPage: number;
  totalPages: number;
  totalElements: number;
  size: number;
  first: boolean;
  last: boolean;
  hasNext: boolean;
  hasPrevious: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class PolicyService {
  private readonly API_URL = 'http://localhost:9090/api/v1/policies';
  private http = inject(HttpClient);

  getAllPolicies(): Observable<PolicyResponse[]> {
    return this.http.get<PolicyResponse[]>(`${this.API_URL}/all`, {
      withCredentials: true
    });
  }

  getPoliciesPaginated(page: number = 0, size: number = 5): Observable<PageResponse<PolicyResponse>> {
    return this.http.get<PageResponse<PolicyResponse>>(`${this.API_URL}/paginated`, {
      params: {
        page: page.toString(),
        size: size.toString()
      },
      withCredentials: true
    });
  }

  getActivePolicies(): Observable<PolicyResponse[]> {
    return this.http.get<PolicyResponse[]>(this.API_URL, {
      withCredentials: true
    });
  }

  // Dashboard data loading without global loading spinner
  getActivePoliciesQuick(): Observable<PolicyResponse[]> {
    return this.http.get<PolicyResponse[]>(this.API_URL, {
      withCredentials: true,
      headers: LoadingService.skipLoadingHeaders()
    });
  }

  createPolicy(request: PolicyRequest): Observable<PolicyResponse> {
    return this.http.post<PolicyResponse>(this.API_URL, request, {
      withCredentials: true
    });
  }

  updatePolicy(policyId: number, request: PolicyRequest): Observable<PolicyResponse> {
    return this.http.put<PolicyResponse>(`${this.API_URL}/${policyId}`, request, {
      withCredentials: true
    });
  }

  deactivatePolicy(policyId: number): Observable<void> {
    return this.http.delete<void>(`${this.API_URL}/${policyId}`, {
      withCredentials: true
    });
  }

  activatePolicy(policyId: number): Observable<void> {
    return this.http.put<void>(`${this.API_URL}/${policyId}/activate`, {}, {
      withCredentials: true
    });
  }
}