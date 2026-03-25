import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface UserDto {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  role: string;
  groupCode?: string;
  createdAt: string;
}

export interface ImportReport {
  created: number;
  skipped: number;
  errors: number;
  errorMessages: string[];
}

@Injectable({
  providedIn: 'root',
})
export class UserService {
  private apiUrl = 'http://localhost:8080/api/users';

  constructor(private http: HttpClient) {}

  private getHeaders(): HttpHeaders {
    const token = localStorage.getItem('auth_token');
    return new HttpHeaders().set('Authorization', `Bearer ${token}`);
  }

  getAllUsers(): Observable<UserDto[]> {
    return this.http.get<UserDto[]>(this.apiUrl, { headers: this.getHeaders() });
  }

  importUsers(file: File): Observable<ImportReport> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<ImportReport>(`${this.apiUrl}/import`, formData, {
      headers: this.getHeaders()
    });
  }

  exportUsers(): Observable<Blob> {
    return this.http.get(`${this.apiUrl}/export`, {
      headers: this.getHeaders(),
      responseType: 'blob'
    });
  }

  createUser(data: { firstName: string; lastName: string; email: string; role: string; groupCode?: string; password: string }): Observable<any> {
    return this.http.post(this.apiUrl, data, { headers: this.getHeaders() });
  }

  updateUser(id: number, data: { firstName?: string; lastName?: string; email?: string; role?: string; groupCode?: string; password?: string }): Observable<any> {
    return this.http.put(`${this.apiUrl}/${id}`, data, { headers: this.getHeaders() });
  }

  deleteUser(id: number): Observable<any> {
    return this.http.delete(`${this.apiUrl}/${id}`, { headers: this.getHeaders() });
  }
}

