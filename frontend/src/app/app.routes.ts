import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth-guard';
import { LoginComponent } from './core/auth/pages/login/login.component';
import { RegisterComponent } from './core/auth/pages/register/register.component';
import { Landing } from './core/layout/landing/landing';
import { Dashboard } from './features/dashboard/dashboard';

export const routes: Routes = [
  {
    path: '',
    component: Landing,
  },
  {
    path: 'login',
    component: LoginComponent,
  },
  {
    path: 'register',
    component: RegisterComponent,
  },
  {
    path: 'dashboard',
    canActivate: [authGuard],
    title: 'Nexus Portal - Dashboard',
    component: Dashboard,
  },
  {
    path: 'tickets',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./pages/tickets/tickets.component').then((m) => m.TicketsComponent),
  },
  {
    path: 'settings',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./pages/settings/settings.component').then((m) => m.SettingsComponent),
  },
  {
    path: 'edt',
    canActivate: [authGuard],
    title: 'Nexus Portal - EDT',
    loadComponent: () => import('./features/edt/edt').then((m) => m.Edt),
  },
  {
    path: 'statistiques',
    canActivate: [authGuard],
    title: 'Nexus Portal - Statistiques',
    loadComponent: () => import('./features/statistics/statistics').then((m) => m.Statistics),
  },
  { path: '**', redirectTo: '/dashboard' },
];
