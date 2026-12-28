import { HttpInterceptorFn } from '@angular/common/http';
import { from, switchMap } from 'rxjs';
import { keycloak } from './keycloak';
import { environment } from '../../environments/environment';

/**
 * Ajoute "Authorization: Bearer <token>" à chaque appel vers la gateway.
 * Le token est rafraîchi s'il expire dans moins de 30 secondes.
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  if (!req.url.startsWith(environment.apiUrl)) {
    return next(req);
  }
  return from(keycloak.updateToken(30).catch(() => keycloak.login())).pipe(
    switchMap(() =>
      next(req.clone({ setHeaders: { Authorization: `Bearer ${keycloak.token}` } })),
    ),
  );
};
