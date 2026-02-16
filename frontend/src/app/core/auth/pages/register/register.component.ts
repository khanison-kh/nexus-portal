import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthResponse } from '../../models/auth-response';
import { RegisterRequest } from '../../models/register-request';
import { AuthService } from '../../services/auth';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.css'],
})
export class RegisterComponent {
  registerData: RegisterRequest = {
    email: '',
    password: '',
    confirmPassword: '',
  };

  errorMessage: string = '';

  constructor(
    private router: Router,
    private authService: AuthService,
  ) {}

  validateEmail(email: string): boolean {
    const re = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
    return re.test(email);
  }

  validatePassword(password: string): boolean {
    // Min 8 chars, 1 upper, 1 lower, 1 digit, 1 special char
    const re = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,}$/;
    return re.test(password);
  }

  onSubmit() {
    this.errorMessage = '';

    // 1. Validate Email
    if (!this.validateEmail(this.registerData.email)) {
      this.errorMessage = "L'adresse email n'est pas valide.";
      return;
    }

    // 2. Validate Password Strength
    if (!this.validatePassword(this.registerData.password)) {
      this.errorMessage =
        'Le mot de passe doit contenir au moins 8 caractères, une majuscule, une minuscule, un chiffre et un caractère spécial.';
      return;
    }

    // 3. Confirm Password
    if (this.registerData.password !== this.registerData.confirmPassword) {
      this.errorMessage = 'Les mots de passe ne correspondent pas !';
      return;
    }

    console.log('Register attempt:', this.registerData);

    this.authService.register(this.registerData).subscribe({
      next: (res: AuthResponse) => {
        console.log('Register success', res);
        this.router.navigate(['/dashboard']);
      },
      error: (err: HttpErrorResponse) => {
        console.error('Register failed', err);
        // Handle 409 Conflict specifically
        if (err.status === 409) {
          this.errorMessage = 'Cet email est déjà utilisé par un autre compte.';
        } else {
          this.errorMessage = "Erreur lors de l'inscription : " + (err.error || 'Erreur inconnue');
        }
      },
    });
  }
}
