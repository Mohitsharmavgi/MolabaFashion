import { Routes } from '@angular/router';

export const ADMIN_ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
  {
    path: 'dashboard',
    loadComponent: () => import('./dashboard/dashboard.component').then((m) => m.DashboardComponent),
    title: 'Dashboard | Suvastra Admin',
  },
  {
    path: 'products',
    loadComponent: () => import('./products/products-list.component').then((m) => m.ProductsListComponent),
    title: 'Products | Suvastra Admin',
  },
  {
    path: 'products/new',
    loadComponent: () => import('./products/product-form.component').then((m) => m.ProductFormComponent),
    title: 'Add Product | Suvastra Admin',
  },
  {
    path: 'products/edit/:slug',
    loadComponent: () => import('./products/product-form.component').then((m) => m.ProductFormComponent),
    title: 'Edit Product | Suvastra Admin',
  },
  {
    path: 'categories',
    loadComponent: () => import('./categories/categories-list.component').then((m) => m.CategoriesListComponent),
    title: 'Categories | Suvastra Admin',
  },
  {
    path: 'subcategories',
    loadComponent: () => import('./subcategories/subcategories-list.component').then((m) => m.SubcategoriesListComponent),
    title: 'Subcategories | Suvastra Admin',
  },
  {
    path: 'brands',
    loadComponent: () => import('./brands/brands-list.component').then((m) => m.BrandsListComponent),
    title: 'Brands | Suvastra Admin',
  },
  {
    path: 'inventory',
    loadComponent: () => import('./inventory/inventory-list.component').then((m) => m.InventoryListComponent),
    title: 'Inventory | Suvastra Admin',
  },
];
