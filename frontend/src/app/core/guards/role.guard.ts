import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { Role } from '../models/auth.models';
import { ROLE_HOME } from '../api.config';

/**
 * Restricts a route to specific roles. Attach via route data, e.g.
 * `{ canActivate: [roleGuard], data: { roles: ['ADMIN'] } }`.
 * A logged-in user with the wrong role is redirected to their own home.
 */
export const roleGuard: CanActivateFn = (route) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  const user = auth.currentUser();
  if (!user) {
    return router.createUrlTree(['/login']);
  }

  const allowed = (route.data?.['roles'] as Role[] | undefined) ?? [];
  if (allowed.length === 0 || allowed.includes(user.role)) {
    return true;
  }

  // Logged in but not authorised for this module -> send to their own module.
  return router.createUrlTree([ROLE_HOME[user.role] ?? '/login']);
};
