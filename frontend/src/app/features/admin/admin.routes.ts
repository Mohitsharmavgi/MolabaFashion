import { Routes } from '@angular/router';

// Populated fully in the Admin Panel build phase — dashboard, catalog, orders,
// customers, marketing, reports and settings sub-routes are added incrementally here.
export const ADMIN_ROUTES: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
];
