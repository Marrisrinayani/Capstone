import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface ClaimOfficer {
    officerId?: number;
    name: string;
    email: string;
    phone: string;
    role?: string;
}

@Injectable({
    providedIn: 'root'
})
export class OfficerService {
    private apiUrl = 'http://localhost:9090/api/claim-officers/';
    private http = inject(HttpClient);

    getOfficers(): Observable<ClaimOfficer[]> {
        return this.http.get<ClaimOfficer[]>(this.apiUrl);
    }

    getOfficerById(id: number): Observable<ClaimOfficer> {
        return this.http.get<ClaimOfficer>(`${this.apiUrl}${id}`);
    }

    createOfficer(officer: ClaimOfficer): Observable<ClaimOfficer> {
        return this.http.post<ClaimOfficer>(this.apiUrl, officer);
    }

    deleteOfficer(id: number): Observable<void> {
        return this.http.delete<void>(`${this.apiUrl}${id}`);
    }
}
