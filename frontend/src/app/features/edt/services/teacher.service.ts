import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export interface TeacherDto {
  id: number;
  firstName: string;
  lastName: string;
  displayName: string;
}

@Injectable({
  providedIn: 'root',
})
export class TeacherService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080/api/teachers';

  getAllTeachers(): Observable<TeacherDto[]> {
    return this.http.get<TeacherDto[]>(this.apiUrl);
  }
}
