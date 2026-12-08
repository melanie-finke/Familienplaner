import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { ApiService } from '../../core/api.service';
import { errorMessage } from '../../core/errors';
import { SessionStore } from '../../core/session.store';

/** Entry page: sends to setup, sign-in or the parents' start page. */
@Component({
  selector: 'app-start-page',
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <main class="page narrow">
      @if (error()) {
        <p class="error" role="alert">{{ error() }}</p>
        <button type="button" class="primary" (click)="ngOnInit()">Noch einmal versuchen</button>
      } @else {
        <p aria-live="polite">Einen Moment …</p>
      }
    </main>
  `,
})
export class StartPage implements OnInit {
  private readonly api = inject(ApiService);
  private readonly store = inject(SessionStore);
  private readonly router = inject(Router);

  protected readonly error = signal<string | null>(null);

  async ngOnInit(): Promise<void> {
    this.error.set(null);
    try {
      const status = await firstValueFrom(this.api.setupStatus());
      if (status.setupRequired) {
        await this.router.navigateByUrl('/einrichten');
        return;
      }
      const session = await this.store.load();
      if (!session) {
        await this.router.navigateByUrl('/anmelden');
      } else if (session.mustChangeCredentials) {
        await this.router.navigateByUrl('/zugang');
      } else {
        await this.router.navigateByUrl('/eltern');
      }
    } catch (error) {
      this.error.set(errorMessage(error));
    }
  }
}
