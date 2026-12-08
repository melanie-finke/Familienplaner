import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { ApiService } from '../../core/api.service';
import { errorMessage } from '../../core/errors';
import { SessionStore } from '../../core/session.store';

/**
 * Change own password and/or PIN. After a start password both are required (specification 001, flow A step 4 and
 * "PIN oder Passwort vergessen").
 */
@Component({
  selector: 'app-change-credentials-page',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [ReactiveFormsModule, RouterLink],
  template: `
    <main class="page narrow">
      <h1>Zugang ändern</h1>
      @if (mustChange()) {
        <p>
          Du hast ein Startpasswort bekommen. Bitte lege jetzt dein eigenes Passwort und deine PIN
          für das Küchen-Tablet fest.
        </p>
      } @else {
        <p>Ändere dein Passwort, deine PIN oder beides. Leere Felder bleiben unverändert.</p>
      }
      <form [formGroup]="form" (ngSubmit)="submit()" class="card" novalidate>
        <div class="field">
          <label for="currentPassword">{{
            mustChange() ? 'Startpasswort' : 'Bisheriges Passwort'
          }}</label>
          <input
            id="currentPassword"
            type="password"
            formControlName="currentPassword"
            autocomplete="current-password"
          />
        </div>
        <div class="field">
          <label for="newPassword">Neues Passwort</label>
          <input
            id="newPassword"
            type="password"
            formControlName="newPassword"
            autocomplete="new-password"
          />
          <small>Mindestens 12 Zeichen.</small>
        </div>
        <div class="field">
          <label for="newPasswordRepeat">Neues Passwort wiederholen</label>
          <input
            id="newPasswordRepeat"
            type="password"
            formControlName="newPasswordRepeat"
            autocomplete="new-password"
          />
        </div>
        <div class="field">
          <label for="newPin">Neue PIN für das Küchen-Tablet</label>
          <input
            id="newPin"
            type="password"
            inputmode="numeric"
            formControlName="newPin"
            autocomplete="off"
            maxlength="6"
          />
          <small>4 bis 6 Ziffern.</small>
        </div>
        @if (error()) {
          <p class="error" role="alert">{{ error() }}</p>
        }
        @if (saved()) {
          <p class="success" role="status">Gespeichert.</p>
        }
        <div class="actions">
          <button type="submit" class="primary" [disabled]="busy()">Speichern</button>
          @if (!mustChange()) {
            <a routerLink="/eltern">Zurück</a>
          } @else {
            <button type="button" class="link" (click)="logout()">Abmelden</button>
          }
        </div>
      </form>
    </main>
  `,
})
export class ChangeCredentialsPage {
  private readonly api = inject(ApiService);
  private readonly store = inject(SessionStore);
  private readonly router = inject(Router);

  protected readonly mustChange = computed(
    () => this.store.session()?.mustChangeCredentials ?? false,
  );
  protected readonly error = signal<string | null>(null);
  protected readonly saved = signal(false);
  protected readonly busy = signal(false);
  protected readonly form = inject(NonNullableFormBuilder).group({
    currentPassword: [''],
    newPassword: [''],
    newPasswordRepeat: [''],
    newPin: [''],
  });

  protected async submit(): Promise<void> {
    const value = this.form.getRawValue();
    this.saved.set(false);
    if (value.newPassword !== value.newPasswordRepeat) {
      this.error.set('Die beiden neuen Passwörter sind nicht gleich.');
      return;
    }
    this.busy.set(true);
    this.error.set(null);
    try {
      const wasPending = this.mustChange();
      const session = await firstValueFrom(
        this.api.changeCredentials({
          currentPassword: value.currentPassword,
          newPassword: value.newPassword || undefined,
          newPin: value.newPin || undefined,
        }),
      );
      this.store.set(session);
      this.form.reset();
      if (wasPending) {
        await this.router.navigateByUrl('/eltern');
      } else {
        this.saved.set(true);
      }
    } catch (error) {
      this.error.set(errorMessage(error));
    } finally {
      this.busy.set(false);
    }
  }

  protected async logout(): Promise<void> {
    try {
      await firstValueFrom(this.api.logout());
    } finally {
      this.store.clear();
      await this.router.navigateByUrl('/anmelden');
    }
  }
}
