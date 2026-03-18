import { Component, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AdminService } from '../../../../services/admin.service';
import { NavbarComponent } from '../../../../components/navbar/navbar.component';
import { LoadingService } from '../../../../services/loading.service';

@Component({
    selector: 'app-officer-registration-form',
    standalone: true,
    imports: [CommonModule, ReactiveFormsModule, NavbarComponent],
    templateUrl: './officer-registration-form.html',
    styleUrl: './officer-registration-form.css',
})
export class OfficerRegistrationForm {

    officerForm: FormGroup;
    errorMessage = signal('');
    successMessage = signal('');

    private fb = inject(FormBuilder);
    private adminService = inject(AdminService);
    private router = inject(Router);
    public loadingService = inject(LoadingService);

    constructor() {
        this.officerForm = this.fb.group({
            fullName: ['', Validators.required],
            email: ['', [Validators.required, Validators.email]],
            phone: ['', [Validators.required, Validators.pattern(/^\+?[0-9]{10,15}$/)]],
            password: ['', [Validators.required, Validators.minLength(6)]]
        });
    }

    onSubmit(): void {
        if (this.officerForm.invalid) {
            Object.keys(this.officerForm.controls).forEach(key => {
                this.officerForm.get(key)?.markAsTouched();
            });
            return;
        }

        this.loadingService.show();
        this.errorMessage.set('');
        this.successMessage.set('');

        this.adminService.registerClaimOfficer(this.officerForm.value).subscribe({
            next: () => {
                this.successMessage.set('Claim officer registered successfully!');
                this.loadingService.hide();
                setTimeout(() => {
                    this.router.navigate(['/admin/dashboard']);
                }, 1500);
            },
            error: (err) => {
                this.errorMessage.set(err.error?.message || 'Registration failed');
                this.loadingService.hide();
            }
        });
    }

    cancel(): void {
        this.router.navigate(['/admin/dashboard']);
    }

    isFieldInvalid(fieldName: string): boolean {
        const field = this.officerForm.get(fieldName);
        return !!(field && field.invalid && field.touched);
    }
}
