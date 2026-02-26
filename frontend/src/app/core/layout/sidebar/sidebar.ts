import { Component, OnInit } from '@angular/core';
import { RouterModule } from '@angular/router';
import {
  Bell,
  Calendar,
  ChartColumn,
  House,
  LucideAngularModule,
  MapPin,
  Settings,
  Ticket,
  User,
} from 'lucide-angular';
import { AuthService } from '../../auth/services/auth';

interface MenuItem {
  label: string;
  link: string;
  icon?: any; //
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
  imports: [RouterModule, LucideAngularModule],
  templateUrl: './sidebar.html',
  styleUrl: './sidebar.css',
})
export class Sidebar implements OnInit {
  menuItems: MenuItem[] = [];
  userRole: string | null = null;

  private allMenuItems: MenuItem[] = [
    { label: 'Accueil', link: '/dashboard', icon: House, roles: [ROLES.ADMIN, 'SECRETARY', 'EDT_SUPERVISOR'] },
    { label: 'Emploi du temps', link: '/edt', icon: Calendar, roles: [...ROLES.ALL_AUTHENTICATED, 'SECRETARY', 'EDT_SUPERVISOR'] },
    { label: 'Utilisateurs', link: '/utilisateurs', icon: User, roles: [ROLES.ADMIN] },
    { label: 'Salles', link: '/salles', icon: MapPin, roles: [ROLES.ADMIN] },
    { label: 'Tickets', link: '/tickets', icon: Ticket, roles: [ROLES.TEACHER] },
    { label: 'Notifications', link: '/notifications', icon: Bell, roles: [...ROLES.ALL_AUTHENTICATED, 'SECRETARY', 'EDT_SUPERVISOR'] },
    { label: 'Paramètres', link: '/parametres', icon: Settings, roles: [ROLES.ADMIN] },
    { label: 'Statistiques', link: '/statistiques', icon: ChartColumn, roles: [ROLES.ADMIN] },
  ];

  constructor(private authService: AuthService) { }

  ngOnInit() {
    this.userRole = this.authService.getUserRole();
    this.menuItems = this.allMenuItems.filter(
      (item) => this.userRole && item.roles.includes(this.userRole),
    );
  }
}
