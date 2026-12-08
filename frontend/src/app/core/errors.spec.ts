import { HttpErrorResponse } from '@angular/common/http';

import { errorCode, errorMessage } from './errors';

describe('errorMessage', () => {
  it('shows the German message of the server', () => {
    const error = new HttpErrorResponse({
      status: 423,
      error: { code: 'LOCKED', message: 'Zu viele Fehlversuche.' },
    });
    expect(errorMessage(error)).toBe('Zu viele Fehlversuche.');
    expect(errorCode(error)).toBe('LOCKED');
  });

  it('explains when the server cannot be reached', () => {
    expect(errorMessage(new HttpErrorResponse({ status: 0 }))).toContain('nicht erreichbar');
  });

  it('falls back to a general message', () => {
    expect(errorMessage(new Error('boom'))).toContain('nicht geklappt');
    expect(errorCode(new Error('boom'))).toBeUndefined();
  });
});
