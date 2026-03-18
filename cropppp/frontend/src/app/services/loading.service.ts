import { Injectable, signal, computed, effect } from '@angular/core';
import { HttpHeaders } from '@angular/common/http';

@Injectable({
  providedIn: 'root'
})
export class LoadingService {
  private activeRequests = signal(0);
  
  // Public readonly computed signal for components to subscribe to
  public readonly isLoading = computed(() => this.activeRequests() > 0);

  show(): void {
    this.activeRequests.update(count => count + 1);
  }

  hide(): void {
    this.activeRequests.update(count => Math.max(0, count - 1));
  }

  reset(): void {
    this.activeRequests.set(0);
  }

  // Utility method to create headers that skip loading
  static skipLoadingHeaders(): HttpHeaders {
    return new HttpHeaders().set('X-Skip-Loading', 'true');
  }

  // Utility method to create headers for quick operations
  static quickRequestHeaders(): HttpHeaders {
    return new HttpHeaders().set('X-Skip-Loading', 'true');
  }
}