import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';

export interface TimetableEvent {
  id: number;
  icsUid: string;
  summary: string;
  teachers: string[];
  studentGroups: string[];
  locations: string[];
  startAt: string; // ISO date string
  endAt: string; // ISO date string
}

export interface StudentGroup {
  id: string;
  name: string;
}

@Component({
  selector: 'app-edt',
  imports: [FormsModule],
  templateUrl: './edt.html',
  styleUrl: './edt.css',
})
export class Edt {
  readonly days = ['Lundi', 'Mardi', 'Mercredi', 'Jeudi', 'Vendredi'];
  readonly hours = [8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18];
  readonly colors = ['#3B82F6', '#10B981', '#8B5CF6', '#F59E0B', '#EF4444', '#06B6D4'];

  studentGroups: StudentGroup[] = [
    { id: 'BUT3-A1', name: 'BUT3 - Groupe A1' },
    { id: 'BUT3-A2', name: 'BUT3 - Groupe A2' },
    { id: 'BUT3-B1', name: 'BUT3 - Groupe B1' },
    { id: 'BUT3-B2', name: 'BUT3 - Groupe B2' },
  ];

  selectedGroup = 'BUT3-A1';

  // Sample data matching backend structure
  events: TimetableEvent[] = [
    {
      id: 1,
      icsUid: 'event-1',
      summary: 'Développement Web',
      teachers: ['M. Dupont'],
      studentGroups: ['BUT3-A1'],
      locations: ['Salle A101'],
      startAt: '2026-02-02T08:00:00Z',
      endAt: '2026-02-02T10:00:00Z',
    },
    {
      id: 2,
      icsUid: 'event-2',
      summary: 'Base de données',
      teachers: ['Mme. Martin'],
      studentGroups: ['BUT3-A1'],
      locations: ['Salle B203'],
      startAt: '2026-02-02T14:00:00Z',
      endAt: '2026-02-02T16:00:00Z',
    },
    {
      id: 3,
      icsUid: 'event-3',
      summary: 'Algorithmique',
      teachers: ['M. Bernard'],
      studentGroups: ['BUT3-A1'],
      locations: ['Salle C105'],
      startAt: '2026-02-03T10:00:00Z',
      endAt: '2026-02-03T12:00:00Z',
    },
    {
      id: 4,
      icsUid: 'event-4',
      summary: 'Projet tuteuré',
      teachers: ['Mme. Leroy'],
      studentGroups: ['BUT3-A1'],
      locations: ['Salle D301'],
      startAt: '2026-02-04T09:00:00Z',
      endAt: '2026-02-04T11:00:00Z',
    },
    {
      id: 5,
      icsUid: 'event-5',
      summary: 'Anglais',
      teachers: ['M. Smith'],
      studentGroups: ['BUT3-A1'],
      locations: ['Salle A102'],
      startAt: '2026-02-05T08:00:00Z',
      endAt: '2026-02-05T10:00:00Z',
    },
    {
      id: 6,
      icsUid: 'event-6',
      summary: 'Réseaux',
      teachers: ['M. Moreau'],
      studentGroups: ['BUT3-A1'],
      locations: ['Salle B201'],
      startAt: '2026-02-06T14:00:00Z',
      endAt: '2026-02-06T16:00:00Z',
    },
  ];

  getEventsForDay(dayIndex: number): TimetableEvent[] {
    return this.events.filter((event) => {
      const eventDay = new Date(event.startAt).getDay();
      // Convert JS day (0=Sun, 1=Mon...) to our index (0=Mon, 1=Tue...)
      return eventDay === dayIndex + 1;
    });
  }

  getEventTop(event: TimetableEvent): number {
    const startHour = new Date(event.startAt).getUTCHours();
    const startMinutes = new Date(event.startAt).getUTCMinutes();
    return (startHour - 8) * 60 + startMinutes + 2;
  }

  getEventHeight(event: TimetableEvent): number {
    const start = new Date(event.startAt).getTime();
    const end = new Date(event.endAt).getTime();
    return (end - start) / (1000 * 60) - 4; // Duration in minutes
  }

  getEventColor(event: TimetableEvent): string {
    return this.colors[event.id % this.colors.length];
  }
}
