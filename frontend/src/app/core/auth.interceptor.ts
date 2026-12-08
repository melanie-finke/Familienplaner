import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

import { errorCode } from './errors';
import { SessionStore } from './session.store';

/**
 * Reacts to answers of the server that concern the whole app: session ended → sign-in page; start password not yet
 * changed → page for changing it.
 */
export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const router = inject(Router);
  const store = inject(SessionStore);
  return next(request).pipe(
    catchError((error: unknown) => {
      if (error instanceof HttpErrorResponse) {
        const isSessionCheck =
          request.url.endsWith('/api/auth/me') || request.url.endsWith('/api/auth/login');
        if (error.status === 401 && !isSessionCheck) {
          store.invalidate();
          void router.navigateByUrl('/anmelden');
        } else if (error.status === 403 && errorCode(error) === 'CREDENTIALS_CHANGE_REQUIRED') {
          void router.navigateByUrl('/zugang');
        }
      }
      return throwError(() => error);
    }),
  );
};
