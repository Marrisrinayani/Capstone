import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router, ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';
import { PolicyForm } from './policy-form';
import { AgentService } from '../../../../services/agent.service';
import { PolicyService } from '../../../../services/policy.service';
import { AlertDialogService } from '../../../../services/alert-dialog.service';

describe('PolicyForm', () => {
  let component: PolicyForm;
  let fixture: ComponentFixture<PolicyForm>;

  beforeEach(async () => {
    const agentSpy = jasmine.createSpyObj('AgentService', ['getAgentFarmers', 'subscribeFarmer']);
    const policySpy = jasmine.createSpyObj('PolicyService', ['getActivePolicies']);
    const alertSpy = jasmine.createSpyObj('AlertDialogService', ['success', 'error']);
    const routerSpy = jasmine.createSpyObj('Router', ['navigate']);

    agentSpy.getAgentFarmers.and.returnValue(of([]));
    policySpy.getActivePolicies.and.returnValue(of([]));

    await TestBed.configureTestingModule({
      imports: [PolicyForm],
      providers: [
        { provide: AgentService, useValue: agentSpy },
        { provide: PolicyService, useValue: policySpy },
        { provide: AlertDialogService, useValue: alertSpy },
        { provide: Router, useValue: routerSpy },
        {
          provide: ActivatedRoute,
          useValue: {
            params: of({ farmerId: '1' }),
            snapshot: { params: { farmerId: '1' } }
          }
        }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(PolicyForm);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
