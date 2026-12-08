import {
  ChangeDetectionStrategy,
  Component,
  OnInit,
  computed,
  inject,
  input,
  output,
  signal,
} from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { toSignal } from '@angular/core/rxjs-interop';
import { firstValueFrom } from 'rxjs';

import { MemberDetails, MemberRequest, MemberRole, Options } from '../../core/api.models';
import { ApiService } from '../../core/api.service';
import { errorMessage } from '../../core/errors';
import { shrinkPhoto } from '../../core/image';
import { ChoicePickerComponent } from '../../shared/choice-picker.component';

/** Form for creating or changing a family member, including the photo. */
@Component({
  selector: 'app-member-form',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [ReactiveFormsModule, ChoicePickerComponent],
  template: `
    <form [formGroup]="form" (ngSubmit)="submit()" class="card" novalidate>
      <h2>
        {{ existing() ? existing()!.member.displayName + ' bearbeiten' : 'Neues Familienmitglied' }}
      </h2>

      <div class="field">
        <label for="displayName">Name</label>
        <input id="displayName" formControlName="displayName" maxlength="40" />
      </div>

      @if (!existing()?.self) {
        <fieldset class="field">
          <legend>Rolle</legend>
          <label class="inline"
            ><input type="radio" formControlName="role" value="CHILD" /> Kind</label
          >
          <label class="inline"
            ><input type="radio" formControlName="role" value="PARENT" /> Elternteil</label
          >
        </fieldset>
      }

      @if (role() === 'PARENT') {
        <div class="field">
          <label for="username">Benutzername</label>
          <input
            id="username"
            formControlName="username"
            autocomplete="off"
            autocapitalize="none"
          />
        </div>
        @if (needsStartPassword()) {
          <div class="field">
            <label for="startPassword">Startpasswort</label>
            <input
              id="startPassword"
              type="text"
              formControlName="startPassword"
              autocomplete="off"
            />
            <small
              >Mindestens 12 Zeichen. Bei der ersten Anmeldung muss es geändert und eine PIN
              festgelegt werden.</small
            >
          </div>
        }
      }

      <fieldset class="field">
        <legend>Farbe</legend>
        <app-choice-picker
          formControlName="color"
          label="Farbe"
          [choices]="options().colors"
          [taken]="takenColors()"
        />
      </fieldset>
      <fieldset class="field">
        <legend>Symbol</legend>
        <app-choice-picker formControlName="symbol" label="Symbol" [choices]="options().symbols" />
      </fieldset>

      <div class="field">
        <label for="photo">Foto (freiwillig, ersetzt das Symbol)</label>
        <input id="photo" type="file" accept="image/*" (change)="photoSelected($event)" />
        @if (existing()?.member?.hasPhoto && !removePhoto()) {
          <button type="button" class="link" (click)="removePhoto.set(true)">Foto entfernen</button>
        }
        @if (removePhoto()) {
          <small>Das Foto wird beim Speichern entfernt.</small>
        }
      </div>

      @if (error()) {
        <p class="error" role="alert">{{ error() }}</p>
      }
      <div class="actions">
        <button type="submit" class="primary" [disabled]="busy()">Speichern</button>
        <button type="button" class="secondary" (click)="cancelled.emit()">Abbrechen</button>
      </div>
    </form>
  `,
})
export class MemberFormComponent implements OnInit {
  private readonly api = inject(ApiService);

  readonly options = input.required<Options>();
  /** Colors already used by other members. */
  readonly takenColors = input<string[]>([]);
  /** The member to change; empty for a new member. */
  readonly existing = input<MemberDetails | null>(null);

  /** Emitted after saving, with a warning if only the photo failed. */
  readonly saved = output<string | null>();
  readonly cancelled = output<void>();

  protected readonly error = signal<string | null>(null);
  protected readonly busy = signal(false);
  protected readonly removePhoto = signal(false);
  private photo: File | null = null;

  protected readonly form = inject(NonNullableFormBuilder).group({
    displayName: [''],
    role: ['CHILD' as MemberRole],
    username: [''],
    startPassword: [''],
    color: [''],
    symbol: [''],
  });

  protected readonly role = toSignal(this.form.controls.role.valueChanges, {
    initialValue: 'CHILD' as MemberRole,
  });

  /** A start password is needed when a member becomes a parent (new, or formerly a child). */
  protected readonly needsStartPassword = computed(
    () => this.role() === 'PARENT' && this.existing()?.member.role !== 'PARENT',
  );

  ngOnInit(): void {
    const existing = this.existing();
    if (existing) {
      this.form.setValue({
        displayName: existing.member.displayName,
        role: existing.member.role,
        username: existing.username ?? '',
        startPassword: '',
        color: existing.member.color,
        symbol: existing.member.symbol,
      });
    }
  }

  protected photoSelected(event: Event): void {
    const files = (event.target as HTMLInputElement).files;
    this.photo = files && files.length > 0 ? files[0] : null;
    if (this.photo) {
      this.removePhoto.set(false);
    }
  }

  protected async submit(): Promise<void> {
    const value = this.form.getRawValue();
    if (!value.displayName.trim()) {
      this.error.set('Bitte gib einen Namen ein.');
      return;
    }
    if (!value.color || !value.symbol) {
      this.error.set('Bitte wähle eine Farbe und ein Symbol.');
      return;
    }
    const existing = this.existing();
    const request: MemberRequest = {
      version: existing?.version,
      displayName: value.displayName,
      role: value.role,
      color: value.color,
      symbol: value.symbol,
      username: value.role === 'PARENT' ? value.username : null,
      startPassword: this.needsStartPassword() ? value.startPassword : null,
    };

    this.busy.set(true);
    this.error.set(null);
    let savedId: number;
    try {
      const saved = existing
        ? await firstValueFrom(this.api.updateMember(existing.member.id, request))
        : await firstValueFrom(this.api.createMember(request));
      savedId = saved.member.id;
    } catch (error) {
      this.error.set(errorMessage(error));
      this.busy.set(false);
      return;
    }
    // The member is saved; a failing photo must not lead to a second, duplicate member
    let warning: string | null = null;
    try {
      if (this.photo) {
        await firstValueFrom(this.api.uploadPhoto(savedId, await shrinkPhoto(this.photo)));
      } else if (this.removePhoto()) {
        await firstValueFrom(this.api.removePhoto(savedId));
      }
    } catch (error) {
      warning = `Gespeichert, aber mit dem Foto hat es nicht geklappt: ${errorMessage(error)}`;
    }
    this.busy.set(false);
    this.saved.emit(warning);
  }
}
