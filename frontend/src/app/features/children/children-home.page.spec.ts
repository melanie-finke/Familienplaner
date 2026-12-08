import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { MemberView } from '../../core/api.models';
import { ChildrenHomePage } from './children-home.page';

const fuchs: MemberView = {
  id: 3,
  displayName: 'Fuchs',
  role: 'CHILD',
  color: 'ORANGE',
  colorLabel: 'Orange',
  colorHex: '#D84315',
  symbol: 'FOX',
  symbolLabel: 'Fuchs',
  symbolEmoji: '🦊',
  hasPhoto: false,
};

describe('ChildrenHomePage', () => {
  it('shows every family member with name and symbol and the hint for coming functions', async () => {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    const fixture = TestBed.createComponent(ChildrenHomePage);
    fixture.detectChanges();
    TestBed.inject(HttpTestingController).expectOne('/api/family/overview').flush([fuchs]);
    await new Promise((resolve) => setTimeout(resolve)); // let the page process the answer
    await fixture.whenStable();

    const text = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(text).toContain('Fuchs');
    expect(text).toContain('🦊');
    expect(text).toContain('Hier kommt bald mehr');
  });
});
