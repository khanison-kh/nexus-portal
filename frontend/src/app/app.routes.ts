import { Routes } from '@angular/router';
import { Edt } from './edt/edt';
import { GestionTicket } from './gestionTicket/gestion-ticket';
import { DashboardComponent } from './pages/dashboard/dashboard.component';
import { LoginComponent } from './pages/login/login.component';
import { RegisterComponent } from './pages/register/register.component';
export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'dashboard', component: DashboardComponent },
  { path: 'gestionTicket', component: GestionTicket },
  { path: '', redirectTo: '/login', pathMatch: 'full' },
  { path: 'edt', component: Edt },
];
