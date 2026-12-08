import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { ApiService } from '../../core/api.service';
import { SessionStore } from '../../core/session.store';
import { MemberAvatarComponent } from '../../shared/member-avatar.component';

/** Start page of the parents' view. Later functions (holiday planner, to-dos …) get their tile here. */
@Component({
  selector: 'app-parent-home-page',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [RouterLink, MemberAvatarComponent],
  template: `
    <main class="page">
      <header class="page-header">
        @if (store.session(); as session) {
          <app-member-avatar [member]="session.member" />
          <h1>Hallo {{ session.member.displayName }}!</h1>
        }
      </header>

      <nav class="tiles" aria-label="Bereiche">
        <a class="tile" routerLink="/eltern/familie">
          <span class="tile-icon" aria-hidden="true">👨‍👩‍👧‍👦</span>
          <span>Familie verwalten</span>
        </a>
        <a class="tile" routerLink="/kinder">
          <span class="tile-icon" aria-hidden="true">🧸</span>
          <span>Kinderansicht ansehen</span>
        </a>
        <a class="tile" routerLink="/zugang">
          <span class="tile-icon" aria-hidden="true">🔑</span>
          <span>Passwort &amp; PIN ändern</span>
        </a>
      </nav>

      <div class="actions">
        <button type="button" class="link" (click)="logout()">Abmelden</button>
      </div>
    </main>
  `,
})
export class ParentHomePage {
  protected readonly store = inject(SessionStore);
  private readonly api = inject(ApiService);
  private readonly router = inject(Router);

  protected async logout(): Promise<void> {
    try {
      await firstValueFrom(this.api.logout());
    } finally {
      this.store.clear();
      await this.router.navigateByUrl('/anmelden');
    }
  }
}
