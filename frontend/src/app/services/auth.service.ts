import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { tap } from 'rxjs/operators';
import { jwtDecode } from 'jwt-decode';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = 'http://localhost:8080/api/auth';

  constructor(private http: HttpClient) {}

  register(userData: any): Observable<any> {
    // Force role to STUDENT just in case, though backend enforces it too.
    const { email, password } = userData;
    const payload = { email, password, role: 'STUDENT' };
    return this.http.post(`${this.apiUrl}/register`, payload).pipe(
      tap((response: any) => {
        if (response && response.token) {
          this.saveToken(response.token);
        }
      })
    );
  }

  login(credentials: any): Observable<any> {
    return this.http.post(`${this.apiUrl}/login`, credentials).pipe(
      tap((response: any) => {
        if (response && response.token) {
          this.saveToken(response.token);
        }
      })
    );
  }

  saveToken(token: string) {
    localStorage.setItem('auth_token', token);
  }

  getToken(): string | null {
    return localStorage.getItem('auth_token');
  }

  logout() {
    localStorage.removeItem('auth_token');
  }
  
  isLoggedIn(): boolean {
      return !!this.getToken();
  }

  getUserRole(): string | null {
      const token = this.getToken();
      if (!token) return null;
      try {
          const decoded: any = jwtDecode(token);
          // Backend returns 'role' as a list of strings like ["ADMINISTRATOR"]
          // We return the first one or just the value if it's a string
          if (decoded.role) {
             return Array.isArray(decoded.role) ? decoded.role[0] : decoded.role;
          }
          return null;
      } catch (e) {
          return null;
      }
  }

  getUserName(): string | null {
    const token = this.getToken();
    if (!token) return null;
    try {
        const decoded: any = jwtDecode(token);
        return decoded.sub || null; // 'sub' usually holds the username/email
    } catch (e) {
        return null;
    }
  }
}
