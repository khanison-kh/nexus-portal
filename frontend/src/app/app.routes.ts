import { Routes } from '@angular/router';
import { AuthGuard } from './auth.guard';
import { Edt } from './edt/edt';
import { GestionTicket } from './gestionTicket/gestion-ticket';
import { DashboardComponent } from './pages/dashboard/dashboard.component';
import { LandingComponent } from './pages/landing/landing.component';
import { LoginComponent } from './pages/login/login.component';
import { RegisterComponent } from './pages/register/register.component';
import { SideBar } from './side-bar/side-bar';

export const routes: Routes = [
  { path: '', component: LandingComponent },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'dashboard', component: DashboardComponent, canActivate: [AuthGuard] },

  { path: 'gestionTicket', component: GestionTicket },
  { path: '', redirectTo: '/login', pathMatch: 'full' },
  { path: 'edt', component: Edt },
  { path: '**', redirectTo: '' },
  { path: 'sidebar', component: SideBar },
];
