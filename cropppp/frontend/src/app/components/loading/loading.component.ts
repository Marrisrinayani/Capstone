import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { LoadingService } from '../../services/loading.service';

@Component({
  selector: 'app-loading',
  imports: [CommonModule],
  template: `
    @if (loadingService.isLoading()) {
      <div class="loading-overlay">
        <div class="loading-container">
          <div class="loading-symbol">
            <div class="leaf-spinner">
              <div class="leaf leaf-1"></div>
              <div class="leaf leaf-2"></div>
              <div class="leaf leaf-3"></div>
              <div class="leaf leaf-4"></div>
              <div class="center-dot"></div>
            </div>
          </div>
          <div class="loading-text">
            <h3>Kisan Kavach</h3>
            <p>Loading your dashboard...</p>
            <div class="loading-dots">
              <span class="dot dot-1"></span>
              <span class="dot dot-2"></span>
              <span class="dot dot-3"></span>
            </div>
          </div>
        </div>
      </div>
    }
  `,
  styleUrl: './loading.component.css'
})
export class LoadingComponent {
  public loadingService = inject(LoadingService);
}