import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { EdtEvent } from '../models/edt-event';

@Injectable({
  providedIn: 'root',
})
export class EdtService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080/api/test/timetable';

  getTimetableForGroupWeek(groupCode: string, weekStart: string): Observable<EdtEvent[]> {
    const params = new HttpParams().set('groupCode', groupCode).set('weekStart', weekStart);

    return this.http.get<EdtEvent[]>(this.apiUrl, { params });
  }
}
