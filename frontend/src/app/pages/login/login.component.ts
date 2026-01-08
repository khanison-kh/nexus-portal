import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {
  loginData = {
    email: '',
    password: '',
    rememberMe: false
  };

  errorMessage: string = '';

  constructor(private router: Router, private authService: AuthService) {}

  onSubmit() {
    this.errorMessage = '';
    console.log('Login attempt:', this.loginData);
    this.authService.login(this.loginData).subscribe({
      next: (res: any) => {
        console.log('Login success', res);
        this.router.navigate(['/dashboard']);
      },
      error: (err: any) => {
        console.error('Login failed', err);
        this.errorMessage = 'Identifiant ou mot de passe non valide';
      }
    });
  }
}
