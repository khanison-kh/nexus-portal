import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth-guard';

export const routes: Routes = [
  {
    path: '',
    loadComponent: () => import('./core/layout/landing/landing').then((m) => m.Landing),
  },
  {
    path: 'login',
    loadComponent: () =>
      import('./core/auth/pages/login/login.component').then((m) => m.LoginComponent),
  },
  {
    path: 'register',
    loadComponent: () =>
      import('./core/auth/pages/register/register.component').then((m) => m.RegisterComponent),
  },
  {
    path: 'dashboard',
    canActivate: [authGuard],
    loadComponent: () => import('./features/dashboard/dashboard').then((m) => m.Dashboard),
  },
  {
    path: 'tickets',
    canActivate: [authGuard],
    loadComponent: () => import('./features/tickets/tickets').then((m) => m.GestionTicket),
  },
  {
    path: 'edt',
    canActivate: [authGuard],
    loadComponent: () => import('./features/edt/edt').then((m) => m.Edt),
  },
  {
    path: 'sidebar',
    canActivate: [authGuard],
    loadComponent: () => import('./core/layout/sidebar/sidebar').then((m) => m.Sidebar),
  },
  { path: '**', redirectTo: '/dashboard' },
];
