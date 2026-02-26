import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface DashboardStats {
  activeUsers: number;
  students: number;
  teachers: number;
  totalTickets: number;
  modificationTickets: number;
  cancellationTickets: number;
  pendingTickets: number;
  approvedTickets: number;
  rejectedTickets: number;
  userEvolution: { [key: string]: number };
  totalRooms: number;
  totalCourses: number;
  utilizationRateWeek: number;
  utilizationRateMonth: number;
  utilizationRateYear: number;
}

@Injectable({ providedIn: 'root' })
export class DashboardService {
  private apiUrl = 'http://localhost:8080/api/dashboard';

  constructor(private http: HttpClient) {}

  getStats(): Observable<DashboardStats> {
    const token = localStorage.getItem('auth_token'); // FIX: clé correcte
    const headers = new HttpHeaders().set('Authorization', `Bearer ${token}`);
    return this.http.get<DashboardStats>(`${this.apiUrl}/stats`, { headers });
  }
}
