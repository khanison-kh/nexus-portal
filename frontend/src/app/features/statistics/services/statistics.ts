import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { RoomUsageStats } from '../models/room-usage-stats';

@Injectable({
  providedIn: 'root',
})
export class StatisticsService {
  private apiUrl = 'http://localhost:8080/api/statistics';

  constructor(private http: HttpClient) {}

  getLocationUsageStats(startDate: string, endDate: string): Observable<RoomUsageStats[]> {
    const params = new HttpParams().set('startDate', startDate).set('endDate', endDate);
    return this.http.get<RoomUsageStats[]>(`${this.apiUrl}/rooms`, { params });
  }
}
