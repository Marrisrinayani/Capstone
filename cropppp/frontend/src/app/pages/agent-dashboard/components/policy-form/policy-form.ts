import { Component, OnInit, signal, computed, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { AgentService, FarmerResponse } from '../../../../services/agent.service';
import { PolicyService, PolicyResponse } from '../../../../services/policy.service';
import { AuthService } from '../../../../services/auth.service';
import { NavbarComponent } from '../../../../components/navbar/navbar.component';
import { LoadingService } from '../../../../services/loading.service';

@Component({
  selector: 'app-policy-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule, NavbarComponent],
  templateUrl: './policy-form.html',
  styleUrl: './policy-form.css',
})
export class PolicyForm implements OnInit {
  subscriptionForm: FormGroup;
  errorMessage = signal('');
  successMessage = signal('');

  farmers = signal<FarmerResponse[]>([]);
  policies = signal<PolicyResponse[]>([]);

  selectedFarmerId = signal<number | null>(null);
  selectedPolicyId = signal<number | null>(null);

  selectedFarmer = computed(() => this.farmers().find(f => f.userId === Number(this.selectedFarmerId())));
  selectedPolicy = computed(() => this.policies().find(p => p.policyId === Number(this.selectedPolicyId())));

  landSize = signal<number>(0);

  totalCoverage = computed(() => {
    const area = this.landSize();
    const policy = this.selectedPolicy();
    if (area > 0 && policy) {
      return area * policy.coverageAmount;
    }
    return 0;
  });

  premiumAmount = computed(() => {
    const coverage = this.totalCoverage();
    const policy = this.selectedPolicy();
    if (coverage && policy) {
      return (coverage * policy.premiumPercentage) / 100;
    }
    return 0;
  });

  numberOfInstallments = signal<number>(1);

  installmentAmount = computed(() => {
    const premium = this.premiumAmount();
    const count = this.numberOfInstallments();
    if (premium > 0 && count > 0) {
      return premium / count;
    }
    return 0;
  });

  isSingleDayPolicy = signal<boolean>(false);

  todayDate: string = new Date().toISOString().split('T')[0];

  private fb = inject(FormBuilder);
  private agentService = inject(AgentService);
  private policyService = inject(PolicyService);
  private authService = inject(AuthService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  public loadingService = inject(LoadingService);

  constructor() {
    this.subscriptionForm = this.fb.group({
      farmerId: [null, Validators.required],
      policyId: [null, Validators.required],
      landArea: [null, [Validators.required, Validators.min(0.1)]],
      startDate: ['', Validators.required],
      endDate: ['', Validators.required],
      numberOfInstallments: [1, [Validators.required, Validators.min(1), Validators.max(24)]],
      installmentType: ['MONTHLY', Validators.required]
    });

    // Sync form values to signals for reactive computation
    this.subscriptionForm.get('farmerId')?.valueChanges.subscribe((val: any) => {
      this.selectedFarmerId.set(val);
      const farmer = this.farmers().find(f => f.userId === Number(val));
      if (farmer) {
        this.subscriptionForm.patchValue({ landArea: farmer.landSizeAcres }, { emitEvent: true });
      }
    });
    this.subscriptionForm.get('policyId')?.valueChanges.subscribe((val: any) => this.selectedPolicyId.set(val));
    this.subscriptionForm.get('landArea')?.valueChanges.subscribe((val: any) => this.landSize.set(val));
    this.subscriptionForm.get('numberOfInstallments')?.valueChanges.subscribe((val: any) => this.numberOfInstallments.set(val));

    const checkSingleDayPolicy = () => {
      const start = this.subscriptionForm.get('startDate')?.value;
      const end = this.subscriptionForm.get('endDate')?.value;
      if (start && end) {
        const d1 = new Date(start);
        const d2 = new Date(end);
        const diffTime = d2.getTime() - d1.getTime();
        const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));

        if (diffDays <= 1) {
          this.isSingleDayPolicy.set(true);
          this.subscriptionForm.patchValue({ numberOfInstallments: 1, installmentType: 'ONE_TIME' }, { emitEvent: false });
          this.subscriptionForm.get('numberOfInstallments')?.disable();
          this.subscriptionForm.get('installmentType')?.disable();
          this.numberOfInstallments.set(1);
        } else {
          this.isSingleDayPolicy.set(false);
          this.subscriptionForm.get('numberOfInstallments')?.enable();
          this.subscriptionForm.get('installmentType')?.enable();
        }
      }
    };

    this.subscriptionForm.get('startDate')?.valueChanges.subscribe(() => checkSingleDayPolicy());
    this.subscriptionForm.get('endDate')?.valueChanges.subscribe(() => checkSingleDayPolicy());
  }

  ngOnInit(): void {
    // Only fetch agent farmers if they are an agent
    if (this.authService.hasRole('FARMER')) {
      const selfId = this.authService.userId()!;
      this.farmers.set([{
        userId: selfId,
        fullName: this.authService.userName()!
      } as FarmerResponse]);
      this.subscriptionForm.patchValue({ farmerId: selfId });
    } else {
      this.loadFarmers();
    }

    this.loadPolicies();

    // Check for farmerId in query params or route params
    this.route.params.subscribe(params => {
      if (params['farmerId'] && !this.authService.hasRole('FARMER')) {
        this.subscriptionForm.patchValue({ farmerId: Number(params['farmerId']) });
      }
    });

    this.route.queryParams.subscribe(params => {
      if (params['farmerId']) {
        this.subscriptionForm.patchValue({ farmerId: Number(params['farmerId']) });
      }
    });
  }

  loadFarmers(): void {
    this.agentService.getAgentFarmers().subscribe({
      next: (data: FarmerResponse[]) => this.farmers.set(data),
      error: (err: any) => console.error('Error loading farmers:', err)
    });
  }

  loadPolicies(): void {
    this.policyService.getActivePolicies().subscribe({
      next: (data: PolicyResponse[]) => this.policies.set(data),
      error: (err: any) => console.error('Error loading policies:', err)
    });
  }

  onSubmit(): void {
    if (this.subscriptionForm.invalid) {
      Object.keys(this.subscriptionForm.controls).forEach(key => {
        this.subscriptionForm.get(key)?.markAsTouched();
      });
      this.errorMessage.set('Please fill in all mandatory fields correctly, including the land area.');
      return;
    }

    this.loadingService.show();
    this.errorMessage.set('');

    this.agentService.createSubscription(this.subscriptionForm.getRawValue()).subscribe({
      next: () => {
        this.successMessage.set('Policy applied successfully! Activating coverage...');
        this.loadingService.hide();
        const redirectUrl = this.authService.hasRole('FARMER') ? '/farmer/dashboard' : '/agent/dashboard';
        setTimeout(() => this.router.navigate([redirectUrl], { queryParams: { tab: 'subscriptions' } }), 1500);
      },
      error: (err: any) => {
        this.errorMessage.set(err.error?.message || 'Failed to sell policy');
        this.loadingService.hide();
      }
    });
  }

  isFieldInvalid(fieldName: string): boolean {
    const field = this.subscriptionForm.get(fieldName);
    return !!(field && field.invalid && field.touched);
  }

  goBack(): void {
    if (this.authService.hasRole('FARMER')) {
      this.router.navigate(['/farmer/dashboard']);
    } else {
      this.router.navigate(['/agent/dashboard']);
    }
  }
}
