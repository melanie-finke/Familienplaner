import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import {
  ChangeCredentialsRequest,
  MemberDetails,
  MemberRequest,
  MemberView,
  Options,
  SessionInfo,
  SetupRequest,
} from './api.models';

/** All calls to the server in one place. */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);

  setupStatus(): Observable<{ setupRequired: boolean }> {
    return this.http.get<{ setupRequired: boolean }>('/api/setup/status');
  }

  setup(request: SetupRequest): Observable<SessionInfo> {
    return this.http.post<SessionInfo>('/api/setup', request);
  }

  options(): Observable<Options> {
    return this.http.get<Options>('/api/options');
  }

  login(username: string, password: string): Observable<SessionInfo> {
    return this.http.post<SessionInfo>('/api/auth/login', { username, password });
  }

  logout(): Observable<void> {
    return this.http.post<void>('/api/auth/logout', null);
  }

  me(): Observable<SessionInfo> {
    return this.http.get<SessionInfo>('/api/auth/me');
  }

  changeCredentials(request: ChangeCredentialsRequest): Observable<SessionInfo> {
    return this.http.post<SessionInfo>('/api/auth/credentials', request);
  }

  familyOverview(): Observable<MemberView[]> {
    return this.http.get<MemberView[]>('/api/family/overview');
  }

  members(): Observable<MemberDetails[]> {
    return this.http.get<MemberDetails[]>('/api/members');
  }

  createMember(request: MemberRequest): Observable<MemberDetails> {
    return this.http.post<MemberDetails>('/api/members', request);
  }

  updateMember(id: number, request: MemberRequest): Observable<MemberDetails> {
    return this.http.put<MemberDetails>(`/api/members/${id}`, request);
  }

  deleteMember(id: number): Observable<void> {
    return this.http.delete<void>(`/api/members/${id}`);
  }

  uploadPhoto(id: number, photo: Blob): Observable<void> {
    const form = new FormData();
    form.append('file', photo, 'foto.jpg');
    return this.http.put<void>(`/api/members/${id}/photo`, form);
  }

  removePhoto(id: number): Observable<void> {
    return this.http.delete<void>(`/api/members/${id}/photo`);
  }

  resetCredentials(id: number, startPassword: string): Observable<void> {
    return this.http.post<void>(`/api/members/${id}/reset-credentials`, { startPassword });
  }
}

/** URL of a member's photo; `version` makes the browser load a new photo after an upload. */
export function photoUrl(memberId: number, version: number | string = ''): string {
  return `/api/family/members/${memberId}/photo${version !== '' ? `?v=${version}` : ''}`;
}
