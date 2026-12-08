import { HttpErrorResponse } from '@angular/common/http';

import { ApiError } from './api.models';

const FALLBACK = 'Das hat leider nicht geklappt. Bitte versuche es noch einmal.';
const OFFLINE = 'Der Familienplaner ist gerade nicht erreichbar. Bitte prüfe die Verbindung.';

/** German message for the user. The server already sends its messages in German. */
export function errorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    if (error.status === 0) {
      return OFFLINE;
    }
    const body = error.error as Partial<ApiError> | null;
    if (body && typeof body.message === 'string') {
      return body.message;
    }
  }
  return FALLBACK;
}

export function errorCode(error: unknown): string | undefined {
  if (error instanceof HttpErrorResponse) {
    const body = error.error as Partial<ApiError> | null;
    return body && typeof body.code === 'string' ? body.code : undefined;
  }
  return undefined;
}
