# Dashboard Header Component

A reusable, clean dashboard header component for consistent layout across all Kisan Kavach dashboards.

## Features

- ✅ Consistent horizontal layout with flexbox
- ✅ Title and subtitle on the left
- ✅ Search bar and action buttons on the right
- ✅ Fully responsive design
- ✅ Clean enterprise SaaS styling
- ✅ Support for custom action buttons via ng-content
- ✅ Optional search functionality

## Component Structure

```
dashboard-header/
├── dashboard-header.component.ts
├── dashboard-header.component.html
├── dashboard-header.component.css
└── README.md
```

## Usage

### 1. Import the Component

```typescript
import { DashboardHeaderComponent } from '../../components/dashboard-header/dashboard-header.component';

@Component({
  selector: 'app-your-dashboard',
  imports: [CommonModule, DashboardHeaderComponent],
  // ...
})
```

### 2. Basic Usage (Title + Subtitle + Search)

```html
<app-dashboard-header
  [title]="'Admin Dashboard'"
  [subtitle]="'Welcome back, John Doe!'"
  [showSearch]="true"
  [searchPlaceholder]="'Search anything...'"
  [searchValue]="searchQuery()"
  (searchValueChange)="searchQuery.set($event)">
</app-dashboard-header>
```

### 3. Without Search

```html
<app-dashboard-header
  [title]="'Agent Dashboard'"
  [subtitle]="'Manage your farmers and policies'"
  [showSearch]="false">
</app-dashboard-header>
```

### 4. With Custom Action Buttons

```html
<app-dashboard-header
  [title]="'Policy Management'"
  [subtitle]="'Create and manage insurance policies'"
  [showSearch]="true"
  [searchValue]="searchQuery()"
  (searchValueChange)="searchQuery.set($event)">
  
  <!-- Custom action buttons via ng-content -->
  <button class="btn-primary" (click)="createPolicy()">
    + Create Policy
  </button>
  <button class="btn-secondary" (click)="exportData()">
    Export
  </button>
</app-dashboard-header>
```

### 5. Dynamic Title and Subtitle

```html
<app-dashboard-header
  [title]="dashboardTitle()"
  [subtitle]="'Welcome, ' + userName() + '!'"
  [showSearch]="true"
  [searchValue]="searchQuery()"
  (searchValueChange)="handleSearch($event)">
</app-dashboard-header>
```

## Input Properties

| Property | Type | Default | Description |
|----------|------|---------|-------------|
| `title` | `string` | `''` | Main dashboard title (required) |
| `subtitle` | `string` | `''` | Optional subtitle text |
| `showSearch` | `boolean` | `true` | Show/hide search bar |
| `searchPlaceholder` | `string` | `'Search...'` | Placeholder text for search input |
| `searchValue` | `string` | `''` | Current search value (two-way binding) |

## Output Events

| Event | Type | Description |
|-------|------|-------------|
| `searchValueChange` | `EventEmitter<string>` | Emits when search value changes |

## Styling

The component uses the following design specifications:

### Typography
- **Title**: 28px, font-weight 700, color #1a1a1a
- **Subtitle**: 14px, color #6b7280
- **Font Family**: Poppins

### Layout
- **Display**: Flexbox
- **Justify Content**: space-between
- **Align Items**: center
- **Padding**: 1.5rem 2rem
- **Border Radius**: 16px
- **Background**: white
- **Box Shadow**: 0 2px 8px rgba(0, 0, 0, 0.04)

### Search Input
- **Width**: 280px (desktop)
- **Padding**: 10px 14px 10px 40px
- **Border**: 2px solid #e5e7eb
- **Border Radius**: 12px
- **Background**: #f9fafb
- **Focus Border**: #2E7D32 (green)
- **Focus Shadow**: 0 0 0 3px rgba(46, 125, 50, 0.1)

### Responsive Behavior
- **Desktop (>1024px)**: Horizontal layout, search width 280px
- **Tablet (768-1024px)**: Horizontal layout, search width 220px
- **Mobile (<768px)**: Vertical stack, full-width search

## Examples

### Admin Dashboard
```html
<app-dashboard-header
  [title]="'Admin Dashboard'"
  [subtitle]="'Welcome back, ' + authService.userName() + '!'"
  [showSearch]="true"
  [searchPlaceholder]="'Search anything...'"
  [searchValue]="searchQuery()"
  (searchValueChange)="searchQuery.set($event)">
</app-dashboard-header>
```

### Agent Dashboard
```html
<app-dashboard-header
  [title]="'Agent Dashboard'"
  [subtitle]="'Welcome, ' + authService.userName() + '! Manage your farmers, policies, and claims.'"
  [showSearch]="false">
</app-dashboard-header>
```

### Claim Officer Dashboard
```html
<app-dashboard-header
  [title]="'Claim Officer Dashboard'"
  [subtitle]="'Welcome, ' + authService.userName() + '! Review and process insurance claims efficiently.'"
  [showSearch]="true"
  [searchPlaceholder]="'Search claims...'"
  [searchValue]="searchQuery()"
  (searchValueChange)="searchQuery.set($event)">
</app-dashboard-header>
```

## Component TypeScript

```typescript
import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-dashboard-header',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './dashboard-header.component.html',
  styleUrl: './dashboard-header.component.css'
})
export class DashboardHeaderComponent {
  @Input() title: string = '';
  @Input() subtitle: string = '';
  @Input() showSearch: boolean = true;
  @Input() searchPlaceholder: string = 'Search...';
  @Input() searchValue: string = '';
  @Output() searchValueChange = new EventEmitter<string>();

  onSearchChange(value: string): void {
    this.searchValue = value;
    this.searchValueChange.emit(value);
  }
}
```

## Migration Guide

### Before (Old Header)
```html
<div class="dashboard-header">
  <div class="header-content">
    <h1>Admin Dashboard</h1>
    <p class="welcome-text">Welcome back, {{userName}}!</p>
  </div>
  <div class="header-actions">
    <div class="search-box">
      <span class="search-icon">🔍</span>
      <input type="text" placeholder="Search..." />
    </div>
  </div>
</div>
```

### After (New Component)
```html
<app-dashboard-header
  [title]="'Admin Dashboard'"
  [subtitle]="'Welcome back, ' + userName + '!'"
  [showSearch]="true"
  [searchValue]="searchQuery()"
  (searchValueChange)="searchQuery.set($event)">
</app-dashboard-header>
```

## Benefits

1. **Consistency**: Same header layout across all dashboards
2. **Maintainability**: Update once, applies everywhere
3. **Responsive**: Built-in mobile optimization
4. **Flexible**: Support for custom actions via ng-content
5. **Clean Code**: Reduces HTML duplication
6. **Type Safety**: TypeScript inputs and outputs
7. **Accessibility**: Proper semantic HTML structure

## Browser Support

- Chrome (latest)
- Firefox (latest)
- Safari (latest)
- Edge (latest)

## Notes

- The component is standalone and can be imported directly
- No backend changes required
- Fully compatible with Angular signals
- Uses Poppins font (ensure it's loaded in your app)
- Search functionality is optional and can be disabled
- Custom action buttons can be added via ng-content projection
