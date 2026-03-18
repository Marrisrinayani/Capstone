import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { Router } from '@angular/router';
import { of } from 'rxjs';
import { AgentDashboard } from './agent-dashboard';
import { AuthService } from '../../services/auth.service';
import { AgentService } from '../../services/agent.service';
import { PolicyService } from '../../services/policy.service';
import { ClaimService } from '../../services/claim.service';
import { AlertDialogService } from '../../services/alert-dialog.service';

describe('AgentDashboard', () => {
  let component: AgentDashboard;
  let fixture: ComponentFixture<AgentDashboard>;
  
  // Spies
  let authServiceSpy: jasmine.SpyObj<AuthService>;
  let agentServiceSpy: jasmine.SpyObj<AgentService>;
  let policyServiceSpy: jasmine.SpyObj<PolicyService>;
  let claimServiceSpy: jasmine.SpyObj<ClaimService>;
  let alertDialogSpy: jasmine.SpyObj<AlertDialogService>;
  let routerSpy: jasmine.SpyObj<Router>;

  beforeEach(async () => {
    authServiceSpy = jasmine.createSpyObj('AuthService', ['userId', 'userName']);
    agentServiceSpy = jasmine.createSpyObj('AgentService', ['getAgentFarmersQuick', 'getAgentSubscriptionsQuick', 'getAgentFarmers', 'getAgentSubscriptions']);
    policyServiceSpy = jasmine.createSpyObj('PolicyService', ['getActivePoliciesQuick', 'getActivePolicies']);
    claimServiceSpy = jasmine.createSpyObj('ClaimService', ['getAgentClaimsQuick', 'getAgentClaims']);
    alertDialogSpy = jasmine.createSpyObj('AlertDialogService', ['error', 'info', 'warning']);
    routerSpy = jasmine.createSpyObj('Router', ['navigate']);

    // Default return values for Quick methods
    agentServiceSpy.getAgentFarmersQuick.and.returnValue(of([]));
    agentServiceSpy.getAgentSubscriptionsQuick.and.returnValue(of([]));
    policyServiceSpy.getActivePoliciesQuick.and.returnValue(of([]));
    claimServiceSpy.getAgentClaimsQuick.and.returnValue(of([]));
    
    // Default return values for standard methods
    agentServiceSpy.getAgentFarmers.and.returnValue(of([]));
    agentServiceSpy.getAgentSubscriptions.and.returnValue(of([]));
    policyServiceSpy.getActivePolicies.and.returnValue(of([]));
    claimServiceSpy.getAgentClaims.and.returnValue(of([]));

    authServiceSpy.userName.and.returnValue('Test Agent');

    await TestBed.configureTestingModule({
      imports: [AgentDashboard],
      providers: [
        { provide: AuthService, useValue: authServiceSpy },
        { provide: AgentService, useValue: agentServiceSpy },
        { provide: PolicyService, useValue: policyServiceSpy },
        { provide: ClaimService, useValue: claimServiceSpy },
        { provide: AlertDialogService, useValue: alertDialogSpy },
        { provide: Router, useValue: routerSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(AgentDashboard);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load all data on init', fakeAsync(() => {
    fixture.detectChanges(); // ngOnInit
    tick(2000); // wait for loadAllData forkJoin and timeouts
    
    expect(agentServiceSpy.getAgentFarmersQuick).toHaveBeenCalled();
    expect(agentServiceSpy.getAgentSubscriptionsQuick).toHaveBeenCalled();
    expect(claimServiceSpy.getAgentClaimsQuick).toHaveBeenCalled();
    expect(policyServiceSpy.getActivePoliciesQuick).toHaveBeenCalled();
  }));

  it('should filter farmers correctly', () => {
    component.farmers.set([
      { fullName: 'John Doe', email: 'john@example.com', phone: '123' } as any,
      { fullName: 'Jane Smith', email: 'jane@example.com', phone: '456' } as any
    ]);
    
    component.searchQuery.set('John');
    component.debouncedSearchQuery.set('John'); // Manually set because of effect
    
    expect(component.filteredFarmers().length).toBe(1);
    expect(component.filteredFarmers()[0].fullName).toBe('John Doe');
  });

  it('should navigate to onboard farmer', () => {
    component.onboardFarmer();
    expect(routerSpy.navigate).toHaveBeenCalledWith(['/agent/farmer/new']);
  });

  it('should open side panel', () => {
    const mockData = { id: 1 };
    component.openSidePanel('claim', mockData);
    expect(component.sidePanelState().isOpen).toBeTrue();
    expect(component.sidePanelState().data).toEqual(mockData);
  });

  it('should clear filters', () => {
    component.searchQuery.set('test');
    component.statusFilter.set('PENDING');
    component.clearFilters();
    expect(component.searchQuery()).toBe('');
    expect(component.statusFilter()).toBe('ALL');
  });
});
