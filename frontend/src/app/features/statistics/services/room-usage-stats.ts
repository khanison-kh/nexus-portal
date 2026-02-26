import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { IndividualRoomUsageStats } from '../models/individual-room-usage-stats';
import { RoomUsageStats } from '../models/room-usage-stats';

@Injectable({
  providedIn: 'root',
})
export class RoomUsageStatsService {
  private apiUrl = 'http://localhost:8080/api/statistics';

  constructor(private http: HttpClient) {}

  getRoomUsageStats(startDate: string, endDate: string): Observable<RoomUsageStats[]> {
    const params = new URLSearchParams();
    params.append('startDate', startDate);
    params.append('endDate', endDate);
    return this.http.get<RoomUsageStats[]>(`${this.apiUrl}/rooms`, {
      params: Object.fromEntries(params),
    });
  }

  getIndividualRoomUsageStats(
    startDate: string,
    endDate: string,
  ): Observable<IndividualRoomUsageStats[]> {
    const params = new URLSearchParams();
    params.append('startDate', startDate);
    params.append('endDate', endDate);
    return this.http.get<IndividualRoomUsageStats[]>(`${this.apiUrl}/rooms/individual`, {
      params: Object.fromEntries(params),
    });
  }
}
