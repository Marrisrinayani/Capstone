import { Component, OnInit, signal, output, inject, input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CaptchaService, CaptchaChallenge } from '../../services/captcha.service';

@Component({
  selector: 'app-captcha',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './captcha.component.html',
  styleUrl: './captcha.component.css'
})
export class CaptchaComponent implements OnInit {
  // Input properties
  disabled = input(false);
  
  // Output events
  validationChange = output<boolean>();
  
  // Internal state
  userInput = signal('');
  isValid = signal(false);
  showError = signal(false);
  
  private captchaService = inject(CaptchaService);
  
  // Current challenge
  get challenge(): CaptchaChallenge | null {
    return this.captchaService.challenge();
  }

  ngOnInit(): void {
    this.generateNewChallenge();
  }

  generateNewChallenge(): void {
    this.captchaService.generateChallenge();
    this.resetValidation();
  }

  onInputChange(value: string): void {
    this.userInput.set(value);
    this.validateInput();
  }

  validateInput(): void {
    const input = this.userInput().trim();
    const challenge = this.challenge;
    
    if (!input || !challenge) {
      this.setValidation(false);
      return;
    }

    const isValid = this.captchaService.validateAnswer(input, challenge.id);
    this.setValidation(isValid);
    
    if (!isValid && input.length >= challenge.code.length) {
      this.showError.set(true);
      setTimeout(() => this.showError.set(false), 3000);
    }
  }

  refreshChallenge(): void {
    this.captchaService.refreshChallenge();
    this.resetValidation();
  }

  private setValidation(valid: boolean): void {
    this.isValid.set(valid);
    this.validationChange.emit(valid);
  }

  private resetValidation(): void {
    this.userInput.set('');
    this.setValidation(false);
    this.showError.set(false);
  }
}