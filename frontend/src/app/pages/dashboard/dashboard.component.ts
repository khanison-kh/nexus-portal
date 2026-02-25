import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../core/auth/services/auth';
import { Router } from '@angular/router';
import { AdminDashboardComponent } from '../admin-dashboard/admin-dashboard.component';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, AdminDashboardComponent],
  template: `
    <div class="dashboard-container" *ngIf="userRole !== 'ADMINISTRATOR'">
      <h1>Bienvenue sur le NEXUS Portal</h1>
      <p>Vous êtes connecté en tant que <strong>{{ userRole }}</strong> !</p>

      <div *ngIf="userRole === 'STUDENT'" class="role-section student-section">
        <h2>Espace Étudiant</h2>
        <p>Consultez votre emploi du temps et vos notes.</p>
      </div>

      <div *ngIf="userRole === 'TEACHER'" class="role-section teacher-section">
        <h2>Espace Enseignant</h2>
        <p>Gérez vos cours et les notes des étudiants.</p>
      </div>

      <button (click)="logout()" class="btn-logout">Se déconnecter</button>
    </div>

    <app-admin-dashboard *ngIf="userRole === 'ADMINISTRATOR'"></app-admin-dashboard>
  `,
  styles: [`
    .dashboard-container {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      height: 100vh;
      font-family: 'Inter', sans-serif;
      text-align: center;
    }
    .role-section {
      margin: 20px 0;
      padding: 20px;
      border-radius: 8px;
      width: 80%;
      max-width: 600px;
    }
    .student-section { background-color: #f0fdf4; border: 1px solid #bbf7d0; color: #14532d; }
    .teacher-section { background-color: #fff7ed; border: 1px solid #fed7aa; color: #7c2d12; }
    
    .btn-logout {
      margin-top: 1rem;
      padding: 0.5rem 1rem;
      background-color: #ff007f;
      color: white;
      border: none;
      border-radius: 4px;
      cursor: pointer;
    }
  `]
})
export class DashboardComponent implements OnInit {
  userRole: string | null = '';

  constructor(private authService: AuthService, private router: Router) {}

  ngOnInit() {
      this.userRole = this.authService.getUserRole();
  }

  logout() {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
