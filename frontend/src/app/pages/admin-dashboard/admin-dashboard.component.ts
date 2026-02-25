import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DashboardService, DashboardStats } from '../../core/auth/services/dashboard.service';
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
        // On garde stats à null → le template affiche 0 pour toutes les valeurs
      }
    });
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
