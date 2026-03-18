import { Component, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { PolicyService, PolicyResponse } from '../../../../services/policy.service';
import { NavbarComponent } from '../../../../components/navbar/navbar.component';
import { LoadingService } from '../../../../services/loading.service';

@Component({
    selector: 'app-policy-management-form',
    standalone: true,
    imports: [CommonModule, ReactiveFormsModule, NavbarComponent],
    templateUrl: './policy-management-form.html',
    styleUrl: './policy-management-form.css',
})
export class PolicyManagementForm implements OnInit {
    editingPolicy: PolicyResponse | null = null;

    policyForm: FormGroup;
    errorMessage = signal('');
    successMessage = signal('');

    private fb = inject(FormBuilder);
    private policyService = inject(PolicyService);
    private router = inject(Router);
    public loadingService = inject(LoadingService);

    constructor() {
        this.policyForm = this.fb.group({
            policyCode: ['', Validators.required],
            policyName: ['', Validators.required],
            cropType: ['', Validators.required],
            coverageAmount: [0, [Validators.required, Validators.min(0)]],
            premiumPercentage: [0, [Validators.required, Validators.min(0)]],
            description: ['', Validators.required],
            termsConditions: ['', Validators.required]
        });
    }

    ngOnInit(): void {
        const NavigationState = history.state;
        if (NavigationState && NavigationState.policy) {
            this.editingPolicy = NavigationState.policy;
            this.policyForm.patchValue(this.editingPolicy!);
        }
    }

    onSubmit(): void {
        if (this.policyForm.invalid) {
            Object.keys(this.policyForm.controls).forEach(key => {
                this.policyForm.get(key)?.markAsTouched();
            });
            return;
        }

        this.loadingService.show();
        this.errorMessage.set('');
        this.successMessage.set('');

        const request = this.policyForm.value;
        const operation = this.editingPolicy
            ? this.policyService.updatePolicy(this.editingPolicy.policyId, request)
            : this.policyService.createPolicy(request);

        operation.subscribe({
            next: () => {
                this.successMessage.set(`Policy ${this.editingPolicy ? 'updated' : 'created'} successfully!`);
                this.loadingService.hide();
                setTimeout(() => this.router.navigate(['/admin/dashboard']), 1500);
            },
            error: (err) => {
                this.errorMessage.set(err.error?.message || 'Operation failed');
                this.loadingService.hide();
            }
        });
    }

    cancel(): void {
        this.router.navigate(['/admin/dashboard']);
    }

    isFieldInvalid(fieldName: string): boolean {
        const field = this.policyForm.get(fieldName);
        return !!(field && field.invalid && field.touched);
    }
}
