import { Component, OnInit, ViewContainerRef } from '@angular/core';
import { AuthService } from '../../core/auth/services/auth';

@Component({
  selector: 'app-dashboard-loader',
  standalone: true,
  template: '',
})
export class DashboardLoader implements OnInit {
  constructor(
    private vcr: ViewContainerRef,
    private auth: AuthService,
  ) {}

  async ngOnInit(): Promise<void> {
    const role = this.auth.getUserRole();
    if (role === 'ADMINISTRATOR') {
      const mod = await import('../admin-dashboard/admin-dashboard.component');
      this.vcr.createComponent(mod.AdminDashboardComponent);
    } else {
      const mod = await import('./dashboard');
      this.vcr.createComponent(mod.Dashboard);
    }
  }
}
