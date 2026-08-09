import { Routes } from '@angular/router';
import { adminGuard } from './core/guards/admin.guard';
import { authGuard } from './core/guards/auth.guard';

const shopComponent = () => import('./features/shop/shop.component').then((m) => m.ShopComponent);
const productDetailComponent = () =>
  import('./features/product-detail/product-detail.component').then((m) => m.ProductDetailComponent);
const cmsPageComponent = () => import('./features/cms-page/cms-page.component').then((m) => m.CmsPageComponent);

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
      { path: '', loadComponent: () => import('./features/home/home.component').then((m) => m.HomeComponent), title: 'Molaba Fashion | Premium Ethnic Wear' },
      { path: 'shop', loadComponent: shopComponent, title: 'Shop | Molaba Fashion' },
      { path: 'shop/:categorySlug', loadComponent: shopComponent },
      { path: 'collections', loadComponent: shopComponent, data: { title: 'Collections', filters: { festivalSpecial: true } } },
      { path: 'offers', loadComponent: shopComponent, data: { title: 'Offers', filters: { sort: 'discountPercentage,desc' } } },
      { path: 'new-arrivals', loadComponent: shopComponent, data: { title: 'New Arrivals', filters: { newArrival: true } } },
      { path: 'best-sellers', loadComponent: shopComponent, data: { title: 'Best Sellers', filters: { bestSeller: true } } },
      { path: 'product/:slug', loadComponent: productDetailComponent, title: 'Product | Molaba Fashion' },
      {
        path: 'cart',
        canActivate: [authGuard],
        loadComponent: () => import('./features/cart/cart.component').then((m) => m.CartComponent),
        title: 'Cart | Molaba Fashion',
      },
      {
        path: 'checkout',
        canActivate: [authGuard],
        loadComponent: () => import('./features/checkout/checkout.component').then((m) => m.CheckoutComponent),
        title: 'Checkout | Molaba Fashion',
      },
      {
        path: 'order-success/:orderId',
        canActivate: [authGuard],
        loadComponent: () => import('./features/order-success/order-success.component').then((m) => m.OrderSuccessComponent),
        title: 'Order Confirmed | Molaba Fashion',
      },
      {
        path: 'track-order',
        loadComponent: () => import('./features/track-order/track-order.component').then((m) => m.TrackOrderComponent),
        title: 'Track Order | Molaba Fashion',
      },
      {
        path: 'account',
        canActivate: [authGuard],
        loadChildren: () => import('./features/account/account.routes').then((m) => m.ACCOUNT_ROUTES),
      },
      {
        path: 'contact-us',
        loadComponent: () => import('./features/contact-us/contact-us.component').then((m) => m.ContactUsComponent),
        title: 'Contact Us | Molaba Fashion',
      },
      { path: 'about-us', loadComponent: cmsPageComponent, data: { slug: 'about-us' }, title: 'About Us | Molaba Fashion' },
      { path: 'faq', loadComponent: cmsPageComponent, data: { slug: 'faq' }, title: 'FAQ | Molaba Fashion' },
      { path: 'privacy-policy', loadComponent: cmsPageComponent, data: { slug: 'privacy-policy' }, title: 'Privacy Policy | Molaba Fashion' },
      { path: 'terms-conditions', loadComponent: cmsPageComponent, data: { slug: 'terms-conditions' }, title: 'Terms & Conditions | Molaba Fashion' },
      { path: 'return-policy', loadComponent: cmsPageComponent, data: { slug: 'return-policy' }, title: 'Return Policy | Molaba Fashion' },
      { path: '**', loadComponent: () => import('./features/not-found/not-found.component').then((m) => m.NotFoundComponent) },
    ],
  },
];
