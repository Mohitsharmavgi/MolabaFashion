import { CommonModule } from '@angular/common';
import { Component, signal } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatTooltipModule } from '@angular/material/tooltip';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

interface AdminNavItem {
  label: string;
  icon: string;
  link: string;
}

interface AdminNavGroup {
  label: string;
  items: AdminNavItem[];
}

@Component({
  selector: 'app-admin-layout',
  standalone: true,
  imports: [
    CommonModule, RouterOutlet, RouterLink, RouterLinkActive,
    MatSidenavModule, MatToolbarModule, MatListModule, MatIconModule, MatTooltipModule,
  ],
  templateUrl: './admin-layout.component.html',
  styleUrl: './admin-layout.component.scss',
})
export class AdminLayoutComponent {
  readonly sidenavOpen = signal(true);

  readonly navGroups: AdminNavGroup[] = [
    {
      label: 'Overview',
      items: [{ label: 'Dashboard', icon: 'dashboard', link: '/admin/dashboard' }],
    },
    {
      label: 'Catalog',
      items: [
        { label: 'Products', icon: 'checkroom', link: '/admin/products' },
        { label: 'Categories', icon: 'category', link: '/admin/categories' },
        { label: 'Subcategories', icon: 'account_tree', link: '/admin/subcategories' },
        { label: 'Brands', icon: 'sell', link: '/admin/brands' },
        { label: 'Inventory', icon: 'inventory_2', link: '/admin/inventory' },
      ],
    },
    {
      label: 'Sales',
      items: [
        { label: 'Orders', icon: 'receipt_long', link: '/admin/orders' },
        { label: 'Returns & Exchanges', icon: 'assignment_return', link: '/admin/returns' },
        { label: 'Customers', icon: 'people', link: '/admin/customers' },
        { label: 'Coupons', icon: 'confirmation_number', link: '/admin/coupons' },
        { label: 'Reviews', icon: 'reviews', link: '/admin/reviews' },
      ],
    },
    {
      label: 'Marketing',
      items: [
        { label: 'Banners', icon: 'view_carousel', link: '/admin/banners' },
        { label: 'Notifications', icon: 'notifications', link: '/admin/notifications' },
      ],
    },
    {
      label: 'Reports',
      items: [{ label: 'Sales Analytics', icon: 'insights', link: '/admin/reports' }],
    },
    {
      label: 'Settings',
      items: [
        { label: 'Roles & Permissions', icon: 'admin_panel_settings', link: '/admin/roles' },
        { label: 'User Management', icon: 'manage_accounts', link: '/admin/users' },
        { label: 'CMS Pages', icon: 'article', link: '/admin/cms-pages' },
        { label: 'Email Templates', icon: 'mail', link: '/admin/email-templates' },
        { label: 'System Settings', icon: 'settings', link: '/admin/settings' },
      ],
    },
  ];

  constructor(readonly authService: AuthService, private readonly router: Router) {}

  toggleSidenav(): void {
    this.sidenavOpen.update((open) => !open);
  }

  logout(): void {
    this.authService.logout().subscribe();
    this.router.navigate(['/auth/login']);
  }
}
