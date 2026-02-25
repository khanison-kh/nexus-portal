import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface TicketDto {
  id: number;
  description: string;
  status: string;
  type: string;
  createdAt: string;
  author?: { id: number; email: string };
  course?: { id: number; name?: string };
}

@Injectable({ providedIn: 'root' })
export class TicketService {
  private apiUrl = 'http://localhost:8080/api/tickets';

  constructor(private http: HttpClient) {}

  private getHeaders(): HttpHeaders {
    const token = localStorage.getItem('auth_token');
    return new HttpHeaders().set('Authorization', `Bearer ${token}`);
  }

  getTickets(): Observable<TicketDto[]> {
    return this.http.get<TicketDto[]>(this.apiUrl, { headers: this.getHeaders() });
  }

  createTicket(data: Partial<TicketDto>): Observable<TicketDto> {
    return this.http.post<TicketDto>(this.apiUrl, data, { headers: this.getHeaders() });
  }

  updateTicket(id: number, data: Partial<TicketDto>): Observable<any> {
    return this.http.put(`${this.apiUrl}/${id}`, data, { headers: this.getHeaders() });
  }

  deleteTicket(id: number): Observable<any> {
    return this.http.delete(`${this.apiUrl}/${id}`, { headers: this.getHeaders() });
  }
}
