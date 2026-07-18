import { Routes } from '@angular/router';
import { adminGuard } from './core/guards/admin.guard';

const shopComponent = () => import('./features/shop/shop.component').then((m) => m.ShopComponent);
const productDetailComponent = () =>
  import('./features/product-detail/product-detail.component').then((m) => m.ProductDetailComponent);

export const routes: Routes = [
  {
    path: 'admin',
    canActivate: [adminGuard],
    loadComponent: () =>
      import('./layouts/admin-layout/admin-layout.component').then((m) => m.AdminLayoutComponent),
    loadChildren: () => import('./features/admin/admin.routes').then((m) => m.ADMIN_ROUTES),
  },
  {
    path: 'auth',
    loadChildren: () => import('./features/auth/auth.routes').then((m) => m.AUTH_ROUTES),
  },
  {
    path: '',
    loadComponent: () =>
      import('./layouts/customer-layout/customer-layout.component').then((m) => m.CustomerLayoutComponent),
    children: [
      { path: '', loadComponent: () => import('./features/home/home.component').then((m) => m.HomeComponent), title: 'Suvastra | Premium Ethnic Fashion' },
      { path: 'shop', loadComponent: shopComponent, title: 'Shop | Suvastra' },
      { path: 'shop/:categorySlug', loadComponent: shopComponent },
      { path: 'collections', loadComponent: shopComponent, data: { title: 'Collections', filters: { festivalSpecial: true } } },
      { path: 'offers', loadComponent: shopComponent, data: { title: 'Offers', filters: { sort: 'discountPercentage,desc' } } },
      { path: 'new-arrivals', loadComponent: shopComponent, data: { title: 'New Arrivals', filters: { newArrival: true } } },
      { path: 'best-sellers', loadComponent: shopComponent, data: { title: 'Best Sellers', filters: { bestSeller: true } } },
      { path: 'product/:slug', loadComponent: productDetailComponent, title: 'Product | Suvastra' },
      { path: '**', loadComponent: () => import('./features/not-found/not-found.component').then((m) => m.NotFoundComponent) },
    ],
  },
];
