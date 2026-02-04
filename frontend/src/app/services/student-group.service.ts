import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

/**
 * DTO matching backend StudentGroupDto
 */
export interface StudentGroupDto {
  id: number;
  code: string;
  adeResourceId: number;
}

/**
 * Service for managing student groups.
 * Fetches student group data from the backend API.
 */
@Injectable({
  providedIn: 'root',
})
export class StudentGroupService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080/api/test/student-groups';

  /**
   * Retrieves all student groups from the backend.
   * @returns Observable of student group array
   */
  getAllStudentGroups(): Observable<StudentGroupDto[]> {
    return this.http.get<StudentGroupDto[]>(this.apiUrl);
  }
}
