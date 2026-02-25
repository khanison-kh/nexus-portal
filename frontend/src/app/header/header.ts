import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, NavigationEnd } from '@angular/router';
import { AuthService } from '../core/auth/services/auth';
import { filter } from 'rxjs/operators';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './header.html',
  styleUrls: ['./header.css'],
})
export class Header implements OnInit {
  username: string | null = 'Utilisateur';
  role: string | null = 'Guest';
  pageTitle = 'Tableau de bord';

  private readonly ROUTE_TITLES: Record<string, string> = {
    '/dashboard':     'Tableau de bord',
    '/users':         'Gestion des utilisateurs',
    '/rooms':         'Gestion des salles',
    '/tickets':       'Gestion des tickets',
    '/gestionTicket': 'Gestion des tickets',
    '/settings':      'Paramètres',
  };

  constructor(private authService: AuthService, private router: Router) {}

  ngOnInit() {
    const email = this.authService.getUserName();
    if (email) {
      this.username = email.split('@')[0].replace('.', ' ');
    }
    this.role = this.authService.getUserRole();

    // Set title on first load
    this.updateTitle(this.router.url);

    // Update on every navigation
    this.router.events
      .pipe(filter(e => e instanceof NavigationEnd))
      .subscribe((e: any) => this.updateTitle(e.urlAfterRedirects));
  }

  private updateTitle(url: string) {
    const path = url.split('?')[0];
    this.pageTitle = this.ROUTE_TITLES[path] ?? 'Application EDT';
  }

  logout() {
    this.authService.logout();
    window.location.reload();
  }
}
