import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { finalize } from 'rxjs/operators';
import { LoadingService } from '../services/loading.service';

export const loadingInterceptor: HttpInterceptorFn = (req, next) => {
  const loadingService = inject(LoadingService);
  
  // Skip loading for certain requests
  const skipLoading = req.headers.has('X-Skip-Loading') || 
                     shouldSkipLoading(req.url, req.method);
  
  if (!skipLoading) {
    loadingService.show();
  }

  return next(req).pipe(
    finalize(() => {
      if (!skipLoading) {
        loadingService.hide();
      }
    })
  );
};

// Helper function to determine if loading should be skipped
function shouldSkipLoading(url: string, method: string): boolean {
  // Skip loading for quick GET requests that are used for navigation/validation
  const quickEndpoints = [
    '/api/v1/debug/',
    '/api/v1/auth/validate',
    '/api/v1/notifications/unread-count'
  ];
  
  // Skip loading for GET requests to quick endpoints
  if (method === 'GET' && quickEndpoints.some(endpoint => url.includes(endpoint))) {
    return true;
  }
  
  // Skip loading for very fast operations (like validation checks)
  const fastOperations = [
    'validate',
    'check',
    'ping',
    'health'
  ];
  
  if (fastOperations.some(op => url.toLowerCase().includes(op))) {
    return true;
  }
  
  return false;
}