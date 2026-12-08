import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { authInterceptor } from './auth.interceptor';

describe('authInterceptor', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
      ],
    });
  });

  it('opens the sign-in page when the session has ended', async () => {
    const router = TestBed.inject(Router);
    const navigate = vi.spyOn(router, 'navigateByUrl').mockResolvedValue(true);
    const result = firstValueFrom(TestBed.inject(HttpClient).get('/api/members'));
    TestBed.inject(HttpTestingController)
      .expectOne('/api/members')
      .flush(
        { code: 'UNAUTHENTICATED', message: 'Bitte melde dich an.' },
        { status: 401, statusText: '' },
      );

    await expect(result).rejects.toBeTruthy();
    expect(navigate).toHaveBeenCalledWith('/anmelden');
  });

  it('opens the page for changing the start password', async () => {
    const router = TestBed.inject(Router);
    const navigate = vi.spyOn(router, 'navigateByUrl').mockResolvedValue(true);
    const result = firstValueFrom(TestBed.inject(HttpClient).get('/api/family/overview'));
    TestBed.inject(HttpTestingController)
      .expectOne('/api/family/overview')
      .flush({ code: 'CREDENTIALS_CHANGE_REQUIRED', message: '' }, { status: 403, statusText: '' });

    await expect(result).rejects.toBeTruthy();
    expect(navigate).toHaveBeenCalledWith('/zugang');
  });
});
