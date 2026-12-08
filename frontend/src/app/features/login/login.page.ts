import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { ApiService } from '../../core/api.service';
import { errorMessage } from '../../core/errors';
import { SessionStore } from '../../core/session.store';

/** Specification 001, flow B: a parent signs in on their own device. */
@Component({
  selector: 'app-login-page',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [ReactiveFormsModule],
  template: `
    <main class="page narrow">
      <h1>Anmelden</h1>
      <form [formGroup]="form" (ngSubmit)="submit()" class="card" novalidate>
        <div class="field">
          <label for="username">Benutzername</label>
          <input
            id="username"
            formControlName="username"
            autocomplete="username"
            autocapitalize="none"
          />
        </div>
        <div class="field">
          <label for="password">Passwort</label>
          <input
            id="password"
            type="password"
            formControlName="password"
            autocomplete="current-password"
          />
        </div>
        @if (error()) {
          <p class="error" role="alert">{{ error() }}</p>
        }
        <div class="actions">
          <button type="submit" class="primary" [disabled]="busy()">Anmelden</button>
        </div>
      </form>
      <p class="hint">
        Passwort vergessen? Der andere Elternteil kann es in der Familienverwaltung zurücksetzen.
      </p>
    </main>
  `,
})
export class LoginPage {
  private readonly api = inject(ApiService);
  private readonly store = inject(SessionStore);
  private readonly router = inject(Router);

  protected readonly error = signal<string | null>(null);
  protected readonly busy = signal(false);
  protected readonly form = inject(NonNullableFormBuilder).group({
    username: [''],
    password: [''],
  });

  protected async submit(): Promise<void> {
    const { username, password } = this.form.getRawValue();
    if (!username.trim() || !password) {
      this.error.set('Bitte gib Benutzername und Passwort ein.');
      return;
    }
    this.busy.set(true);
    this.error.set(null);
    try {
      const session = await firstValueFrom(this.api.login(username, password));
      this.store.set(session);
      await this.router.navigateByUrl(session.mustChangeCredentials ? '/zugang' : '/eltern');
    } catch (error) {
      this.error.set(errorMessage(error));
      this.form.controls.password.reset();
    } finally {
      this.busy.set(false);
    }
  }
}
