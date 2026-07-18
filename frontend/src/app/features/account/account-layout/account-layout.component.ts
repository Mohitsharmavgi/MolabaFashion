import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-account-layout',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink, RouterLinkActive, MatListModule, MatIconModule],
  templateUrl: './account-layout.component.html',
  styleUrl: './account-layout.component.scss',
})
export class AccountLayoutComponent {
  readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  readonly navItems = [
    { label: 'My Profile', icon: 'person', link: '/account/profile' },
    { label: 'My Orders', icon: 'receipt_long', link: '/account/orders' },
    { label: 'Addresses', icon: 'location_on', link: '/account/addresses' },
    { label: 'Wishlist', icon: 'favorite', link: '/account/wishlist' },
    { label: 'Notifications', icon: 'notifications', link: '/account/notifications' },
  ];

  logout(): void {
    this.authService.logout().subscribe();
    this.router.navigate(['/']);
  }
}
