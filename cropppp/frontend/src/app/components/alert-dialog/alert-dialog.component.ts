import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AlertDialogService } from '../../services/alert-dialog.service';

@Component({
  selector: 'app-alert-dialog',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './alert-dialog.component.html',
  styleUrl: './alert-dialog.component.css'
})
export class AlertDialogComponent {
  public alertService = inject(AlertDialogService);

  onConfirm(): void {
    this.alertService.handleAction(true);
  }

  onCancel(): void {
    this.alertService.handleAction(false);
  }

  getIconSvg(): string {
    const config = this.alertService.config();
    switch (config.type) {
      case 'success':
        return `<path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"></path>`;
      case 'error':
        return `<path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>`;
      case 'warning':
        return `<path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-2.5L13.732 4c-.77-.833-1.964-.833-2.732 0L3.732 16.5c-.77.833.192 2.5 1.732 2.5z"></path>`;
      case 'info':
      default:
        return `<path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path>`;
    }
  }

  getIconClass(): string {
    const config = this.alertService.config();
    switch (config.type) {
      case 'success':
        return 'dialog-icon-success';
      case 'error':
        return 'dialog-icon-error';
      case 'warning':
        return 'dialog-icon-warning';
      case 'info':
      default:
        return 'dialog-icon-info';
    }
  }

  getConfirmButtonClass(): string {
    const config = this.alertService.config();
    switch (config.type) {
      case 'success':
        return 'btn-success';
      case 'error':
        return 'btn-error';
      case 'warning':
        return 'btn-warning';
      case 'info':
      default:
        return 'btn-info';
    }
  }
}