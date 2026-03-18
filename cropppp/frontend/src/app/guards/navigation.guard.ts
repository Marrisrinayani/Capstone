import { inject } from '@angular/core';
import { CanDeactivateFn } from '@angular/router';
import { ConfirmService } from '../services/confirm.service';
import { AuthService } from '../services/auth.service';

export const navigationGuard: CanDeactivateFn<any> = (component, currentRoute, currentState, nextState) => {
    const confirmService = inject(ConfirmService);
    const authService = inject(AuthService);

    // If the user is already logged out via the navbar, let them navigate immediately
    if (!authService.isLoggedIn()) {
        return true;
    }

    // Allow seamless internal navigation (between forms, dashboards, and farmer views)
    if (nextState) {
        const url = nextState.url;
        if (url.startsWith('/agent') || url.startsWith('/farmer') || url.startsWith('/admin') || url.startsWith('/officer')) {
            return true;
        }
    }

    // If attempting to navigate back to landing page/login while logged in, trigger confirm dialogue
    return confirmService.confirm('Are you sure you want to logout?').then(confirmed => {
        if (confirmed) {
            authService.clearSession();
            return true;
        }
        return false;
    });
};
