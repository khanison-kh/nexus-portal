import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { NavigationEnd, Router } from '@angular/router';
import { filter } from 'rxjs/operators';
import { AuthService } from '../../auth/services/auth';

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
  pageTitle: string = 'Accueil';

  private routeTitleMap: { [key: string]: string } = {
    '/dashboard': 'Accueil',
    '/edt': 'Emploi du temps',
    '/users': 'Utilisateurs',
    '/rooms': 'Salles',
    '/gestionTicket': 'Gestion des tickets',
    '/notifications': 'Notifications',
  };

  constructor(
    private authService: AuthService,
    private router: Router,
  ) {}

  ngOnInit() {
    const email = this.authService.getUserName();
    if (email) {
      // Simple heuristic to get a "name" from email (e.g. john.doe@... -> John Doe)
      this.username = email.split('@')[0].replace('.', ' ');
    }
    this.role = this.authService.getUserRole();

    // Set initial title
    this.updatePageTitle(this.router.url);

    // Listen to route changes
    this.router.events
      .pipe(filter((event): event is NavigationEnd => event instanceof NavigationEnd))
      .subscribe((event: NavigationEnd) => {
        this.updatePageTitle(event.urlAfterRedirects);
      });
  }

  private updatePageTitle(url: string): void {
    this.pageTitle = this.routeTitleMap[url] || 'Accueil';
  }

  logout() {
    this.authService.logout();
    window.location.reload();
  }
}
