import { Injectable, signal, computed, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { Router } from '@angular/router';

export interface LoginRequest {
  email: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  email: string;
  role: string;
  userId: number;
  fullName: string;
}

export interface AgentRegistrationRequest {
  email: string;
  password: string;
  fullName: string;
  phone: string;
  aadhaarNumber: string;
  address: string;
  territory: string;
  experienceYears: number;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly API_URL = 'http://localhost:9090/api/v1';
  private http = inject(HttpClient);
  private router = inject(Router);

  // Signals for reactive state management
  private currentUserSignal = signal<LoginResponse | null>(this.getUserFromStorage());

  // Computed signals
  readonly currentUser = this.currentUserSignal.asReadonly();
  readonly isLoggedIn = computed(() => !!this.currentUserSignal());
  readonly userRole = computed(() => this.currentUserSignal()?.role ?? null);
  readonly userName = computed(() => this.currentUserSignal()?.fullName ?? null);
  readonly userId = computed(() => this.currentUserSignal()?.userId ?? null);
  readonly userEmail = computed(() => this.currentUserSignal()?.email ?? null);

  login(credentials: LoginRequest): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.API_URL}/auth/login`, credentials)
      .pipe(
        tap(response => {
          this.setSession(response);
          this.currentUserSignal.set(response);
        })
      );
  }

  registerAgent(request: AgentRegistrationRequest): Observable<any> {
    return this.http.post(`${this.API_URL}/auth/register/agent`, request);
  }

  logout(): void {
    this.clearSession();
    this.router.navigate(['/']);
  }

  clearSession(): void {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    this.currentUserSignal.set(null);
  }

  private setSession(authResult: LoginResponse): void {
    localStorage.setItem('token', authResult.token);
    localStorage.setItem('user', JSON.stringify(authResult));
  }

  private getUserFromStorage(): LoginResponse | null {
    const userStr = localStorage.getItem('user');
    return userStr ? JSON.parse(userStr) : null;
  }

  getToken(): string | null {
    return localStorage.getItem('token');
  }

  hasRole(role: string): boolean {
    return this.userRole() === role;
  }

  hasAnyRole(roles: string[]): boolean {
    const role = this.userRole();
    return role ? roles.includes(role) : false;
  }
}
