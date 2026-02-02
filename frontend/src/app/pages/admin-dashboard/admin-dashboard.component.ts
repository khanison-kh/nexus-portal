import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DashboardService, DashboardStats } from '../../services/dashboard.service';
import { Header } from '../../header/header';
import { SideBar } from '../../side-bar/side-bar';
import { BaseChartDirective } from 'ng2-charts';
import { ChartConfiguration, ChartOptions, ChartType } from 'chart.js';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, Header, SideBar, BaseChartDirective],
  templateUrl: './admin-dashboard.component.html',
  styleUrls: ['./admin-dashboard.component.css']
})
export class AdminDashboardComponent implements OnInit {
  stats: DashboardStats | null = null;
  currentYear = new Date().getFullYear();
  
  // Chart Configuration
  public lineChartData: ChartConfiguration<'line'>['data'] = {
    labels: [],
    datasets: [
      {
        data: [],
        label: 'Inscriptions',
        fill: true,
        tension: 0.5,
        borderColor: '#3b82f6',
        backgroundColor: 'rgba(59, 130, 246, 0.2)'
      }
    ]
  };
  public lineChartOptions: ChartOptions<'line'> = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: { display: false }
    },
    scales: {
      x: { grid: { display: false } },
      y: { grid: { color: 'rgba(0,0,0,0.05)' }, beginAtZero: true }
    }
  };
  public lineChartLegend = false;

  constructor(private dashboardService: DashboardService) {}

  ngOnInit() {
    this.dashboardService.getStats().subscribe({
      next: (data) => {
        this.stats = data;
        this.updateChart(data.userEvolution);
      },
      error: (err) => {
        console.error('Failed to load dashboard stats', err);
        // Fallback mock data
        this.stats = {
            activeUsers: 42,
            students: 35,
            teachers: 5,
            totalTickets: 12,
            modificationTickets: 8,
            cancellationTickets: 4,
            userEvolution: this.generateMockEvolution(),
            totalRooms: 10,
            utilizationRateWeek: 65.5,
            utilizationRateMonth: 72.3,
            utilizationRateYear: 68.9
        };
        this.updateChart(this.stats.userEvolution);
      }
    });
  }

  generateMockEvolution(): { [key: string]: number } {
    const data: { [key: string]: number } = {};
    const today = new Date();
    for (let i = 5; i >= 0; i--) {
        const d = new Date(today.getFullYear(), today.getMonth() - i, 1);
        const key = d.toISOString().split('T')[0];
        // Generate a random increasing number based on month index
        data[key] = 10 + ((5 - i) * 8) + Math.floor(Math.random() * 5); 
    }
    return data;
  }

  updateChart(evolution: { [key: string]: number }) {
    if (!evolution) return;

    const sortedKeys = Object.keys(evolution).sort();
    
    // Take last 6 months
    const keysToUse = sortedKeys.slice(-6);
    
    const labels = keysToUse.map(k => {
        const d = new Date(k);
        return d.toLocaleDateString('fr-FR', { month: 'short', year: 'numeric' });
    });
    
    const data = keysToUse.map(k => evolution[k]);

    this.lineChartData = {
      labels: labels,
      datasets: [
        {
          data: data,
          label: 'Inscriptions',
          fill: true,
          tension: 0.4,
          borderColor: '#3b82f6',
          backgroundColor: 'rgba(59, 130, 246, 0.2)',
          pointBackgroundColor: '#ffffff',
          pointBorderColor: '#3b82f6',
          pointHoverBackgroundColor: '#3b82f6',
          pointHoverBorderColor: '#ffffff'
        }
      ]
    };
  }
}
