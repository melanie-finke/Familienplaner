import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { MemberView } from '../../core/api.models';
import { ApiService } from '../../core/api.service';
import { errorMessage } from '../../core/errors';
import { MemberAvatarComponent } from '../../shared/member-avatar.component';

/**
 * Specification 001, flow E: the shared start page for the children. Large, high-contrast and with little text
 * (NFA-14, NFA-54). In part 1 parents open it from their view; the kitchen tablet follows in part 2.
 */
@Component({
  selector: 'app-children-home-page',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [MemberAvatarComponent, RouterLink],
  template: `
    <main class="kids">
      <h1>Unsere Familie</h1>
      @if (error()) {
        <p class="error" role="alert">{{ error() }}</p>
      }
      <ul class="family" aria-label="Familienmitglieder">
        @for (member of members(); track member.id) {
          <li>
            <app-member-avatar [member]="member" size="large" [showName]="true" />
          </li>
        }
      </ul>
      <section class="coming-soon" aria-label="Bald mehr">
        <span class="sparkle" aria-hidden="true">✨</span>
        <p>Hier kommt bald mehr</p>
      </section>
      <a class="parents-link" routerLink="/eltern">Eltern</a>
    </main>
  `,
  styles: `
    .kids {
      min-height: 100dvh;
      padding: 2rem 1.5rem;
      background: #ffffff;
      color: #111111;
      font-size: 1.75rem; /* 28px – NFA-54: at least 24px */
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 2rem;
    }
    h1 {
      font-size: 2.5rem;
      margin: 0;
    }
    .family {
      list-style: none;
      margin: 0;
      padding: 0;
      display: flex;
      flex-wrap: wrap;
      justify-content: center;
      gap: 2rem;
    }
    .family li {
      width: 9rem;
      display: flex;
      justify-content: center;
    }
    .coming-soon {
      border: 3px solid #111111;
      border-radius: 1.5rem;
      padding: 1.5rem 2rem;
      display: flex;
      align-items: center;
      gap: 1rem;
      min-height: 4rem;
    }
    .coming-soon p {
      margin: 0;
    }
    .sparkle {
      font-size: 3rem;
    }
    .parents-link {
      margin-top: auto;
      min-width: 4rem;
      min-height: 4rem;
      display: inline-flex;
      align-items: center;
      justify-content: center;
      padding: 0 1.5rem;
      border: 2px solid #111111;
      border-radius: 1rem;
      color: #111111;
      text-decoration: none;
      font-size: 1.5rem;
    }
  `,
})
export class ChildrenHomePage implements OnInit {
  private readonly api = inject(ApiService);

  protected readonly members = signal<MemberView[]>([]);
  protected readonly error = signal<string | null>(null);

  async ngOnInit(): Promise<void> {
    try {
      this.members.set(await firstValueFrom(this.api.familyOverview()));
    } catch (error) {
      this.error.set(errorMessage(error));
    }
  }
}
