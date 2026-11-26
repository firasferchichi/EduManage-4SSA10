import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { catchError, throwError } from 'rxjs';
import { ApiError } from '../models/enseignant.models';

/**
 * Transforme toute erreur HTTP en ApiError { status, message, fieldErrors }
 * pour que les composants n'aient qu'un seul format à gérer.
 */
export const errorInterceptor: HttpInterceptorFn = (req, next) =>
  next(req).pipe(
    catchError((err: HttpErrorResponse) => {
      let apiError: ApiError;
      if (err.status === 0) {
        apiError = { status: 0, message: 'Serveur injoignable : vérifiez que la Gateway et le service enseignant sont démarrés.' };
      } else if (err.status === 503) {
        apiError = { status: 503, message: 'Service temporairement indisponible. Réessayez dans un instant.' };
      } else if (err.error && typeof err.error === 'object' && 'message' in err.error) {
        apiError = { status: err.status, message: err.error.message, fieldErrors: err.error.fieldErrors };
      } else {
        apiError = { status: err.status, message: `Erreur inattendue (${err.status})` };
      }
      return throwError(() => apiError);
    })
  );
