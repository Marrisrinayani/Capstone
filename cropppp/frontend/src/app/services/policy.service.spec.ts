import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { PolicyService, PolicyResponse, PolicyRequest } from './policy.service';

describe('PolicyService', () => {
  let service: PolicyService;
  let httpMock: HttpTestingController;
  const API_URL = 'http://localhost:9090/api/v1/policies';

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [PolicyService]
    });
    service = TestBed.inject(PolicyService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should fetch all policies', () => {
    const mockPolicies: PolicyResponse[] = [
      { policyId: 1, policyCode: 'P001', policyName: 'Test Policy', cropType: 'Rice', coverageAmount: 1000, premiumPercentage: 5, description: 'Desc', isActive: true }
    ];

    service.getAllPolicies().subscribe(policies => {
      expect(policies.length).toBe(1);
      expect(policies).toEqual(mockPolicies);
    });

    const req = httpMock.expectOne(`${API_URL}/all`);
    expect(req.request.method).toBe('GET');
    req.flush(mockPolicies);
  });

  it('should create a new policy', () => {
    const newPolicy: PolicyRequest = {
      policyCode: 'P002',
      policyName: 'New Policy',
      cropType: 'Wheat',
      coverageAmount: 2000,
      premiumPercentage: 3,
      description: 'New Desc',
      termsConditions: 'Terms'
    };

    const mockResponse: PolicyResponse = { ...newPolicy, policyId: 2, isActive: true };

    service.createPolicy(newPolicy).subscribe(response => {
      expect(response).toEqual(mockResponse);
    });

    const req = httpMock.expectOne(API_URL);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(newPolicy);
    req.flush(mockResponse);
  });

  it('should activate a policy', () => {
    service.activatePolicy(1).subscribe();

    const req = httpMock.expectOne(`${API_URL}/1/activate`);
    expect(req.request.method).toBe('PUT');
    req.flush({});
  });

  it('should deactivate a policy', () => {
    service.deactivatePolicy(1).subscribe();

    const req = httpMock.expectOne(`${API_URL}/1`);
    expect(req.request.method).toBe('DELETE');
    req.flush({});
  });
});
