import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { AuthService } from '../core/auth/services/auth';

interface MenuItem {
  label: string;
  link: string;
  icon?: string;
}

@Component({
  selector: 'app-side-bar',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './side-bar.html',
  styleUrl: './side-bar.css',
})
export class SideBar implements OnInit {
  menuItems: MenuItem[] = [];
  userRole: string | null = null;

  constructor(private authService: AuthService) {}

  ngOnInit() {
    this.userRole = this.authService.getUserRole();
    this.setMenu(this.userRole);
  }

  setMenu(role: string | null) {
    if (role === 'ADMINISTRATOR') {
      this.menuItems = [
        { label: 'Accueil',        link: '/dashboard' },
        { label: 'Utilisateurs',   link: '/users' },
        { label: 'Salles',         link: '/rooms' },
        { label: 'Notifications',  link: '/notifications' },
        { label: 'Paramètres',     link: '/settings' }
      ];
    } else if (role === 'TEACHER') {
      this.menuItems = [
        { label: 'Accueil',           link: '/dashboard' },
        { label: 'Emploi du temps',   link: '/schedule' },
        { label: 'Tickets',           link: '/tickets' },
        { label: 'Notifications',     link: '/notifications' }
      ];
    } else if (role === 'STUDENT') {
      this.menuItems = [
        { label: 'Accueil',           link: '/dashboard' },
        { label: 'Emploi du temps',   link: '/schedule' },
        { label: 'Notifications',     link: '/notifications' }
      ];
    } else {
      this.menuItems = [
        { label: 'Accueil', link: '/login' }
      ];
    }
  }
}
