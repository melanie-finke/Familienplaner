import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import {
  ActivatedRouteSnapshot,
  RouterStateSnapshot,
  UrlTree,
  provideRouter,
} from '@angular/router';

import { SessionInfo } from './api.models';
import { parentGuard } from './guards';

const route = {} as ActivatedRouteSnapshot;
const state = {} as RouterStateSnapshot;

function session(mustChangeCredentials: boolean): SessionInfo {
  return {
    username: 'mond',
    mustChangeCredentials,
    member: {
      id: 2,
      displayName: 'Mond',
      role: 'PARENT',
      color: 'PURPLE',
      colorLabel: 'Lila',
      colorHex: '#7B1FA2',
      symbol: 'OWL',
      symbolLabel: 'Eule',
      symbolEmoji: '🦉',
      hasPhoto: false,
    },
  };
}

describe('parentGuard', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
  });

  async function runGuard(): Promise<boolean | UrlTree> {
    const result = TestBed.runInInjectionContext(() => parentGuard(route, state)) as Promise<
      boolean | UrlTree
    >;
    return result;
  }

  it('sends visitors without session to the sign-in page', async () => {
    const result = runGuard();
    http
      .expectOne('/api/auth/me')
      .flush({ code: 'UNAUTHENTICATED', message: '' }, { status: 401, statusText: '' });
    expect(String(await result)).toBe('/anmelden');
  });

  it('sends parents with a start password to the page for changing it', async () => {
    const result = runGuard();
    http.expectOne('/api/auth/me').flush(session(true));
    expect(String(await result)).toBe('/zugang');
  });

  it('lets parents with own credentials pass', async () => {
    const result = runGuard();
    http.expectOne('/api/auth/me').flush(session(false));
    expect(await result).toBe(true);
  });
});
