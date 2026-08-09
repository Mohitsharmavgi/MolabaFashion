import { Routes } from '@angular/router';

export const ACCOUNT_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () => import('./account-layout/account-layout.component').then((m) => m.AccountLayoutComponent),
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'profile' },
      { path: 'profile', loadComponent: () => import('./profile/profile.component').then((m) => m.ProfileComponent), title: 'My Profile | Molaba Fashion' },
      { path: 'orders', loadComponent: () => import('./orders/order-list.component').then((m) => m.OrderListComponent), title: 'My Orders | Molaba Fashion' },
      { path: 'orders/:id', loadComponent: () => import('./order-detail/order-detail.component').then((m) => m.OrderDetailComponent), title: 'Order Details | Molaba Fashion' },
      { path: 'addresses', loadComponent: () => import('./addresses/address-list.component').then((m) => m.AddressListComponent), title: 'My Addresses | Molaba Fashion' },
      { path: 'wishlist', loadComponent: () => import('./wishlist/wishlist.component').then((m) => m.WishlistPageComponent), title: 'My Wishlist | Molaba Fashion' },
      { path: 'notifications', loadComponent: () => import('./notifications/notifications.component').then((m) => m.NotificationsComponent), title: 'Notifications | Molaba Fashion' },
    ],
  },
];
