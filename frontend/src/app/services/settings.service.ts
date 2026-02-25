import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface AppSetting {
  key: string;
  value: string;
  description: string;
}

@Injectable({ providedIn: 'root' })
export class SettingsService {
  private apiUrl = 'http://localhost:8080/api/settings';

  constructor(private http: HttpClient) {}

  private getHeaders(): HttpHeaders {
    const token = localStorage.getItem('auth_token');
    return new HttpHeaders().set('Authorization', `Bearer ${token}`);
  }

  getAll(): Observable<AppSetting[]> {
    return this.http.get<AppSetting[]>(this.apiUrl, { headers: this.getHeaders() });
  }

  update(key: string, value: string): Observable<AppSetting> {
    return this.http.put<AppSetting>(`${this.apiUrl}/${key}`, { value }, { headers: this.getHeaders() });
  }

  updateBulk(updates: Record<string, string>): Observable<any> {
    return this.http.put(this.apiUrl, updates, { headers: this.getHeaders() });
  }
}
