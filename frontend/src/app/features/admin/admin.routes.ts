import { Routes } from '@angular/router';

export const ADMIN_ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
  {
    path: 'dashboard',
    loadComponent: () => import('./dashboard/dashboard.component').then((m) => m.DashboardComponent),
    title: 'Dashboard | Molaba Fashion Admin',
  },
  {
    path: 'products',
    loadComponent: () => import('./products/products-list.component').then((m) => m.ProductsListComponent),
    title: 'Products | Molaba Fashion Admin',
  },
  {
    path: 'products/new',
    loadComponent: () => import('./products/product-form.component').then((m) => m.ProductFormComponent),
    title: 'Add Product | Molaba Fashion Admin',
  },
  {
    path: 'products/edit/:slug',
    loadComponent: () => import('./products/product-form.component').then((m) => m.ProductFormComponent),
    title: 'Edit Product | Molaba Fashion Admin',
  },
  {
    path: 'categories',
    loadComponent: () => import('./categories/categories-list.component').then((m) => m.CategoriesListComponent),
    title: 'Categories | Molaba Fashion Admin',
  },
  {
    path: 'subcategories',
    loadComponent: () => import('./subcategories/subcategories-list.component').then((m) => m.SubcategoriesListComponent),
    title: 'Subcategories | Molaba Fashion Admin',
  },
  {
    path: 'brands',
    loadComponent: () => import('./brands/brands-list.component').then((m) => m.BrandsListComponent),
    title: 'Brands | Molaba Fashion Admin',
  },
  {
    path: 'inventory',
    loadComponent: () => import('./inventory/inventory-list.component').then((m) => m.InventoryListComponent),
    title: 'Inventory | Molaba Fashion Admin',
  },
  {
    path: 'orders',
    loadComponent: () => import('./orders/orders-list.component').then((m) => m.OrdersListComponent),
    title: 'Orders | Molaba Fashion Admin',
  },
  {
    path: 'orders/:id',
    loadComponent: () => import('./orders/order-detail-admin.component').then((m) => m.OrderDetailAdminComponent),
    title: 'Order Details | Molaba Fashion Admin',
  },
  {
    path: 'returns',
    loadComponent: () => import('./returns/returns-list.component').then((m) => m.ReturnsListComponent),
    title: 'Returns & Exchanges | Molaba Fashion Admin',
  },
  {
    path: 'customers',
    loadComponent: () => import('./customers/customers-list.component').then((m) => m.CustomersListComponent),
    title: 'Customers | Molaba Fashion Admin',
  },
  {
    path: 'coupons',
    loadComponent: () => import('./coupons/coupons-list.component').then((m) => m.CouponsListComponent),
    title: 'Coupons | Molaba Fashion Admin',
  },
  {
    path: 'reviews',
    loadComponent: () => import('./reviews/reviews-list.component').then((m) => m.ReviewsListComponent),
    title: 'Reviews | Molaba Fashion Admin',
  },
  {
    path: 'banners',
    loadComponent: () => import('./banners/banners-list.component').then((m) => m.BannersListComponent),
    title: 'Banners | Molaba Fashion Admin',
  },
  {
    path: 'notifications',
    loadComponent: () => import('./notifications/notification-broadcast.component').then((m) => m.NotificationBroadcastComponent),
    title: 'Notifications | Molaba Fashion Admin',
  },
  {
    path: 'reports',
    loadComponent: () => import('./reports/reports.component').then((m) => m.ReportsComponent),
    title: 'Reports | Molaba Fashion Admin',
  },
  {
    path: 'roles',
    loadComponent: () => import('./roles/roles-list.component').then((m) => m.RolesListComponent),
    title: 'Roles & Permissions | Molaba Fashion Admin',
  },
  {
    path: 'users',
    loadComponent: () => import('./users/user-management.component').then((m) => m.UserManagementComponent),
    title: 'User Management | Molaba Fashion Admin',
  },
  {
    path: 'cms-pages',
    loadComponent: () => import('./cms-pages/cms-pages-list.component').then((m) => m.CmsPagesListComponent),
    title: 'CMS Pages | Molaba Fashion Admin',
  },
  {
    path: 'email-templates',
    loadComponent: () => import('./email-templates/email-templates-list.component').then((m) => m.EmailTemplatesListComponent),
    title: 'Email Templates | Molaba Fashion Admin',
  },
  {
    path: 'settings',
    loadComponent: () => import('./settings/settings-list.component').then((m) => m.SettingsListComponent),
    title: 'Settings | Molaba Fashion Admin',
  },
];
