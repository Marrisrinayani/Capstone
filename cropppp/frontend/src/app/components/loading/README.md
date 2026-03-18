# Global Loading System

This system provides a beautiful agricultural-themed global loading indicator with a minimum 2-second display time for better user experience.

## Features

### Enhanced Loading Experience
- **Minimum 2-second loading time** for consistent UX
- **Agricultural leaf spinner** representing the farming theme
- **Professional gradient overlay** with backdrop blur
- **Animated loading text** with bouncing dots
- **Responsive design** that works on all devices
- **Dark mode support** with system preference detection

### LoadingService
- Manages global loading state using Angular signals
- Tracks active HTTP requests count
- Provides `isLoading` computed signal for components

### LoadingInterceptor
- Functional HTTP interceptor with 2-second minimum delay
- Automatically shows/hides loading for all HTTP requests
- Uses `delay(2000)` operator for minimum loading time
- Supports skipping loading with `X-Skip-Loading` header

### LoadingComponent
- Beautiful agricultural-themed loading overlay
- Leaf spinner animation representing crop growth
- "Kisan Kavach" branding with professional styling
- Glassmorphism design with backdrop blur effects

## Visual Design

### Loading Symbol
- **4 rotating leaves** in green gradient colors
- **Center pulsing dot** in orange (#FF6B35)
- **Smooth rotation** and scaling animations
- **Agricultural theme** perfect for farming app

### Typography & Colors
- **Poppins font** for consistency
- **Green gradient background** (#1B5E20 to #2E7D32)
- **White glassmorphism card** with blur effects
- **Professional spacing** and typography hierarchy

## Usage

### Automatic Loading (Default)
All HTTP requests automatically show loading for minimum 2 seconds:

```typescript
// This will show loading for at least 2 seconds
this.http.get('/api/data').subscribe(data => {
  // Loading automatically hidden after 2 seconds + request time
});
```

### Skip Loading for Specific Requests
Use the utility method to skip loading for certain requests:

```typescript
import { LoadingService } from '../services/loading.service';

// Skip loading for this request
this.http.get('/api/background-data', {
  headers: LoadingService.skipLoadingHeaders()
}).subscribe(data => {
  // No loading indicator shown
});
```

### Manual Loading Control
Access the LoadingService directly for manual control:

```typescript
constructor(private loadingService: LoadingService) {}

manualOperation() {
  this.loadingService.show();
  
  // Do some work
  setTimeout(() => {
    this.loadingService.hide();
  }, 3000);
}

// Check loading state
get isLoading() {
  return this.loadingService.isLoading();
}
```

## Technical Implementation

### Interceptor Configuration
```typescript
// 2-second minimum delay for better UX
return next(req).pipe(
  delay(2000),
  finalize(() => {
    if (!skipLoading) {
      loadingService.hide();
    }
  })
);
```

### Animation Details
- **Leaf rotation**: 3s linear infinite rotation
- **Leaf pulsing**: 1.5s ease-in-out with staggered delays
- **Center dot**: 2s pulsing with expanding shadow
- **Loading dots**: 1.4s bouncing animation with delays

### Responsive Breakpoints
- **Mobile (≤480px)**: Smaller spinner, adjusted padding
- **Desktop**: Full-size animations and spacing
- **Dark mode**: Automatic system preference detection

## Benefits

- ✅ **Professional appearance** suitable for business presentations
- ✅ **Agricultural theme** that matches the farming domain
- ✅ **Consistent 2-second minimum** prevents flash loading
- ✅ **Smooth animations** that don't distract users
- ✅ **Accessible design** with proper contrast and sizing
- ✅ **Performance optimized** with CSS animations only