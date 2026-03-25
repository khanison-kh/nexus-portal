import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { EdtEvent } from '../models/edt-event';

@Injectable({
  providedIn: 'root',
})
export class EdtService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080/api/timetable';

  getTimetableForGroupWeek(groupCode: string, weekStart: string): Observable<EdtEvent[]> {
    const params = new HttpParams().set('groupCode', groupCode).set('weekStart', weekStart);

    return this.http.get<EdtEvent[]>(this.apiUrl, { params });
  }

  getTimetableForTeacherWeek(teacherId: number, weekStartDt: Date): Observable<EdtEvent[]> {
    const start = new Date(weekStartDt);
    const end = new Date(weekStartDt);
    end.setDate(end.getDate() + 7);

    // Using specific endpoint /by-period which expects Instant formats like ISO strings
    const params = new HttpParams()
      .set('start', start.toISOString())
      .set('end', end.toISOString())
      .set('teacherId', teacherId.toString());

    return this.http.get<EdtEvent[]>(`${this.apiUrl}/by-period`, { params });
  }

  getTimetableForRoomWeek(roomId: number, weekStartDt: Date): Observable<EdtEvent[]> {
    const start = new Date(weekStartDt);
    const end = new Date(weekStartDt);
    end.setDate(end.getDate() + 7);

    const params = new HttpParams()
      .set('start', start.toISOString())
      .set('end', end.toISOString())
      .set('roomId', roomId.toString());

    return this.http.get<EdtEvent[]>(`${this.apiUrl}/by-period`, { params });
  }
}
