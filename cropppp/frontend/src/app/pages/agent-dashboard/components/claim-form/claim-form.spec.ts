import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router, ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';
import { ClaimForm } from './claim-form';
import { ClaimService } from '../../../../services/claim.service';
import { AgentService } from '../../../../services/agent.service';
import { AlertDialogService } from '../../../../services/alert-dialog.service';

describe('ClaimForm', () => {
  let component: ClaimForm;
  let fixture: ComponentFixture<ClaimForm>;

  beforeEach(async () => {
    const claimSpy = jasmine.createSpyObj('ClaimService', ['fileClaim', 'fileClaimWithDocuments']);
    const agentSpy = jasmine.createSpyObj('AgentService', ['getAgentSubscriptions']);
    const alertSpy = jasmine.createSpyObj('AlertDialogService', ['success', 'error']);
    const routerSpy = jasmine.createSpyObj('Router', ['navigate']);

    agentSpy.getAgentSubscriptions.and.returnValue(of([]));

    await TestBed.configureTestingModule({
      imports: [ClaimForm],
      providers: [
        { provide: ClaimService, useValue: claimSpy },
        { provide: AgentService, useValue: agentSpy },
        { provide: AlertDialogService, useValue: alertSpy },
        { provide: Router, useValue: routerSpy },
        {
          provide: ActivatedRoute,
          useValue: {
            params: of({ subId: '1' }),
            snapshot: { params: { subId: '1' } }
          }
        }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(ClaimForm);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
