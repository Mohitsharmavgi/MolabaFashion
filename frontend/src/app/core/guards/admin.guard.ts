import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

/** Restricts the admin panel to ADMIN, EMPLOYEE, and SELLER roles. */
export const adminGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  if (authService.isStaff()) {
    return true;
  }

  return router.createUrlTree(['/']);
};
