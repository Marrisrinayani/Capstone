import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { LoadingComponent } from './components/loading/loading.component';
import { ConfirmDialogComponent } from './components/confirm-dialog/confirm-dialog.component';
import { inject } from '@angular/core';
import { LoadingService } from './services/loading.service';
import { Router, NavigationEnd, NavigationCancel, NavigationError, NavigationStart } from '@angular/router';
import { filter, take } from 'rxjs';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, LoadingComponent, ConfirmDialogComponent],
  template: `
    <router-outlet></router-outlet>
    <app-loading></app-loading>
    <app-confirm-dialog></app-confirm-dialog>
  `
})
export class AppComponent {
  title = 'Kisan Kavach';
  private loadingService = inject(LoadingService);
  private router = inject(Router);

  constructor() {
    // Show premium splash on application bootstrap/reload
    this.loadingService.show();

    // Hide once initial navigation settles
    this.router.events.pipe(
      filter(event => 
        event instanceof NavigationEnd || 
        event instanceof NavigationError || 
        event instanceof NavigationCancel
      ),
      take(1)
    ).subscribe(() => {
      // Small delay for premium feel
      setTimeout(() => {
        this.loadingService.hide();
      }, 1500);
    });
  }
}
