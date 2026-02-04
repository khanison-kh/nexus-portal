import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export interface TimetableEventDto {
  id: number;
  icsUid: string;
  summary: string;
  startAt: string;
  endAt: string;
  locations: string[];
  teachers: string[];
  studentGroups: string[];
}

@Injectable({
  providedIn: 'root',
})
export class TimetableService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080/api/test/timetable';

  getTimetableForGroupWeek(groupCode: string, weekStart: string): Observable<TimetableEventDto[]> {
    return this.http.get<TimetableEventDto[]>(
      `${this.apiUrl}?groupCode=${encodeURIComponent(groupCode)}&weekStart=${encodeURIComponent(weekStart)}`,
    );
  }
}
