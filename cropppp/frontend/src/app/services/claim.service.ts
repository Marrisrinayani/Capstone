import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { LoadingService } from './loading.service';

export interface ClaimFileRequest {
  subscriptionId: number;
  claimAmount: number;
  damageType: string;
  damageDescription: string;
  damageDate: string;
  incidentLocation: string;
}

export interface ClaimReviewRequest {
  reviewNotes?: string;
  rejectionReason?: string;
  approvedAmount?: number;
}

export interface ClaimDocumentResponse {
  documentId: number;
  claimId: number;
  documentType: string;
  documentName: string;
  documentUrl: string;
  fileSize: number;
  uploadedByName: string;
  uploadedAt: string;
  downloadUrl: string;
}

export interface ClaimResponse {
  claimId: number;
  claimNumber: string;
  subscriptionId: number;
  farmerId: number;
  farmerName: string;
  policyName: string;
  claimAmount: number;
  approvedAmount?: number;
  damageType: string;
  damageDescription: string;
  damageDate: string;
  incidentLocation: string;
  status: string;
  filedDate: string;
  reviewedDate?: string;
  reviewNotes?: string;
  rejectionReason?: string;
  filedByAgentId: number;
  filedByAgentName: string;
  reviewedBy?: string;
  assignedOfficerId?: number;
  assignedOfficerName?: string;
  documents?: ClaimDocumentResponse[];
  documentCount?: number;
}

@Injectable({
  providedIn: 'root'
})
export class ClaimService {
  private readonly API_URL = 'http://localhost:9090/api/v1/claims';
  private http = inject(HttpClient);

  fileClaim(request: ClaimFileRequest): Observable<ClaimResponse> {
    return this.http.post<ClaimResponse>(this.API_URL, request, {
      withCredentials: true
    });
  }

  fileClaimWithDocuments(request: ClaimFileRequest, documents: File[], documentTypes: string[]): Observable<ClaimResponse> {
    const formData = new FormData();
    
    // Add claim data as JSON
    formData.append('claim', new Blob([JSON.stringify(request)], { type: 'application/json' }));
    
    // Add documents
    documents.forEach((file) => {
      formData.append('documents', file);
    });
    
    // Add document types
    documentTypes.forEach((type) => {
      formData.append('documentTypes', type);
    });

    return this.http.post<ClaimResponse>(`${this.API_URL}/with-documents`, formData, {
      withCredentials: true
    });
  }

  uploadClaimDocuments(claimId: number, documents: File[], documentTypes: string[]): Observable<ClaimDocumentResponse[]> {
    const formData = new FormData();
    
    // Add documents
    documents.forEach((file) => {
      formData.append('documents', file);
    });
    
    // Add document types
    documentTypes.forEach((type) => {
      formData.append('documentTypes', type);
    });

    return this.http.post<ClaimDocumentResponse[]>(`${this.API_URL}/${claimId}/documents`, formData, {
      withCredentials: true
    });
  }

  getClaimDocuments(claimId: number): Observable<ClaimDocumentResponse[]> {
    return this.http.get<ClaimDocumentResponse[]>(`${this.API_URL}/${claimId}/documents`, {
      withCredentials: true
    });
  }

  downloadDocument(documentId: number): Observable<Blob> {
    return this.http.get(`${this.API_URL}/documents/${documentId}/download`, {
      responseType: 'blob',
      withCredentials: true
    });
  }

  getAgentClaims(): Observable<ClaimResponse[]> {
    return this.http.get<ClaimResponse[]>(`${this.API_URL}/agent`, {
      withCredentials: true
    });
  }

  // Dashboard data loading without global loading spinner
  getAgentClaimsQuick(): Observable<ClaimResponse[]> {
    return this.http.get<ClaimResponse[]>(`${this.API_URL}/agent`, {
      withCredentials: true,
      headers: LoadingService.skipLoadingHeaders()
    });
  }

  getPendingClaims(): Observable<ClaimResponse[]> {
    return this.http.get<ClaimResponse[]>(`${this.API_URL}/pending`, {
      withCredentials: true
    });
  }

  getClaimById(claimId: number): Observable<ClaimResponse> {
    return this.http.get<ClaimResponse>(`${this.API_URL}/${claimId}`, {
      withCredentials: true
    });
  }

  getClaimsByStatus(status: string): Observable<ClaimResponse[]> {
    return this.http.get<ClaimResponse[]>(`${this.API_URL}/status/${status}`, {
      withCredentials: true
    });
  }

  getFarmerClaims(farmerId: number): Observable<ClaimResponse[]> {
    return this.http.get<ClaimResponse[]>(`${this.API_URL}/farmer/${farmerId}`, {
      withCredentials: true
    });
  }

  getAllClaims(): Observable<ClaimResponse[]> {
    return this.http.get<ClaimResponse[]>(this.API_URL, {
      withCredentials: true
    });
  }

  reviewClaim(claimId: number, request: ClaimReviewRequest): Observable<ClaimResponse> {
    return this.http.put<ClaimResponse>(`${this.API_URL}/${claimId}/review`, request, {
      withCredentials: true
    });
  }

  approveClaim(claimId: number, request: ClaimReviewRequest): Observable<ClaimResponse> {
    return this.http.put<ClaimResponse>(`${this.API_URL}/${claimId}/approve`, request, {
      withCredentials: true
    });
  }

  rejectClaim(claimId: number, request: ClaimReviewRequest): Observable<ClaimResponse> {
    return this.http.put<ClaimResponse>(`${this.API_URL}/${claimId}/reject`, request, {
      withCredentials: true
    });
  }
}
