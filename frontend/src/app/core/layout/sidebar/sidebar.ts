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
  ChevronDown,
  ChevronRight,
} from 'lucide-angular';
import { AuthService } from '../../auth/services/auth';

interface MenuItem {
  label: string;
  link?: string;
  icon?: any;
  roles: string[];
  children?: MenuItem[];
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
  ChevronDownIcon = ChevronDown;
  ChevronRightIcon = ChevronRight;

  private allMenuItems: MenuItem[] = [
    { label: 'Tableau de bord', link: '/dashboard', icon: House, roles: [ROLES.ADMIN, 'SECRETARY', 'EDT_SUPERVISOR'] },
    { 
      label: 'Emploi du temps', 
      icon: Calendar, 
      roles: [...ROLES.ALL_AUTHENTICATED, 'SECRETARY', 'EDT_SUPERVISOR'],
      children: [
        { label: 'Accueil', link: '/edt', roles: [...ROLES.ALL_AUTHENTICATED, 'SECRETARY', 'EDT_SUPERVISOR'] },
        { label: 'Tickets', link: '/tickets', roles: [ROLES.TEACHER, 'EDT_SUPERVISOR'] }
      ]
    },
    { label: 'Recherche avancée', link: '/recherche-avancee', icon: MapPin, roles: ['EDT_SUPERVISOR'] },
    { label: 'Utilisateurs', link: '/utilisateurs', icon: User, roles: [ROLES.ADMIN] },
    { label: 'Salles', link: '/salles', icon: MapPin, roles: [ROLES.ADMIN] },
    { label: 'Notifications', link: '/notifications', icon: Bell, roles: [...ROLES.ALL_AUTHENTICATED, 'SECRETARY', 'EDT_SUPERVISOR'] },
    { label: 'Paramètres', link: '/parametres', icon: Settings, roles: [ROLES.ADMIN] },
    { label: 'Statistiques', link: '/statistiques', icon: ChartColumn, roles: [ROLES.ADMIN, 'EDT_SUPERVISOR'] },
  ];

  constructor(private authService: AuthService) { }

  ngOnInit() {
    this.userRole = this.authService.getUserRole();
    this.menuItems = this.filterMenuByRole(this.allMenuItems, this.userRole);
  }

  isMenuOpen: { [key: string]: boolean } = {};

  toggleMenu(label: string) {
    this.isMenuOpen[label] = !this.isMenuOpen[label];
  }

  private filterMenuByRole(items: MenuItem[], role: string | null): MenuItem[] {
    if (!role) return [];
    const filtered: MenuItem[] = [];
    
    for (const item of items) {
      if (item.roles.includes(role)) {
        const newItem = { ...item };
        if (newItem.children) {
          newItem.children = this.filterMenuByRole(newItem.children, role);
        }
        filtered.push(newItem);
        
        // Auto-open nested menus for Responsible EDT for better UX
        if (newItem.children && newItem.children.length > 0) {
           this.isMenuOpen[newItem.label] = true;
        }
      }
    }
    return filtered;
  }
}
