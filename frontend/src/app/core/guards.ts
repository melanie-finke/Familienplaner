import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { ApiService } from './api.service';
import { SessionStore } from './session.store';

/**
 * Navigation rules of the user interface. They only decide which page is shown; access to data is checked by the
 * server.
 */

/** Parent with own password and PIN. */
export const parentGuard: CanActivateFn = async () => {
  const router = inject(Router);
  const session = await inject(SessionStore).load();
  if (!session) {
    return router.parseUrl('/anmelden');
  }
  if (session.mustChangeCredentials) {
    return router.parseUrl('/zugang');
  }
  return true;
};

/** Any signed-in parent, also with a start password. */
export const signedInGuard: CanActivateFn = async () => {
  const session = await inject(SessionStore).load();
  return session ? true : inject(Router).parseUrl('/anmelden');
};

/** First-time setup only while there is no parent yet. */
export const setupGuard: CanActivateFn = async () => {
  const status = await firstValueFrom(inject(ApiService).setupStatus());
  return status.setupRequired ? true : inject(Router).parseUrl('/anmelden');
};
