import { Component, OnInit } from '@angular/core';
import { RouterModule } from '@angular/router';
import { AuthService } from '../../auth/services/auth';

interface MenuItem {
  label: string;
  link: string;
  roles: string[]; // Which roles can see this item
}

// Role constants to avoid repetition
const ROLES = {
  ADMIN: 'ADMINISTRATOR',
  TEACHER: 'TEACHER',
  STUDENT: 'STUDENT',
  ALL_AUTHENTICATED: ['ADMINISTRATOR', 'TEACHER', 'STUDENT'],
  STAFF: ['ADMINISTRATOR', 'TEACHER'],
};

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [RouterModule],
  templateUrl: './sidebar.html',
  styleUrl: './sidebar.css',
})
export class Sidebar implements OnInit {
  menuItems: MenuItem[] = [];
  userRole: string | null = null;

  private allMenuItems: MenuItem[] = [
    { label: 'Accueil', link: '/dashboard', roles: ROLES.ALL_AUTHENTICATED },
    { label: 'Emploi du temps', link: '/edt', roles: ROLES.ALL_AUTHENTICATED },
    { label: 'Utilisateurs', link: '/users', roles: [ROLES.ADMIN] },
    { label: 'Salles', link: '/rooms', roles: [ROLES.ADMIN] },
    { label: 'Statistiques', link: '/statistics', roles: [ROLES.ADMIN] },
    { label: 'Tickets', link: '/tickets', roles: ROLES.STAFF },
    { label: 'Notifications', link: '/notifications', roles: ROLES.ALL_AUTHENTICATED },
  ];

  constructor(private authService: AuthService) {}

  ngOnInit() {
    this.userRole = this.authService.getUserRole();
    this.menuItems = this.allMenuItems.filter(
      (item) => this.userRole && item.roles.includes(this.userRole),
    );
  }
}
