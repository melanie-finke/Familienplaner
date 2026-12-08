import { Routes } from '@angular/router';

import { parentGuard, setupGuard, signedInGuard } from './core/guards';
import { ChildrenHomePage } from './features/children/children-home.page';
import { ChangeCredentialsPage } from './features/credentials/change-credentials.page';
import { FamilyManagementPage } from './features/family/family-management.page';
import { LoginPage } from './features/login/login.page';
import { ParentHomePage } from './features/parent-home/parent-home.page';
import { SetupPage } from './features/setup/setup.page';
import { StartPage } from './features/start/start.page';

export const routes: Routes = [
  { path: '', component: StartPage, title: 'Familienplaner' },
  {
    path: 'einrichten',
    component: SetupPage,
    canActivate: [setupGuard],
    title: 'Familie einrichten',
  },
  { path: 'anmelden', component: LoginPage, title: 'Anmelden' },
  {
    path: 'zugang',
    component: ChangeCredentialsPage,
    canActivate: [signedInGuard],
    title: 'Zugang ändern',
  },
  { path: 'eltern', component: ParentHomePage, canActivate: [parentGuard], title: 'Elternansicht' },
  {
    path: 'eltern/familie',
    component: FamilyManagementPage,
    canActivate: [parentGuard],
    title: 'Familie verwalten',
  },
  {
    path: 'kinder',
    component: ChildrenHomePage,
    canActivate: [parentGuard],
    title: 'Unsere Familie',
  },
  { path: '**', redirectTo: '' },
];
