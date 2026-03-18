import { Component, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AgentService } from '../../../../services/agent.service';
import { NavbarComponent } from '../../../../components/navbar/navbar.component';
import { LoadingService } from '../../../../services/loading.service';
import { TranslationService } from '../../../../services/translation.service';

@Component({
  selector: 'app-farmer-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule, NavbarComponent],
  templateUrl: './farmer-form.html',
  styleUrl: './farmer-form.css',
})
export class FarmerForm implements OnInit {
  farmerForm: FormGroup;
  errorMessage = signal('');
  successMessage = signal('');

  private fb = inject(FormBuilder);
  private agentService = inject(AgentService);
  private router = inject(Router);
  public loadingService = inject(LoadingService);
  public translationService = inject(TranslationService);

  // Computed signal for easy access in template
  lang = this.translationService.currentLanguage;

  getTranslation(key: string): string {
    return this.translationService.translate(key);
  }

  toggleLanguage(): void {
    const nextLang = this.lang() === 'en' ? 'te' : 'en';
    this.translationService.setLanguage(nextLang);
  }

  constructor() {
    this.farmerForm = this.fb.group({
      fullName: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      phone: ['', [Validators.required, Validators.pattern(/^\+?[0-9]{10,15}$/)]],
      password: ['', [Validators.required, Validators.minLength(6)]],
      aadhaarNumber: ['', [Validators.required, Validators.pattern(/^[0-9]{12}$/)]],
      address: ['', Validators.required],
      landSizeAcres: [0, [Validators.required, Validators.min(0)]]
    });
  }

  ngOnInit(): void { }

  onSubmit(): void {
    if (this.farmerForm.invalid) {
      Object.keys(this.farmerForm.controls).forEach(key => {
        this.farmerForm.get(key)?.markAsTouched();
      });
      this.errorMessage.set('Please fill all required fields correctly');
      return;
    }

    this.loadingService.show();
    this.errorMessage.set('');

    this.agentService.onboardFarmer(this.farmerForm.value).subscribe({
      next: () => {
        this.successMessage.set('Farmer onboarded successfully!');
        this.loadingService.hide();
        setTimeout(() => this.router.navigate(['/agent/dashboard']), 1500);
      },
      error: (err) => {
        this.errorMessage.set(err.error?.message || 'Onboarding failed');
        this.loadingService.hide();
      }
    });
  }

  isFieldInvalid(fieldName: string): boolean {
    const field = this.farmerForm.get(fieldName);
    return !!(field && field.invalid && field.touched);
  }

  goBack(): void {
    this.router.navigate(['/agent/dashboard']);
  }
}
