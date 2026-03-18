import { Component, signal, computed, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './navbar.component.html',
  styleUrl: './navbar.component.css'
})
export class NavbarComponent {
  isMenuOpen = signal(false);
  showLogoutDialog = signal(false);

  public authService = inject(AuthService);
  private router = inject(Router);

  // Computed signals from auth service
  userName = computed(() => this.authService.userName());
  userRole = computed(() => this.authService.userRole());

  roleName = computed(() => {
    switch (this.userRole()) {
      case 'ADMIN': return 'Administrator';
      case 'AGENT': return 'Agent';
      case 'CLAIM_OFFICER': return 'Claim Officer';
      case 'FARMER': return 'Farmer';
      default: return 'User';
    }
  });

  userInitial = computed(() => this.userName()?.charAt(0).toUpperCase() || 'U');

  toggleMenu(): void {
    this.isMenuOpen.update(value => !value);
  }

  openLogoutDialog(): void {
    this.showLogoutDialog.set(true);
    this.isMenuOpen.set(false);
  }

  cancelLogout(): void {
    this.showLogoutDialog.set(false);
  }

  confirmLogout(): void {
    this.showLogoutDialog.set(false);
    this.authService.logout();
  }
}
