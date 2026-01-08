import { Routes } from '@angular/router';
<<<<<<< HEAD
import { LoginComponent } from './pages/login/login.component';
import { RegisterComponent } from './pages/register/register.component';
import { DashboardComponent } from './pages/dashboard/dashboard.component';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'dashboard', component: DashboardComponent },
  { path: '', redirectTo: '/login', pathMatch: 'full' }
=======
import { GestionTicket } from './gestionTicket/gestion-ticket';

export const routes: Routes =
[
  {
    path: 'gestionTicket',
    component: GestionTicket
  }
>>>>>>> develop
];
