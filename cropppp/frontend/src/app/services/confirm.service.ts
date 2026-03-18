import { Injectable, signal } from '@angular/core';

@Injectable({
    providedIn: 'root'
})
export class ConfirmService {
    private isOpenSignal = signal(false);
    private messageSignal = signal('');
    private resolveCallback: ((value: boolean) => void) | null = null;

    readonly isOpen = this.isOpenSignal.asReadonly();
    readonly message = this.messageSignal.asReadonly();

    confirm(message: string): Promise<boolean> {
        this.messageSignal.set(message);
        this.isOpenSignal.set(true);

        return new Promise((resolve) => {
            this.resolveCallback = resolve;
        });
    }

    handleAction(confirmed: boolean): void {
        this.isOpenSignal.set(false);
        if (this.resolveCallback) {
            this.resolveCallback(confirmed);
            this.resolveCallback = null;
        }
    }
}
