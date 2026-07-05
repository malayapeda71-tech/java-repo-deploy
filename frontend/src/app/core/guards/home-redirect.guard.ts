import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { ROLE_HOME } from '../api.config';

/**
 * Used on the `/app` index route: sends a logged-in user to their role's
 * dashboard, or to login if they aren't authenticated.
 */
export const homeRedirectGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);

  const role = auth.role();
  if (!role) {
    return router.createUrlTree(['/login']);
  }
  return router.createUrlTree([ROLE_HOME[role] ?? '/login']);
};
