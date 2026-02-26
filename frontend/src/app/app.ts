
import { Component, inject } from '@angular/core';
import { NavigationEnd, Router, RouterModule } from '@angular/router';
import { filter } from 'rxjs/operators';
import { Header } from './core/layout/header/header';
import { Sidebar } from './core/layout/sidebar/sidebar';

@Component({
  selector: 'app-root',
  imports: [RouterModule, Header, Sidebar],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  private router = inject(Router);
  showHeaderAndSidebar = true;

  constructor() {
    this.router.events
      .pipe(filter((event) => event instanceof NavigationEnd))
      .subscribe((event: any) => {
        const url = event.urlAfterRedirects || event.url;
        this.showHeaderAndSidebar = !(
          url === '/' ||
          url.includes('/login') ||
          url.includes('/register') ||
          url.includes('/dashboard') ||
          url.includes('/users') ||
          url.includes('/rooms') ||
          url.includes('/tickets') ||
          url.includes('/settings')
        );
      });
  }
}
