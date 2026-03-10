import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth-guard';
import { LoginComponent } from './core/auth/pages/login/login.component';
import { RegisterComponent } from './core/auth/pages/register/register.component';
import { Landing } from './core/layout/landing/landing';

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
    loadComponent: () =>
      import('./features/dashboard/dashboard-loader').then((m) => m.DashboardLoader),
  },
  {
    path: 'tickets',
    canActivate: [authGuard],
    loadComponent: () => import('./features/tickets/tickets').then((m) => m.GestionTicket),
  },
  {
    path: 'settings',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/settings/settings.component').then((m) => m.SettingsComponent),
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
  {
    path: 'utilisateurs',
    canActivate: [authGuard],
    title: 'Nexus Portal - Utilisateurs',
    loadComponent: () => import('./features/users/users.component').then((m) => m.UsersComponent),
  },
  {
    path: 'parametres',
    canActivate: [authGuard],
    title: 'Nexus Portal - Paramètres',
    loadComponent: () =>
      import('./features/settings/settings.component').then((m) => m.SettingsComponent),
  },
  {
    path: 'salles',
    canActivate: [authGuard],
    title: 'Nexus Portal - Salles',
    loadComponent: () => import('./features/rooms/rooms.component').then((m) => m.RoomsComponent),
  },
  {
    path: 'recherche-avancee',
    canActivate: [authGuard],
    title: 'Nexus Portal - Recherche Avancée',
    loadComponent: () => import('./features/search-advanced/search-advanced').then((m) => m.SearchAdvanced),
  },
  {
    path: 'notifications',
    canActivate: [authGuard],
    title: 'Nexus Portal - Notifications',
    loadComponent: () => import('./features/notifications/notifications').then((m) => m.Notifications),
  },
  { path: '**', redirectTo: '/dashboard' },
];
