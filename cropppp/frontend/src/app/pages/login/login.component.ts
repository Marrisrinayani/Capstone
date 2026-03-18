import { Component, OnInit, signal, computed, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router, ActivatedRoute, RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { AlertDialogService } from '../../services/alert-dialog.service';
import { CaptchaComponent } from '../../components/captcha/captcha.component';
import { AlertDialogComponent } from '../../components/alert-dialog/alert-dialog.component';
import { LoadingService } from '../../services/loading.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule, CaptchaComponent, AlertDialogComponent],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent implements OnInit {
  loginForm: FormGroup;
  
  // Signals for reactive state
  errorMessage = signal('');
  showPassword = signal(false);
  isInternal = signal(false);
  captchaValid = signal(false);

  // Computed signals
  hasError = computed(() => !!this.errorMessage());
  canSubmit!: any; // Will be initialized in constructor

  private fb = inject(FormBuilder);
  private authService = inject(AuthService);
  private alertDialog = inject(AlertDialogService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);
  public loadingService = inject(LoadingService);

  constructor() {
    this.loginForm = this.fb.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', Validators.required]
    });
    
    // Initialize canSubmit after form is created
    this.canSubmit = computed(() => this.loginForm.valid && this.captchaValid());
  }

  ngOnInit(): void {
    // Check if user is already logged in
    if (this.authService.isLoggedIn()) {
      this.redirectToDashboard();
      return;
    }

    // Check login type from query params
    this.route.queryParams.subscribe(params => {
      this.isInternal.set(params['type'] === 'internal');
    });
  }

  onSubmit(): void {
    if (this.loginForm.invalid) {
      this.alertDialog.error(
        'Form Incomplete',
        'Please fill in all required fields correctly.'
      );
      return;
    }

    if (!this.captchaValid()) {
      this.alertDialog.warning(
        'Security Verification Required',
        'Please complete the CAPTCHA verification before proceeding.'
      );
      return;
    }

    this.loadingService.show();
    this.errorMessage.set('');

    const credentials = this.loginForm.value;

    this.authService.login(credentials).subscribe({
      next: (response) => {
        console.log('Login successful:', response);
        
        // Validate role based on login type
        if (this.isInternal()) {
          // Internal login should only allow ADMIN and CLAIM_OFFICER
          if (response.role !== 'ADMIN' && response.role !== 'CLAIM_OFFICER') {
            this.alertDialog.error(
              'Access Denied',
              'Unauthorized access. This portal is for internal staff only.'
            );
            this.authService.logout();
            this.loadingService.hide();
            return;
          }
        } else {
          // Public login should only allow AGENT and FARMER
          if (response.role !== 'AGENT' && response.role !== 'FARMER') {
            this.alertDialog.error(
              'Wrong Portal',
              'Please use the Internal Access portal for staff login.'
            );
            this.authService.logout();
            this.loadingService.hide();
            return;
          }
        }

        this.loadingService.hide();
        this.redirectToDashboard();
      },
      error: (error) => {
        console.error('Login error:', error);
        this.alertDialog.error(
          'Login Failed',
          error.error?.message || 'Invalid email or password. Please check your credentials and try again.'
        );
        this.loadingService.hide();
        // Reset CAPTCHA on login failure for security
        this.captchaValid.set(false);
      }
    });
  }

  private redirectToDashboard(): void {
    const role = this.authService.userRole();
    
    switch (role) {
      case 'ADMIN':
        this.router.navigate(['/admin/dashboard']);
        break;
      case 'AGENT':
        this.router.navigate(['/agent/dashboard']);
        break;
      case 'CLAIM_OFFICER':
        this.router.navigate(['/officer/dashboard']);
        break;
      case 'FARMER':
        this.router.navigate(['/farmer/dashboard']);
        break;
      default:
        this.router.navigate(['/']);
    }
  }

  togglePasswordVisibility(): void {
    this.showPassword.update(value => !value);
  }

  onCaptchaValidation(isValid: boolean): void {
    this.captchaValid.set(isValid);
  }

  goBack(): void {
    this.router.navigate(['/']);
  }
}
