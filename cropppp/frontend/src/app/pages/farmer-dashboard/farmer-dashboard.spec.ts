import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { Router, ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';
import { FarmerDashboard } from './farmer-dashboard';
import { AuthService } from '../../services/auth.service';
import { AgentService } from '../../services/agent.service';
import { ClaimService } from '../../services/claim.service';
import { InstallmentService } from '../../services/installment.service';
import { AlertDialogService } from '../../services/alert-dialog.service';
import { LoadingService } from '../../services/loading.service';

describe('FarmerDashboard', () => {
  let component: FarmerDashboard;
  let fixture: ComponentFixture<FarmerDashboard>;
  
  // Spies
  let authServiceSpy: jasmine.SpyObj<AuthService>;
  let agentServiceSpy: jasmine.SpyObj<AgentService>;
  let claimServiceSpy: jasmine.SpyObj<ClaimService>;
  let installmentServiceSpy: jasmine.SpyObj<InstallmentService>;
  let alertDialogSpy: jasmine.SpyObj<AlertDialogService>;
  let routerSpy: jasmine.SpyObj<Router>;
  let loadingServiceSpy: jasmine.SpyObj<LoadingService>;

  beforeEach(async () => {
    authServiceSpy = jasmine.createSpyObj('AuthService', ['userId', 'userName', 'hasRole']);
    agentServiceSpy = jasmine.createSpyObj('AgentService', ['getFarmerSubscriptions', 'getAgentFarmers']);
    claimServiceSpy = jasmine.createSpyObj('ClaimService', ['getFarmerClaims']);
    installmentServiceSpy = jasmine.createSpyObj('InstallmentService', ['getInstallmentsBySubscription', 'payInstallment']);
    alertDialogSpy = jasmine.createSpyObj('AlertDialogService', ['show', 'error', 'success', 'warning', 'info']);
    routerSpy = jasmine.createSpyObj('Router', ['navigate']);
    loadingServiceSpy = jasmine.createSpyObj('LoadingService', ['show', 'hide']);

    // Default return values
    authServiceSpy.userId.and.returnValue(1);
    authServiceSpy.userName.and.returnValue('Test Farmer');
    agentServiceSpy.getFarmerSubscriptions.and.returnValue(of([]));
    agentServiceSpy.getAgentFarmers.and.returnValue(of([]));
    claimServiceSpy.getFarmerClaims.and.returnValue(of([]));
    installmentServiceSpy.getInstallmentsBySubscription.and.returnValue(of([]));

    await TestBed.configureTestingModule({
      imports: [FarmerDashboard],
      providers: [
        { provide: AuthService, useValue: authServiceSpy },
        { provide: AgentService, useValue: agentServiceSpy },
        { provide: ClaimService, useValue: claimServiceSpy },
        { provide: InstallmentService, useValue: installmentServiceSpy },
        { provide: AlertDialogService, useValue: alertDialogSpy },
        { provide: Router, useValue: routerSpy },
        { provide: LoadingService, useValue: loadingServiceSpy },
        {
          provide: ActivatedRoute,
          useValue: {
            params: of({ id: '1' }),
            snapshot: { params: { id: '1' } }
          }
        }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(FarmerDashboard);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should initialize with targetUserId from route params', fakeAsync(() => {
    fixture.detectChanges(); // Trigger ngOnInit
    tick(1200); // Wait for the setTimeout in ngOnInit
    expect(component.targetUserId()).toBe(1);
    expect(component.isAgentView()).toBeTrue();
  }));

  it('should load subscriptions and claims on init', fakeAsync(() => {
    const mockSubs = [{ subscriptionId: 123, policyName: 'Policy A', status: 'ACTIVE', coverageAmount: 5000, premiumPaid: 100 } as any];
    const mockClaims = [{ claimId: 456, status: 'PENDING' } as any];
    
    agentServiceSpy.getFarmerSubscriptions.and.returnValue(of(mockSubs));
    claimServiceSpy.getFarmerClaims.and.returnValue(of(mockClaims));
    
    fixture.detectChanges(); // ngOnInit calls loadAllData
    tick(1200); // Wait for the setTimeout in ngOnInit
    
    expect(agentServiceSpy.getFarmerSubscriptions).toHaveBeenCalledWith(1);
    expect(claimServiceSpy.getFarmerClaims).toHaveBeenCalledWith(1);
    expect(component.subscriptions()).toEqual(mockSubs);
    expect(component.claims()).toEqual(mockClaims);
  }));

  it('should filter subscriptions correctly', () => {
    component.subscriptions.set([
      { policyName: 'Rice Policy', status: 'ACTIVE' } as any,
      { policyName: 'Wheat Policy', status: 'EXPIRED' } as any
    ]);
    
    component.searchQuery.set('Rice');
    expect(component.filteredSubscriptions().length).toBe(1);
    expect(component.filteredSubscriptions()[0].policyName).toBe('Rice Policy');
  });

  it('should change active tab', () => {
    component.activeTab.set('claims');
    expect(component.activeTab()).toBe('claims');
  });

  it('should navigate to apply new policy', () => {
    authServiceSpy.hasRole.and.returnValue(false);
    component.applyNewPolicy();
    expect(routerSpy.navigate).toHaveBeenCalled();
  });

  it('should open payment modal', () => {
    const sub = { subscriptionId: 1 } as any;
    component.openPaymentModal(sub);
    expect(component.isPaymentModalOpen()).toBeTrue();
    expect(component.selectedSubscriptionForPayment()).toEqual(sub);
  });
});
