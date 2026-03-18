import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { Router } from '@angular/router';
import { AuthService, LoginRequest, LoginResponse } from './auth.service';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;
  let routerSpy: jasmine.SpyObj<Router>;
  const API_URL = 'http://localhost:9090/api/v1';

  beforeEach(() => {
    const spy = jasmine.createSpyObj('Router', ['navigate']);
    
    // Clear localStorage before each test
    localStorage.clear();

    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [
        AuthService,
        { provide: Router, useValue: spy }
      ]
    });
    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
    routerSpy = TestBed.inject(Router) as jasmine.SpyObj<Router>;
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should login and set session', () => {
    const creds: LoginRequest = { email: 'test@example.com', password: 'password' };
    const mockResponse: LoginResponse = {
      token: 'fake-token',
      email: 'test@example.com',
      role: 'ROLE_FARMER',
      userId: 1,
      fullName: 'Test User'
    };

    service.login(creds).subscribe(user => {
      expect(user).toEqual(mockResponse);
      expect(service.isLoggedIn()).toBeTrue();
      expect(service.userRole()).toBe('ROLE_FARMER');
      expect(localStorage.getItem('token')).toBe('fake-token');
    });

    const req = httpMock.expectOne(`${API_URL}/auth/login`);
    expect(req.request.method).toBe('POST');
    req.flush(mockResponse);
  });

  it('should logout and navigate home', () => {
    // Set some data first
    localStorage.setItem('token', 'some-token');
    
    service.logout();

    expect(localStorage.getItem('token')).toBeNull();
    expect(service.isLoggedIn()).toBeFalse();
    expect(routerSpy.navigate).toHaveBeenCalledWith(['/']);
  });

  it('should return token from storage', () => {
    localStorage.setItem('token', 'test-token');
    expect(service.getToken()).toBe('test-token');
  });

  it('should check roles correctly', () => {
    // Clear everything and set storage
    localStorage.clear();
    const mockUser: LoginResponse = {
        token: 'token',
        email: 'e',
        role: 'ROLE_AGENT',
        userId: 1,
        fullName: 'Agent'
    };
    localStorage.setItem('user', JSON.stringify(mockUser));
    
    // Create a NEW TestBed for this specific test to ensure fresh initialization
    TestBed.resetTestingModule();
    const spy = jasmine.createSpyObj('Router', ['navigate']);
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [
        AuthService,
        { provide: Router, useValue: spy }
      ]
    });
    
    const service2 = TestBed.inject(AuthService);
    expect(service2.hasRole('ROLE_AGENT')).toBeTrue();
    expect(service2.hasRole('ROLE_FARMER')).toBeFalse();
  });
});
