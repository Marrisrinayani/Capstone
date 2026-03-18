import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { ClaimService, ClaimResponse, ClaimFileRequest, ClaimReviewRequest } from './claim.service';

describe('ClaimService', () => {
  let service: ClaimService;
  let httpMock: HttpTestingController;
  const API_URL = 'http://localhost:9090/api/v1/claims';

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [ClaimService]
    });
    service = TestBed.inject(ClaimService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should fetch agent claims', () => {
    const mockClaims: ClaimResponse[] = [
      { claimId: 1, claimNumber: 'C001', subscriptionId: 1, farmerId: 1, farmerName: 'Farmer', policyName: 'Policy', claimAmount: 500, status: 'PENDING', filedDate: '2023-01-01', damageType: 'Drought', damageDescription: 'None', incidentLocation: 'Loc', filedByAgentId: 1, filedByAgentName: 'Agent', damageDate: '2023-01-01' }
    ];

    service.getAgentClaims().subscribe(claims => {
      expect(claims.length).toBe(1);
      expect(claims).toEqual(mockClaims);
    });

    const req = httpMock.expectOne(`${API_URL}/agent`);
    expect(req.request.method).toBe('GET');
    req.flush(mockClaims);
  });

  it('should file a claim', () => {
    const claimRequest: ClaimFileRequest = {
      subscriptionId: 1,
      claimAmount: 1000,
      damageType: 'Flood',
      damageDescription: 'Heavy rain',
      damageDate: '2023-10-01',
      incidentLocation: 'Farm A'
    };

    const mockResponse: ClaimResponse = { 
      claimId: 1, 
      claimNumber: 'C001', 
      subscriptionId: 1, 
      farmerId: 1, 
      farmerName: 'Farmer', 
      policyName: 'Policy', 
      claimAmount: 1000, 
      status: 'PENDING', 
      filedDate: '2023-10-02', 
      damageType: 'Flood', 
      damageDate: '2023-10-01',
      damageDescription: 'Heavy rain', 
      incidentLocation: 'Farm A', 
      filedByAgentId: 1, 
      filedByAgentName: 'Agent' 
    };

    service.fileClaim(claimRequest).subscribe(response => {
      expect(response.claimId).toBe(1);
      expect(response.status).toBe('PENDING');
    });

    const req = httpMock.expectOne(API_URL);
    expect(req.request.method).toBe('POST');
    req.flush(mockResponse);
  });

  it('should approve a claim', () => {
    const reviewRequest: ClaimReviewRequest = {
      approvedAmount: 800,
      reviewNotes: 'Approved'
    };

    service.approveClaim(1, reviewRequest).subscribe();

    const req = httpMock.expectOne(`${API_URL}/1/approve`);
    expect(req.request.method).toBe('PUT');
    req.flush({});
  });
});
