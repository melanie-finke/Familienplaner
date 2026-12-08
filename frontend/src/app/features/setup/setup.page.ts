import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { Options } from '../../core/api.models';
import { ApiService } from '../../core/api.service';
import { errorMessage } from '../../core/errors';
import { SessionStore } from '../../core/session.store';
import { ChoicePickerComponent } from '../../shared/choice-picker.component';

/** Specification 001, flow A: the first parent sets up the family. */
@Component({
  selector: 'app-setup-page',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [ReactiveFormsModule, ChoicePickerComponent],
  template: `
    <main class="page narrow">
      <h1>Familie einrichten</h1>
      <p>
        Willkommen! Lege zuerst dein eigenes Konto an. Danach kannst du die anderen
        Familienmitglieder hinzufügen.
      </p>

      <form [formGroup]="form" (ngSubmit)="submit()" class="card" novalidate>
        <div class="field">
          <label for="displayName">Dein Name in der App</label>
          <input
            id="displayName"
            formControlName="displayName"
            maxlength="40"
            autocomplete="nickname"
          />
          <small>So sehen dich die Kinder, z. B. „Mama“ oder „Papa“.</small>
        </div>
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
            autocomplete="new-password"
          />
          <small>Mindestens 12 Zeichen.</small>
        </div>
        <div class="field">
          <label for="passwordRepeat">Passwort wiederholen</label>
          <input
            id="passwordRepeat"
            type="password"
            formControlName="passwordRepeat"
            autocomplete="new-password"
          />
        </div>
        <div class="field">
          <label for="pin">PIN für das Küchen-Tablet</label>
          <input
            id="pin"
            type="password"
            inputmode="numeric"
            formControlName="pin"
            autocomplete="off"
            maxlength="6"
          />
          <small>4 bis 6 Ziffern.</small>
        </div>

        @if (options(); as opts) {
          <fieldset class="field">
            <legend>Deine Farbe</legend>
            <app-choice-picker formControlName="color" label="Farbe" [choices]="opts.colors" />
          </fieldset>
          <fieldset class="field">
            <legend>Dein Symbol</legend>
            <app-choice-picker formControlName="symbol" label="Symbol" [choices]="opts.symbols" />
          </fieldset>
        }

        @if (error()) {
          <p class="error" role="alert">{{ error() }}</p>
        }
        <div class="actions">
          <button type="submit" class="primary" [disabled]="busy()">Konto anlegen</button>
        </div>
      </form>
    </main>
  `,
})
export class SetupPage implements OnInit {
  private readonly api = inject(ApiService);
  private readonly store = inject(SessionStore);
  private readonly router = inject(Router);

  protected readonly options = signal<Options | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly busy = signal(false);

  protected readonly form = inject(NonNullableFormBuilder).group({
    displayName: ['', Validators.required],
    username: ['', Validators.required],
    password: ['', Validators.required],
    passwordRepeat: ['', Validators.required],
    pin: ['', Validators.required],
    color: ['', Validators.required],
    symbol: ['', Validators.required],
  });

  async ngOnInit(): Promise<void> {
    try {
      this.options.set(await firstValueFrom(this.api.options()));
    } catch (error) {
      this.error.set(errorMessage(error));
    }
  }

  protected async submit(): Promise<void> {
    const value = this.form.getRawValue();
    const problem = this.check(value);
    if (problem) {
      this.error.set(problem);
      return;
    }
    this.busy.set(true);
    this.error.set(null);
    try {
      const session = await firstValueFrom(
        this.api.setup({
          displayName: value.displayName,
          username: value.username,
          password: value.password,
          pin: value.pin,
          color: value.color,
          symbol: value.symbol,
        }),
      );
      this.store.set(session);
      await this.router.navigateByUrl('/eltern/familie');
    } catch (error) {
      this.error.set(errorMessage(error));
    } finally {
      this.busy.set(false);
    }
  }

  /** Quick hints before sending; the server checks all rules again. */
  private check(value: ReturnType<typeof this.form.getRawValue>): string | null {
    if (!value.displayName.trim() || !value.username.trim() || !value.password || !value.pin) {
      return 'Bitte fülle alle Felder aus.';
    }
    if (value.password !== value.passwordRepeat) {
      return 'Die beiden Passwörter sind nicht gleich.';
    }
    if (!value.color || !value.symbol) {
      return 'Bitte wähle eine Farbe und ein Symbol.';
    }
    return null;
  }
}
