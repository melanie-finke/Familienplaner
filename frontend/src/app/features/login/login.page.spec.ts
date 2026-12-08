import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { LoginPage } from './login.page';

describe('LoginPage', () => {
  it('shows the message of the server, e.g. when the account is locked', async () => {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    const fixture = TestBed.createComponent(LoginPage);
    await fixture.whenStable();
    const element = fixture.nativeElement as HTMLElement;

    const username = element.querySelector<HTMLInputElement>('#username')!;
    const password = element.querySelector<HTMLInputElement>('#password')!;
    username.value = 'sonne';
    username.dispatchEvent(new Event('input'));
    password.value = 'falsch-falsch';
    password.dispatchEvent(new Event('input'));
    element.querySelector('form')!.dispatchEvent(new Event('submit'));

    const request = TestBed.inject(HttpTestingController).expectOne('/api/auth/login');
    expect(request.request.body).toEqual({ username: 'sonne', password: 'falsch-falsch' });
    request.flush(
      { code: 'LOCKED', message: 'Zu viele Fehlversuche. Der Zugang ist gesperrt.' },
      { status: 423, statusText: 'Locked' },
    );
    await fixture.whenStable();

    expect(element.querySelector('[role=alert]')?.textContent).toContain('Zu viele Fehlversuche');
    expect(password.value).toBe('');
  });
});
