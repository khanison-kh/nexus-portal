import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { UserService, UserDto } from '../../services/user.service';
import { Header } from '../../header/header';
import { SideBar } from '../../side-bar/side-bar';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-users',
  standalone: true,
  imports: [CommonModule, Header, SideBar, FormsModule],
  templateUrl: './users.component.html',
  styleUrls: ['./users.component.css']
})
export class UsersComponent implements OnInit {
  users: UserDto[] = [];
  filteredUsers: UserDto[] = [];
  searchTerm: string = '';

  // Stats
  totalUsers = 0;
  totalStudents = 0;
  totalTeachers = 0;
  totalVacataires = 0;

  constructor(private userService: UserService) {}

  ngOnInit() {
    this.loadUsers();
  }

  loadUsers() {
    this.userService.getAllUsers().subscribe({
      next: (data) => {
        this.users = data;
        this.filteredUsers = data;
        this.calculateStats();
      },
      error: (err) => console.error('Error loading users', err)
    });
  }

  calculateStats() {
    this.totalUsers = this.users.length;
    this.totalStudents = this.users.filter(u => u.role === 'STUDENT').length;
    this.totalTeachers = this.users.filter(u => u.role === 'TEACHER').length;
    // Assuming Vacataire is not yet clear, mocking or using other logic
    this.totalVacataires = 0; 
  }

  search() {
    if (!this.searchTerm) {
      this.filteredUsers = this.users;
    } else {
      const term = this.searchTerm.toLowerCase();
      this.filteredUsers = this.users.filter(u => 
        u.firstName.toLowerCase().includes(term) || 
        u.lastName.toLowerCase().includes(term) ||
        u.email.toLowerCase().includes(term)
      );
    }
  }

  getRoleLabel(role: string): string {
    switch(role) {
        case 'STUDENT': return 'Étudiant';
        case 'TEACHER': return 'Enseignant';
        case 'ADMINISTRATOR': return 'Administrateur';
        default: return role;
    }
  }
}
