import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { of } from 'rxjs';
import { FarmerForm } from './farmer-form';
import { AgentService } from '../../../../services/agent.service';
import { AlertDialogService } from '../../../../services/alert-dialog.service';

describe('FarmerForm', () => {
  let component: FarmerForm;
  let fixture: ComponentFixture<FarmerForm>;

  beforeEach(async () => {
    const agentSpy = jasmine.createSpyObj('AgentService', ['registerFarmer']);
    const alertSpy = jasmine.createSpyObj('AlertDialogService', ['success', 'error']);
    const routerSpy = jasmine.createSpyObj('Router', ['navigate']);

    await TestBed.configureTestingModule({
      imports: [FarmerForm],
      providers: [
        { provide: AgentService, useValue: agentSpy },
        { provide: AlertDialogService, useValue: alertSpy },
        { provide: Router, useValue: routerSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(FarmerForm);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
