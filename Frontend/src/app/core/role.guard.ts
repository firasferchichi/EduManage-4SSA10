import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';
import { Role } from './models';

/** Protège une route : data: { roles: ['ADMIN', ...] } */
export const roleGuard: CanActivateFn = (route) => {
  const roles = (route.data?.['roles'] ?? []) as Role[];
  const auth = inject(AuthService);
  if (roles.length === 0 || auth.hasRole(...roles)) {
    return true;
  }
  return inject(Router).createUrlTree(['/acces-refuse']);
};
