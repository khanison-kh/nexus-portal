import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DashboardService, DashboardStats } from '../../services/dashboard.service';
import { Header } from '../../header/header';
import { SideBar } from '../../side-bar/side-bar';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, Header, SideBar],
  templateUrl: './admin-dashboard.component.html',
  styleUrls: ['./admin-dashboard.component.css']
})
export class AdminDashboardComponent implements OnInit {
  stats: DashboardStats | null = null;
  currentYear = new Date().getFullYear();

  constructor(private dashboardService: DashboardService) {}

  ngOnInit() {
    this.dashboardService.getStats().subscribe({
      next: (data) => {
        this.stats = data;
      },
      error: (err) => {
        console.error('Failed to load dashboard stats', err);
        // Fallback to mock data if backend unavailable
        this.stats = {
            activeUsers: 543,
            students: 301,
            teachers: 23,
            totalTickets: 419,
            modificationTickets: 235,
            cancellationTickets: 117
        };
      }
    });
  }
}
