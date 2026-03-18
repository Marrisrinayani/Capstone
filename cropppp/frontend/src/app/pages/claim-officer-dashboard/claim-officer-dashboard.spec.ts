import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { of } from 'rxjs';
import { ClaimOfficerDashboard } from './claim-officer-dashboard';
import { ClaimService } from '../../services/claim.service';
import { AuthService } from '../../services/auth.service';
import { AlertDialogService } from '../../services/alert-dialog.service';

describe('ClaimOfficerDashboard', () => {
  let component: ClaimOfficerDashboard;
  let fixture: ComponentFixture<ClaimOfficerDashboard>;

  beforeEach(async () => {
    const claimSpy = jasmine.createSpyObj('ClaimService', ['getPendingClaims', 'getClaimsByStatus', 'approveClaim', 'rejectClaim']);
    const authSpy = jasmine.createSpyObj('AuthService', ['userId', 'userName']);
    const alertSpy = jasmine.createSpyObj('AlertDialogService', ['success', 'error', 'info', 'warning']);
    const routerSpy = jasmine.createSpyObj('Router', ['navigate']);

    claimSpy.getPendingClaims.and.returnValue(of([]));

    await TestBed.configureTestingModule({
      imports: [ClaimOfficerDashboard],
      providers: [
        { provide: ClaimService, useValue: claimSpy },
        { provide: AuthService, useValue: authSpy },
        { provide: AlertDialogService, useValue: alertSpy },
        { provide: Router, useValue: routerSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(ClaimOfficerDashboard);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
