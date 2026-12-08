import { HttpErrorResponse } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';

import { SessionInfo } from './api.models';
import { ApiService } from './api.service';

/**
 * Who is signed in on this device. Only a cache for the user interface – the server checks every request itself.
 */
@Injectable({ providedIn: 'root' })
export class SessionStore {
  private readonly api = inject(ApiService);
  private readonly current = signal<SessionInfo | null>(null);
  private loaded = false;

  readonly session = this.current.asReadonly();
  readonly signedIn = computed(() => this.current() !== null);

  /** Asks the server once who is signed in (e.g. after reloading the page). */
  async load(): Promise<SessionInfo | null> {
    if (!this.loaded) {
      try {
        this.current.set(await firstValueFrom(this.api.me()));
      } catch (error) {
        if (!(error instanceof HttpErrorResponse) || error.status !== 401) {
          throw error;
        }
        this.current.set(null);
      }
      this.loaded = true;
    }
    return this.current();
  }

  set(session: SessionInfo): void {
    this.current.set(session);
    this.loaded = true;
  }

  clear(): void {
    this.current.set(null);
    this.loaded = true;
  }

  /** Forget the cached state, e.g. when the server answered 401. */
  invalidate(): void {
    this.current.set(null);
    this.loaded = false;
  }
}
