
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { AuthResponse } from '../../models/auth-response';
import { LoginRequest } from '../../models/login-request';
import { RegisterRequest } from '../../models/register-request';
import { AuthService } from '../../services/auth';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule, RouterModule],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css'],
})
export class LoginComponent implements OnInit {
  isRegisterMode = false;

  loginData: LoginRequest & { rememberMe: boolean } = {
    email: '',
    password: '',
    rememberMe: false,
  };

  registerData: RegisterRequest = {
    email: '',
    password: '',
    confirmPassword: '',
  };

  errorMessage: string = '';

  returnUrl: string = '/';

  constructor(
    private router: Router,
    private authService: AuthService,
    private route: ActivatedRoute,
  ) { }

  ngOnInit() {
    // Check if the current route is /register to set initial mode
    if (this.router.url.includes('register')) {
      this.isRegisterMode = true;
    }
    this.returnUrl = this.route.snapshot.queryParams['returnUrl'] || '/';
  }

  toggleMode() {
    this.isRegisterMode = !this.isRegisterMode;
    this.errorMessage = '';
    // Optional: update URL without reloading
    const path = this.isRegisterMode ? 'register' : 'login';
    window.history.pushState(null, '', path);
  }

  // --- Validation Helpers (from RegisterComponent) ---
  validateEmail(email: string): boolean {
    const re = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
    return re.test(email);
  }

  validatePassword(password: string): boolean {
    // Min 8 chars, 1 upper, 1 lower, 1 digit, 1 special char
    const re = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,}$/;
    return re.test(password);
  }

  onLoginSubmit() {
    this.errorMessage = '';
    console.log('Login attempt:', this.loginData);
    const { email, password } = this.loginData;
    this.authService.login({ email, password }).subscribe({
      next: (res: AuthResponse) => {
        console.log('Login success', res);
        const role = this.authService.getUserRole();
        if (this.returnUrl === '/') {
          switch (role) {
            case 'STUDENT':
            case 'TEACHER':
              this.router.navigate(['/edt']);
              break;
            case 'ADMINISTRATOR':
            case 'SECRETARY':
            case 'EDT_SUPERVISOR':
              this.router.navigate(['/dashboard']);
              break;
            default:
              this.router.navigate([this.returnUrl]);
          }
        } else {
          this.router.navigate([this.returnUrl]);
        }
      },
      error: (err: HttpErrorResponse) => {
        console.error('Login failed', err);
        this.errorMessage = 'Identifiant ou mot de passe non valide';
      },
    });
  }

  onRegisterSubmit() {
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
        this.router.navigate([this.returnUrl]);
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
