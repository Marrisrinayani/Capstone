import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { InstallmentService, InstallmentResponse } from './installment.service';

describe('InstallmentService', () => {
  let service: InstallmentService;
  let httpMock: HttpTestingController;
  const API_URL = 'http://localhost:9090/api/v1/installments';

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [InstallmentService]
    });
    service = TestBed.inject(InstallmentService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should fetch installments by subscription', () => {
    const mockInstallments: InstallmentResponse[] = [
      { installmentId: 1, subscriptionId: 1, installmentNumber: 1, amount: 100, dueDate: '2023-12-01', status: 'PENDING' }
    ];

    service.getInstallmentsBySubscription(1).subscribe(installments => {
      expect(installments.length).toBe(1);
      expect(installments).toEqual(mockInstallments);
    });

    const req = httpMock.expectOne(`${API_URL}/subscription/1`);
    expect(req.request.method).toBe('GET');
    req.flush(mockInstallments);
  });

  it('should pay an installment', () => {
    const mockResponse: InstallmentResponse = { 
        installmentId: 1, subscriptionId: 1, installmentNumber: 1, amount: 100, dueDate: '2023-12-01', status: 'PAID' 
    };

    service.payInstallment(1).subscribe(response => {
      expect(response.status).toBe('PAID');
    });

    const req = httpMock.expectOne(`${API_URL}/1/pay`);
    expect(req.request.method).toBe('POST');
    req.flush(mockResponse);
  });
});
