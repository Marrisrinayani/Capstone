# Kisan Kavach Theme - Quick Reference Guide

## 🎨 Color Palette (Copy & Paste)

```css
/* Primary Colors */
--primary-green: #2E7D32;
--primary-green-dark: #1B5E20;
--primary-green-light: #4CAF50;

/* Backgrounds */
--bg-primary: #F6FBF6;
--bg-white: #FFFFFF;
--secondary-green: #E8F5E9;

/* Text */
--text-primary: #1a1a1a;
--text-secondary: #4a5568;
--text-muted: #6b7280;

/* Status */
--status-pending: #f59e0b;
--status-approved: #10b981;
--status-rejected: #ef4444;
```

## 🔤 Typography

```css
font-family: 'Poppins', sans-serif;

/* Sizes */
12px (xs) | 14px (sm) | 16px (base) | 18px (lg) | 20px (xl) | 24px (2xl) | 30px (3xl)

/* Weights */
400 (regular) | 500 (medium) | 600 (semi-bold) | 700 (bold) | 800 (extra-bold)
```

## 📦 Common Components

### Button
```html
<button class="btn btn-primary">Primary Button</button>
<button class="btn btn-secondary">Secondary Button</button>
```

### Card
```html
<div class="card">
  <div class="card-header">
    <h3 class="card-title">Title</h3>
    <p class="card-subtitle">Subtitle</p>
  </div>
  <div class="card-body">
    Content here
  </div>
</div>
```

### Metric Card
```html
<div class="metric-card">
  <div class="metric-icon">🌾</div>
  <div class="metric-content">
    <div class="metric-value">1,234</div>
    <div class="metric-label">Total Farmers</div>
  </div>
</div>
```

### Table
```html
<div class="table-container">
  <table>
    <thead>
      <tr>
        <th>Column 1</th>
        <th>Column 2</th>
      </tr>
    </thead>
    <tbody>
      <tr>
        <td>Data 1</td>
        <td>Data 2</td>
      </tr>
    </tbody>
  </table>
</div>
```

### Status Badge
```html
<span class="badge badge-pending">Pending</span>
<span class="badge badge-approved">Approved</span>
<span class="badge badge-rejected">Rejected</span>
```

### Form
```html
<div class="form-group">
  <label class="form-label">Label</label>
  <input type="text" class="form-control" placeholder="Enter text">
</div>
```

### Alert
```html
<div class="alert alert-success">Success message</div>
<div class="alert alert-error">Error message</div>
```

## 📐 Spacing

```css
/* Margin/Padding */
.mb-1 { margin-bottom: 0.5rem; }
.mb-2 { margin-bottom: 0.75rem; }
.mb-3 { margin-bottom: 1rem; }
.mb-4 { margin-bottom: 1.5rem; }
.mb-5 { margin-bottom: 2rem; }

.p-1 { padding: 0.5rem; }
.p-2 { padding: 0.75rem; }
.p-3 { padding: 1rem; }
.p-4 { padding: 1.5rem; }
.p-5 { padding: 2rem; }

/* Gap */
.gap-1 { gap: 0.5rem; }
.gap-2 { gap: 0.75rem; }
.gap-3 { gap: 1rem; }
.gap-4 { gap: 1.5rem; }
```

## 🎯 Layout Utilities

```css
/* Flexbox */
.flex { display: flex; }
.flex-col { flex-direction: column; }
.items-center { align-items: center; }
.justify-between { justify-content: space-between; }
.justify-center { justify-content: center; }

/* Width/Height */
.w-full { width: 100%; }
.h-full { height: 100%; }

/* Text Alignment */
.text-center { text-align: center; }
.text-left { text-align: left; }
.text-right { text-align: right; }
```

## 🎨 Text Colors

```css
.text-primary { color: #1a1a1a; }
.text-secondary { color: #4a5568; }
.text-muted { color: #6b7280; }
.text-green { color: #2E7D32; }
.text-success { color: #10b981; }
.text-danger { color: #ef4444; }
.text-warning { color: #f59e0b; }
```

## 📱 Responsive Grid

```css
/* 4 Columns (Desktop) */
.grid-4 {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1.5rem;
}

/* 3 Columns (Tablet) */
@media (max-width: 1024px) {
  .grid-4 {
    grid-template-columns: repeat(3, 1fr);
  }
}

/* 2 Columns (Mobile) */
@media (max-width: 768px) {
  .grid-4 {
    grid-template-columns: repeat(2, 1fr);
  }
}

/* 1 Column (Small Mobile) */
@media (max-width: 480px) {
  .grid-4 {
    grid-template-columns: 1fr;
  }
}
```

## 🎭 Shadows

```css
.shadow-sm { box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05); }
.shadow-md { box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08); }
.shadow-lg { box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12); }
```

## 🔄 Border Radius

```css
.rounded { border-radius: 12px; }
.rounded-lg { border-radius: 16px; }
.rounded-full { border-radius: 9999px; }
```

## ⚡ Quick Dashboard Setup

```html
<!-- Dashboard Container -->
<div class="dashboard-container" style="background: #F6FBF6; padding: 2rem;">
  
  <!-- Header -->
  <app-dashboard-header
    [title]="'Dashboard Title'"
    [subtitle]="'Welcome message'">
  </app-dashboard-header>
  
  <!-- Metrics Grid -->
  <div class="grid-4 mb-5">
    <div class="metric-card">
      <div class="metric-icon">📊</div>
      <div class="metric-content">
        <div class="metric-value">1,234</div>
        <div class="metric-label">Metric Name</div>
      </div>
    </div>
    <!-- Repeat for more metrics -->
  </div>
  
  <!-- Content Card -->
  <div class="card">
    <div class="card-header">
      <h3 class="card-title">Section Title</h3>
    </div>
    <div class="card-body">
      <!-- Your content -->
    </div>
  </div>
  
</div>
```

## 🎯 CSS Variables Usage

```css
.my-component {
  background: var(--bg-white);
  color: var(--text-primary);
  padding: var(--spacing-lg);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-md);
  border-left: 4px solid var(--primary-green);
}

.my-button {
  background: var(--primary-green);
  color: white;
  padding: var(--spacing-sm) var(--spacing-lg);
  border-radius: var(--radius-md);
  font-weight: 600;
}

.my-button:hover {
  background: var(--primary-green-dark);
}
```

## 📋 Status Badge Colors

| Status | Class | Background | Text |
|--------|-------|------------|------|
| Pending | `badge-pending` | #fef3c7 | #92400e |
| Approved | `badge-approved` | #d1fae5 | #065f46 |
| Rejected | `badge-rejected` | #fee2e2 | #991b1b |
| Critical | `badge-critical` | #fecaca | #7f1d1d |
| Info | `badge-info` | #dbeafe | #1e40af |
| Active | `badge-active` | #d1fae5 | #065f46 |
| Inactive | `badge-inactive` | #f3f4f6 | #6b7280 |

## 🚀 Quick Start Checklist

- [ ] Import `styles.css` in `angular.json`
- [ ] Use Poppins font from Google Fonts
- [ ] Set page background to `#F6FBF6`
- [ ] Use white cards for content
- [ ] Apply green theme to buttons
- [ ] Use consistent spacing (1rem, 1.5rem, 2rem)
- [ ] Add status badges with proper colors
- [ ] Ensure responsive design
- [ ] Test on mobile devices

## 💡 Pro Tips

1. **Always use CSS variables** instead of hardcoded colors
2. **Maintain consistent spacing** using the spacing scale
3. **Use utility classes** for common patterns
4. **Test responsive behavior** on multiple screen sizes
5. **Follow the component patterns** for consistency
6. **Add hover effects** for better UX
7. **Use proper shadows** for depth perception
8. **Ensure accessibility** with proper contrast

## 🔗 Related Files

- `frontend/src/styles.css` - Global theme styles
- `frontend/THEME_SYSTEM.md` - Complete documentation
- `frontend/src/app/components/dashboard-header/` - Reusable header
- `frontend/src/app/components/navbar/` - Navigation bar

## 📞 Need Help?

1. Check `THEME_SYSTEM.md` for detailed documentation
2. Review `styles.css` for available classes
3. Look at existing dashboard implementations
4. Contact the development team

---

**Quick Tip**: Use browser DevTools to inspect existing components and see which classes they use!
