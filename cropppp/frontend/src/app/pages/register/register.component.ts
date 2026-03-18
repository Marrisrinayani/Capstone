import { Component, OnInit, signal, computed, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { LoadingService } from '../../services/loading.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  templateUrl: './register.component.html',
  styleUrl: './register.component.css'
})
export class RegisterComponent implements OnInit {
  registrationForm: FormGroup;
  
  // Signals for reactive state
  currentStep = signal(1);
  errorMessage = signal('');
  successMessage = signal('');
  showPassword = signal(false);
  passwordStrength = signal<'weak' | 'medium' | 'strong' | null>(null);

  // Computed signals
  hasError = computed(() => !!this.errorMessage());
  hasSuccess = computed(() => !!this.successMessage());
  isStep1 = computed(() => this.currentStep() === 1);
  isStep2 = computed(() => this.currentStep() === 2);
  
  // Password strength computed properties
  strengthWidth = computed(() => {
    switch (this.passwordStrength()) {
      case 'weak': return '25%';
      case 'medium': return '60%';
      case 'strong': return '100%';
      default: return '0%';
    }
  });
  
  strengthColor = computed(() => {
    switch (this.passwordStrength()) {
      case 'weak': return '#ef4444';
      case 'medium': return '#f59e0b';
      case 'strong': return '#10b981';
      default: return '#e5e7eb';
    }
  });
  
  strengthLabel = computed(() => {
    switch (this.passwordStrength()) {
      case 'weak': return 'Weak';
      case 'medium': return 'Medium';
      case 'strong': return 'Strong';
      default: return '';
    }
  });

  private fb = inject(FormBuilder);
  private authService = inject(AuthService);
  private router = inject(Router);
  public loadingService = inject(LoadingService);

  constructor() {
    this.registrationForm = this.fb.group({
      // Step 1: Account Details
      fullName: ['', Validators.required],
      phone: ['', [Validators.required, Validators.pattern(/^\+?[0-9]{10,15}$/)]],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(6)]],
      confirmPassword: ['', Validators.required],
      
      // Step 2: Profile Information
      aadhaarNumber: ['', [Validators.required, Validators.pattern(/^[0-9]{12}$/)]],
      address: ['', Validators.required],
      territory: ['', Validators.required],
      experienceYears: [0, [Validators.required, Validators.min(0)]]
    });
  }

  ngOnInit(): void {
    if (this.authService.isLoggedIn()) {
      this.router.navigate(['/']);
    }
    
    // Subscribe to password changes for strength indicator
    this.registrationForm.get('password')?.valueChanges.subscribe(password => {
      this.updatePasswordStrength(password || '');
    });
  }

  isFieldInvalid(fieldName: string): boolean {
    const field = this.registrationForm.get(fieldName);
    return !!(field && field.invalid && field.touched);
  }

  passwordMismatch(): boolean {
    const password = this.registrationForm.get('password');
    const confirmPassword = this.registrationForm.get('confirmPassword');
    return !!(password && confirmPassword && 
              password.value !== confirmPassword.value && 
              confirmPassword.touched);
  }

  isStep1Valid(): boolean {
    const step1Fields = ['fullName', 'phone', 'email', 'password', 'confirmPassword'];
    const allValid = step1Fields.every(field => this.registrationForm.get(field)?.valid);
    return allValid && !this.passwordMismatch();
  }

  nextStep(): void {
    if (this.isStep1Valid()) {
      this.currentStep.set(2);
    }
  }

  previousStep(): void {
    this.currentStep.set(1);
  }

  onSubmit(): void {
    if (this.registrationForm.invalid || this.passwordMismatch()) {
      Object.keys(this.registrationForm.controls).forEach(key => {
        this.registrationForm.get(key)?.markAsTouched();
      });
      return;
    }

    this.loadingService.show();
    this.errorMessage.set('');
    this.successMessage.set('');

    const formValue = this.registrationForm.value;
    const request = {
      email: formValue.email,
      password: formValue.password,
      fullName: formValue.fullName,
      phone: formValue.phone,
      aadhaarNumber: formValue.aadhaarNumber,
      address: formValue.address,
      territory: formValue.territory,
      experienceYears: formValue.experienceYears
    };

    this.authService.registerAgent(request).subscribe({
      next: (response) => {
        console.log('Registration successful:', response);
        this.successMessage.set('Registration successful! Your application is pending admin approval. You will be notified via email once approved.');
        this.loadingService.hide();
        
        // Redirect to login after 3 seconds
        setTimeout(() => {
          this.router.navigate(['/login']);
        }, 3000);
      },
      error: (error) => {
        console.error('Registration error:', error);
        this.errorMessage.set(error.error?.message || 'Registration failed. Please try again.');
        this.loadingService.hide();
      }
    });
  }

  goBack(): void {
    this.router.navigate(['/']);
  }

  private updatePasswordStrength(password: string): void {
    if (!password) {
      this.passwordStrength.set(null);
      return;
    }
    
    if (password.length < 6) {
      this.passwordStrength.set('weak');
    } else if (password.length <= 8) {
      this.passwordStrength.set('medium');
    } else {
      this.passwordStrength.set('strong');
    }
  }
}
