# Navbar Component - Kisan Kavach

A clean, modern SaaS-style navigation bar with perfect alignment and professional styling.

## Overview

The navbar component provides a consistent top navigation experience across all Kisan Kavach dashboards with:
- Professional logo and branding
- User profile menu
- Role-based portal labels
- Responsive design
- Smooth animations

## Component Structure

```
navbar/
├── navbar.component.ts       (TypeScript component)
├── navbar.component.html     (Template)
├── navbar.component.css      (Styles)
└── README.md                 (This file)
```

## Features

✅ Clean horizontal flexbox layout
✅ Perfect alignment of all elements
✅ Gradient logo with hover effect
✅ User avatar with initials
✅ Dropdown menu with animations
✅ Fully responsive design
✅ Accessibility compliant
✅ Smooth transitions

## Layout Structure

```
┌──────────────────────────────────────────────────────────────┐
│  [🏠] Kisan Kavach                    [A] Admin Name      ▼  │
│       Administrator Portal                 Administrator      │
└──────────────────────────────────────────────────────────────┘
```

### Left Section
- **Logo Icon**: 44px gradient circle with home icon
- **Brand Name**: "Kisan Kavach" (20px, bold)
- **Portal Label**: Dynamic role-based text (12px, muted)

### Right Section
- **User Avatar**: Circle with user initial
- **User Name**: Full name (14px, bold)
- **User Role**: Role label (12px, muted)
- **Dropdown Icon**: Chevron down

## Usage

### Basic Implementation

The navbar is automatically included in all dashboard pages:

```html
<app-navbar></app-navbar>
```

### In Dashboard Components

```typescript
import { NavbarComponent } from '../../components/navbar/navbar.component';

@Component({
  selector: 'app-dashboard',
  imports: [NavbarComponent],
  template: `
    <app-navbar></app-navbar>
    <div class="dashboard-content">
      <!-- Your content -->
    </div>
  `
})
```

## Component API

### Inputs
None - The component automatically reads from AuthService

### Outputs
None - Handles logout internally

### Public Properties

| Property | Type | Description |
|----------|------|-------------|
| `isMenuOpen` | `Signal<boolean>` | Dropdown menu state |
| `userName` | `Computed<string>` | Current user's name |
| `userRole` | `Computed<string>` | Current user's role |
| `roleName` | `Computed<string>` | Formatted role name |
| `userInitial` | `Computed<string>` | First letter of name |

### Methods

| Method | Description |
|--------|-------------|
| `toggleMenu()` | Opens/closes dropdown menu |
| `logout()` | Logs out user and redirects |

## Role Labels

The portal label dynamically changes based on user role:

| Role | Portal Label |
|------|--------------|
| `ADMIN` | Administrator Portal |
| `AGENT` | Agent Portal |
| `CLAIM_OFFICER` | Claim Officer Portal |
| `FARMER` | Farmer Portal |

## Styling

### Colors

**Primary Colors:**
- Logo Gradient: #2E7D32 → #1B5E20
- Avatar Gradient: #E8F5E9 → #C8E6C9
- Avatar Border: #2E7D32
- Avatar Text: #1B5E20

**Text Colors:**
- Primary: #1a1a1a
- Secondary: #6b7280
- Icons: #9ca3af
- Logout: #dc2626

**Backgrounds:**
- Navbar: White
- Hover: #f9fafb
- Active: #f3f4f6
- Logout Hover: #fef2f2

### Typography

**Font Family:** Poppins

**Sizes:**
- Brand Name: 20px (bold)
- Portal Label: 12px
- User Name: 14px (semi-bold)
- User Role: 12px
- Dropdown Items: 14px

### Spacing

**Container:**
- Height: 64px (desktop), 56px (mobile)
- Padding: 0 2rem (desktop), 0 1rem (mobile)
- Max Width: 1600px

**Gaps:**
- Logo to text: 12px
- Avatar to info: 12px
- Info to icon: 12px

## Responsive Breakpoints

### Desktop (>768px)
```css
.navbar-container {
  height: 64px;
  padding: 0 2rem;
}
.logo-icon { width: 44px; height: 44px; }
.brand-name { font-size: 20px; }
.user-info { display: flex; }
```

### Tablet (≤768px)
```css
.navbar-container {
  height: 56px;
  padding: 0 1rem;
}
.logo-icon { width: 40px; height: 40px; }
.brand-name { font-size: 18px; }
.user-info { display: none; }
```

### Mobile (≤480px)
```css
.navbar-container {
  padding: 0 0.75rem;
}
.brand-name { font-size: 16px; }
.portal-label { display: none; }
.dropdown-icon { display: none; }
```

## Animations

### Navbar Entry
- Animation: slideDown
- Duration: 0.3s
- Easing: ease

### Dropdown Menu
- Animation: dropdownFadeIn
- Duration: 0.2s
- Easing: ease
- Transform: translateY(-8px) → translateY(0)

### Hover Effects
- Logo: scale(1.05)
- Menu button: background + border transition
- All transitions: 0.2s

## Accessibility

### ARIA Attributes
```html
<button
  aria-label="User menu"
  aria-expanded="{{isMenuOpen()}}">
```

### Focus States
- Outline: 2px solid #2E7D32
- Outline Offset: 2px

### Keyboard Navigation
- Tab: Navigate through elements
- Enter/Space: Activate buttons
- Escape: Close dropdown (recommended)

## Examples

### Admin Dashboard
```
┌──────────────────────────────────────────────────────────┐
│  [🏠] Kisan Kavach              [J] John Doe          ▼  │
│       Administrator Portal           Administrator       │
└──────────────────────────────────────────────────────────┘
```

### Agent Dashboard
```
┌──────────────────────────────────────────────────────────┐
│  [🏠] Kisan Kavach              [R] Ravi Kumar        ▼  │
│       Agent Portal                   Agent                │
└──────────────────────────────────────────────────────────┘
```

### Claim Officer Dashboard
```
┌──────────────────────────────────────────────────────────┐
│  [🏠] Kisan Kavach              [S] Sarah Smith       ▼  │
│       Claim Officer Portal           Claim Officer        │
└──────────────────────────────────────────────────────────┘
```

## Dropdown Menu

When user clicks the menu button:

```
                              ┌─────────────────────┐
                              │  John Doe           │
                              │  Administrator      │
                              ├─────────────────────┤
                              │  🚪 Logout          │
                              └─────────────────────┘
```

## CSS Classes Reference

### Main Structure
- `.navbar` - Main container
- `.navbar-container` - Inner container with max-width
- `.navbar-left` - Left section
- `.navbar-right` - Right section

### Logo Section
- `.logo-container` - Logo wrapper
- `.logo-icon` - Icon circle
- `.brand-info` - Text wrapper
- `.brand-name` - "Kisan Kavach" text
- `.portal-label` - Role label

### User Menu
- `.user-menu-container` - Menu wrapper
- `.user-menu-button` - Clickable button
- `.user-avatar` - Avatar circle
- `.user-avatar-text` - Initial letter
- `.user-info` - Name/role wrapper
- `.user-name` - User's name
- `.user-role` - User's role
- `.dropdown-icon` - Chevron icon

### Dropdown
- `.dropdown-menu` - Menu container
- `.dropdown-header` - Header section
- `.dropdown-user-name` - Name in dropdown
- `.dropdown-user-role` - Role in dropdown
- `.dropdown-item` - Menu item
- `.dropdown-item.logout` - Logout button

## Browser Support

- ✅ Chrome (latest)
- ✅ Firefox (latest)
- ✅ Safari (latest)
- ✅ Edge (latest)
- ✅ iOS Safari
- ✅ Chrome Mobile

## Performance

- CSS-only animations (GPU accelerated)
- No JavaScript animations
- Minimal DOM manipulation
- Optimized for 60fps
- Small CSS footprint (~5KB)

## Dependencies

- Angular 21+
- AuthService (for user data)
- Router (for navigation)
- Poppins font (Google Fonts)

## Testing

### Unit Tests
```typescript
describe('NavbarComponent', () => {
  it('should display user name', () => {
    // Test implementation
  });

  it('should toggle dropdown menu', () => {
    // Test implementation
  });

  it('should logout user', () => {
    // Test implementation
  });
});
```

### Visual Tests
- Logo displays correctly
- Text alignment is perfect
- Dropdown opens smoothly
- Responsive on all devices
- Animations are smooth

## Troubleshooting

### Issue: Logo not showing
**Solution:** Ensure SVG path is correct

### Issue: User name not displaying
**Solution:** Check AuthService is providing userName signal

### Issue: Dropdown not closing
**Solution:** Verify click outside handler (if implemented)

### Issue: Styles not applying
**Solution:** Ensure CSS file is imported in component

## Migration from Old Navbar

### Before (Tailwind Classes)
```html
<nav class="bg-white shadow-sm border-b">
  <div class="max-w-7xl mx-auto px-4">
    <!-- Complex Tailwind structure -->
  </div>
</nav>
```

### After (Custom CSS)
```html
<nav class="navbar">
  <div class="navbar-container">
    <!-- Clean semantic structure -->
  </div>
</nav>
```

## Best Practices

1. **Don't modify the component directly** - It's used across all dashboards
2. **Use AuthService** - For user data management
3. **Test responsive behavior** - On multiple devices
4. **Maintain accessibility** - Keep ARIA attributes
5. **Follow color palette** - Use defined colors only

## Future Enhancements

- [ ] Add notification bell
- [ ] Add quick settings
- [ ] Add theme toggle
- [ ] Add keyboard shortcuts
- [ ] Add user profile link
- [ ] Add breadcrumbs
- [ ] Add search bar
- [ ] Add help link

## Support

For issues or questions:
1. Check this README
2. Review NAVBAR_IMPROVEMENTS.md
3. Check component source code
4. Contact development team

## License

Part of Kisan Kavach application - Internal use only
