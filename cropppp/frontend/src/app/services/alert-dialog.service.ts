import { Injectable, signal } from '@angular/core';

export interface AlertDialogConfig {
  title: string;
  message: string;
  type: 'success' | 'error' | 'warning' | 'info';
  showCancel?: boolean;
  confirmText?: string;
  cancelText?: string;
}

@Injectable({
  providedIn: 'root'
})
export class AlertDialogService {
  private isOpenSignal = signal(false);
  private configSignal = signal<AlertDialogConfig>({
    title: '',
    message: '',
    type: 'info'
  });
  private resolveCallback: ((value: boolean) => void) | null = null;

  readonly isOpen = this.isOpenSignal.asReadonly();
  readonly config = this.configSignal.asReadonly();

  // Success Alert Dialog
  success(title: string, message: string, showCancel = false): Promise<boolean> {
    return this.show({
      title,
      message,
      type: 'success',
      showCancel,
      confirmText: 'OK',
      cancelText: 'Cancel'
    });
  }

  // Error Alert Dialog
  error(title: string, message: string, showCancel = false): Promise<boolean> {
    return this.show({
      title,
      message,
      type: 'error',
      showCancel,
      confirmText: 'OK',
      cancelText: 'Cancel'
    });
  }

  // Warning Alert Dialog
  warning(title: string, message: string, showCancel = true): Promise<boolean> {
    return this.show({
      title,
      message,
      type: 'warning',
      showCancel,
      confirmText: 'Proceed',
      cancelText: 'Cancel'
    });
  }

  // Info Alert Dialog
  info(title: string, message: string, showCancel = false): Promise<boolean> {
    return this.show({
      title,
      message,
      type: 'info',
      showCancel,
      confirmText: 'OK',
      cancelText: 'Cancel'
    });
  }

  // Generic show method
  private show(config: AlertDialogConfig): Promise<boolean> {
    this.configSignal.set(config);
    this.isOpenSignal.set(true);

    return new Promise((resolve) => {
      this.resolveCallback = resolve;
    });
  }

  // Handle user action
  handleAction(confirmed: boolean): void {
    this.isOpenSignal.set(false);
    if (this.resolveCallback) {
      this.resolveCallback(confirmed);
      this.resolveCallback = null;
    }
  }
}