import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AuthService } from '../services/auth.service';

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

  constructor(private authService: AuthService) {}

  ngOnInit() {
    const email = this.authService.getUserName();
    if (email) {
        // Simple heuristic to get a "name" from email (e.g. john.doe@... -> John Doe)
        this.username = email.split('@')[0].replace('.', ' '); 
    }
    this.role = this.authService.getUserRole();
  }

  logout() {
    this.authService.logout();
    window.location.reload();
  }
}
