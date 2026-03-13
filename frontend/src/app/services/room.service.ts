import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface RoomDto {
  id: number;
  name: string;
  capacity: number;
  type: string;
  adeResourceId: number | null;
}

export interface TimetableRoomDto {
  id: number;
  name: string;
  type: string;
}

export interface ImportReport {
  created: number;
  skipped: number;
  errors: number;
  errorMessages: string[];
}

@Injectable({ providedIn: 'root' })
export class RoomService {
  private apiUrl = 'http://localhost:8080/api/rooms';

  constructor(private http: HttpClient) {}

  private getHeaders(): HttpHeaders {
    const token = localStorage.getItem('auth_token');
    return new HttpHeaders().set('Authorization', `Bearer ${token}`);
  }

  getRooms(): Observable<RoomDto[]> {
    return this.http.get<RoomDto[]>(this.apiUrl, { headers: this.getHeaders() });
  }

  getRoomsUsedInTimetable(): Observable<TimetableRoomDto[]> {
    return this.http.get<TimetableRoomDto[]>(`${this.apiUrl}/used-in-timetable`, {
      headers: this.getHeaders(),
    });
  }

  createRoom(data: Partial<RoomDto>): Observable<RoomDto> {
    return this.http.post<RoomDto>(this.apiUrl, data, { headers: this.getHeaders() });
  }

  updateRoom(id: number, data: Partial<RoomDto>): Observable<any> {
    return this.http.put(`${this.apiUrl}/${id}`, data, { headers: this.getHeaders() });
  }

  deleteRoom(id: number): Observable<any> {
    return this.http.delete(`${this.apiUrl}/${id}`, { headers: this.getHeaders() });
  }

  importRooms(file: File): Observable<ImportReport> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<ImportReport>(`${this.apiUrl}/import`, formData, {
      headers: this.getHeaders(),
    });
  }

  exportRooms(): Observable<Blob> {
    return this.http.get(`${this.apiUrl}/export`, {
      headers: this.getHeaders(),
      responseType: 'blob',
    });
  }
}
