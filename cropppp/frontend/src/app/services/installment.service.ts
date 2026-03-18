import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface InstallmentResponse {
    installmentId: number;
    subscriptionId: number;
    installmentNumber: number;
    amount: number;
    dueDate: string;
    status: string;
    paymentDate?: string;
    paymentReference?: string;
    canPay?: boolean;
    isOverdue?: boolean;
}

@Injectable({
    providedIn: 'root'
})
export class InstallmentService {
    private readonly API_URL = 'http://localhost:9090/api/v1/installments';
    private http = inject(HttpClient);

    getInstallmentsBySubscription(subscriptionId: number): Observable<InstallmentResponse[]> {
        return this.http.get<InstallmentResponse[]>(`${this.API_URL}/subscription/${subscriptionId}`, {
            withCredentials: true
        });
    }

    payInstallment(installmentId: number): Observable<InstallmentResponse> {
        const paymentRequest = {
            paymentReference: `PAY-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`
        };
        return this.http.post<InstallmentResponse>(`${this.API_URL}/${installmentId}/pay`, paymentRequest, {
            withCredentials: true
        });
    }
}
