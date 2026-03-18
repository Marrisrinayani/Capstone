import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { of } from 'rxjs';
import { AdminDashboard } from './admin-dashboard';
import { AdminService } from '../../services/admin.service';
import { AuthService } from '../../services/auth.service';
import { PolicyService } from '../../services/policy.service';
import { ClaimService } from '../../services/claim.service';
import { AlertDialogService } from '../../services/alert-dialog.service';

describe('AdminDashboard', () => {
  let component: AdminDashboard;
  let fixture: ComponentFixture<AdminDashboard>;

  beforeEach(async () => {
    const adminSpy = jasmine.createSpyObj('AdminService', ['getUsers', 'getDashboardStats']);
    const authSpy = jasmine.createSpyObj('AuthService', ['userId', 'userName']);
    const policySpy = jasmine.createSpyObj('PolicyService', ['getAllPolicies']);
    const claimSpy = jasmine.createSpyObj('ClaimService', ['getAllClaims']);
    const alertSpy = jasmine.createSpyObj('AlertDialogService', ['show']);
    const routerSpy = jasmine.createSpyObj('Router', ['navigate']);

    adminSpy.getUsers.and.returnValue(of([]));
    adminSpy.getDashboardStats.and.returnValue(of({}));
    policySpy.getAllPolicies.and.returnValue(of([]));
    claimSpy.getAllClaims.and.returnValue(of([]));

    await TestBed.configureTestingModule({
      imports: [AdminDashboard],
      providers: [
        { provide: AdminService, useValue: adminSpy },
        { provide: AuthService, useValue: authSpy },
        { provide: PolicyService, useValue: policySpy },
        { provide: ClaimService, useValue: claimSpy },
        { provide: AlertDialogService, useValue: alertSpy },
        { provide: Router, useValue: routerSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(AdminDashboard);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
