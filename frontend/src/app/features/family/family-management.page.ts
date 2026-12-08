import {
  ChangeDetectionStrategy,
  Component,
  OnInit,
  computed,
  inject,
  signal,
} from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { MemberDetails, Options } from '../../core/api.models';
import { ApiService } from '../../core/api.service';
import { errorMessage } from '../../core/errors';
import { SessionStore } from '../../core/session.store';
import { MemberAvatarComponent } from '../../shared/member-avatar.component';
import { MemberFormComponent } from './member-form.component';

/** Specification 001: family management for parents. */
@Component({
  selector: 'app-family-management-page',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [FormsModule, RouterLink, MemberAvatarComponent, MemberFormComponent],
  template: `
    <main class="page">
      <header class="page-header">
        <h1>Familie verwalten</h1>
        <a routerLink="/eltern">Zur Startseite</a>
      </header>

      @if (notice()) {
        <p class="success" role="status">{{ notice() }}</p>
      }
      @if (error()) {
        <p class="error" role="alert">{{ error() }}</p>
      }

      @if (editing() !== undefined && options()) {
        <app-member-form
          [options]="options()!"
          [existing]="editing() ?? null"
          [takenColors]="takenColors()"
          (saved)="afterSave($event)"
          (cancelled)="editing.set(undefined)"
        />
      } @else {
        <ul class="member-list">
          @for (details of members(); track details.member.id) {
            <li class="card member">
              <app-member-avatar [member]="details.member" [photoVersion]="photoVersion()" />
              <div class="member-info">
                <strong>{{ details.member.displayName }}</strong>
                <span>
                  {{ details.member.role === 'PARENT' ? 'Elternteil' : 'Kind' }}
                  · {{ details.member.colorLabel }} · {{ details.member.symbolLabel }}
                  @if (details.username) {
                    · Benutzername: {{ details.username }}
                  }
                  @if (details.self) {
                    · (du)
                  }
                </span>
              </div>

              @if (confirmDelete() === details.member.id) {
                <div
                  class="confirm"
                  role="alertdialog"
                  [attr.aria-label]="details.member.displayName + ' löschen'"
                >
                  <p>
                    {{ details.member.displayName }} wirklich löschen? Alle Daten
                    @if (details.member.hasPhoto) {
                      und das Foto
                    }
                    werden dauerhaft entfernt.
                  </p>
                  <button type="button" class="danger" (click)="remove(details)">
                    Ja, löschen
                  </button>
                  <button type="button" class="secondary" (click)="confirmDelete.set(null)">
                    Nein
                  </button>
                </div>
              } @else if (resetFor() === details.member.id) {
                <form class="confirm" (ngSubmit)="resetCredentials(details)">
                  <label [for]="'start-' + details.member.id"
                    >Neues Startpasswort für {{ details.member.displayName }}</label
                  >
                  <input
                    [id]="'start-' + details.member.id"
                    name="startPassword"
                    [(ngModel)]="startPassword"
                    autocomplete="off"
                  />
                  <small
                    >Mindestens 12 Zeichen. Passwort und PIN müssen bei der nächsten Anmeldung neu
                    festgelegt werden.</small
                  >
                  <div class="actions">
                    <button type="submit" class="primary">Zurücksetzen</button>
                    <button type="button" class="secondary" (click)="resetFor.set(null)">
                      Abbrechen
                    </button>
                  </div>
                </form>
              } @else {
                <div class="member-actions">
                  <button type="button" class="secondary" (click)="edit(details)">
                    Bearbeiten
                  </button>
                  @if (details.member.role === 'PARENT' && !details.self) {
                    <button type="button" class="secondary" (click)="startReset(details)">
                      Passwort zurücksetzen
                    </button>
                  }
                  <button
                    type="button"
                    class="secondary"
                    (click)="confirmDelete.set(details.member.id)"
                  >
                    Löschen
                  </button>
                </div>
              }
            </li>
          }
        </ul>
        <div class="actions">
          <button type="button" class="primary" (click)="edit(null)" [disabled]="!options()">
            Familienmitglied hinzufügen
          </button>
        </div>
      }
    </main>
  `,
  styles: `
    .member-list {
      list-style: none;
      padding: 0;
      margin: 0 0 1.5rem;
      display: grid;
      gap: 1rem;
    }
    .member {
      display: flex;
      flex-wrap: wrap;
      align-items: center;
      gap: 1rem;
    }
    .member-info {
      display: flex;
      flex-direction: column;
      flex: 1 1 12rem;
    }
    .member-actions,
    .confirm {
      display: flex;
      flex-wrap: wrap;
      gap: 0.5rem;
      align-items: center;
    }
    .confirm {
      flex-basis: 100%;
    }
    .confirm p {
      flex-basis: 100%;
      margin: 0;
    }
    form.confirm {
      flex-direction: column;
      align-items: stretch;
    }
  `,
})
export class FamilyManagementPage implements OnInit {
  private readonly api = inject(ApiService);
  private readonly store = inject(SessionStore);
  private readonly router = inject(Router);

  protected readonly members = signal<MemberDetails[]>([]);
  protected readonly options = signal<Options | null>(null);
  protected readonly error = signal<string | null>(null);
  protected readonly notice = signal<string | null>(null);
  /** undefined: list is shown; null: new member; otherwise the member being changed. */
  protected readonly editing = signal<MemberDetails | null | undefined>(undefined);
  protected readonly confirmDelete = signal<number | null>(null);
  protected readonly resetFor = signal<number | null>(null);
  protected readonly photoVersion = signal(Date.now());
  protected startPassword = '';

  protected readonly takenColors = computed(() => {
    const editingId = this.editing()?.member.id;
    return this.members()
      .filter((details) => details.member.id !== editingId)
      .map((details) => details.member.color);
  });

  async ngOnInit(): Promise<void> {
    try {
      this.options.set(await firstValueFrom(this.api.options()));
    } catch (error) {
      this.error.set(errorMessage(error));
    }
    await this.reload();
  }

  protected edit(details: MemberDetails | null): void {
    this.notice.set(null);
    this.error.set(null);
    this.editing.set(details);
  }

  protected async afterSave(warning: string | null): Promise<void> {
    this.editing.set(undefined);
    this.photoVersion.set(Date.now());
    this.notice.set(warning ?? 'Gespeichert.');
    await this.reload();
  }

  protected startReset(details: MemberDetails): void {
    this.startPassword = '';
    this.notice.set(null);
    this.resetFor.set(details.member.id);
  }

  protected async resetCredentials(details: MemberDetails): Promise<void> {
    this.error.set(null);
    try {
      await firstValueFrom(this.api.resetCredentials(details.member.id, this.startPassword));
      this.resetFor.set(null);
      this.notice.set(
        `Das Startpasswort für ${details.member.displayName} ist gesetzt. Sag es ${details.member.displayName} persönlich.`,
      );
    } catch (error) {
      this.error.set(errorMessage(error));
    }
  }

  protected async remove(details: MemberDetails): Promise<void> {
    this.error.set(null);
    try {
      await firstValueFrom(this.api.deleteMember(details.member.id));
      this.confirmDelete.set(null);
      if (details.self) {
        this.store.clear();
        await this.router.navigateByUrl('/anmelden');
        return;
      }
      this.notice.set(`${details.member.displayName} wurde gelöscht.`);
      await this.reload();
    } catch (error) {
      this.confirmDelete.set(null);
      this.error.set(errorMessage(error));
    }
  }

  private async reload(): Promise<void> {
    try {
      this.members.set(await firstValueFrom(this.api.members()));
    } catch (error) {
      this.error.set(errorMessage(error));
    }
  }
}
