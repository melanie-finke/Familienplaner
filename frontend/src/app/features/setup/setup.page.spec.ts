import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { SetupPage } from './setup.page';

describe('SetupPage', () => {
  it('points out different passwords before anything is sent', async () => {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    const fixture = TestBed.createComponent(SetupPage);
    fixture.detectChanges();
    const http = TestBed.inject(HttpTestingController);
    http.expectOne('/api/options').flush({
      colors: [{ key: 'BLUE', label: 'Blau', hex: '#1565C0' }],
      symbols: [{ key: 'FOX', label: 'Fuchs', emoji: '🦊' }],
    });
    await fixture.whenStable();
    const element = fixture.nativeElement as HTMLElement;

    const fill = (id: string, value: string) => {
      const input = element.querySelector<HTMLInputElement>('#' + id)!;
      input.value = value;
      input.dispatchEvent(new Event('input'));
    };
    fill('displayName', 'Sonne');
    fill('username', 'sonne');
    fill('password', 'sonnenschein-123');
    fill('passwordRepeat', 'sonnenschein-124');
    fill('pin', '1234');
    element.querySelector('form')!.dispatchEvent(new Event('submit'));
    await fixture.whenStable();

    expect(element.querySelector('[role=alert]')?.textContent).toContain('nicht gleich');
    http.expectNone('/api/setup');
  });
});
