import { Component, HostListener, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatNativeDateModule } from '@angular/material/core';
import { MatDatepickerInputEvent, MatDatepickerModule } from '@angular/material/datepicker';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { forkJoin } from 'rxjs';
import { StudentGroupDto, StudentGroupService } from '../services/student-group.service';
import { TimetableEventDto, TimetableService } from '../services/timetable.service';

export interface TimetableEvent {
  id: number;
  icsUid: string;
  summary: string;
  teachers: string[];
  studentGroups: string[];
  locations: string[];
  startAt: string; // ISO date string
  endAt: string; // ISO date string
  overlapIndex?: number;
  overlapCount?: number;
}

@Component({
  selector: 'app-edt',
  imports: [
    FormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatDatepickerModule,
    MatNativeDateModule,
  ],
  templateUrl: './edt.html',
  styleUrl: './edt.css',
})
export class Edt implements OnInit {
  private readonly studentGroupService = inject(StudentGroupService);
  private readonly timetableService = inject(TimetableService);

  readonly days = ['Lundi', 'Mardi', 'Mercredi', 'Jeudi', 'Vendredi', 'Samedi'];
  readonly hours = [8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18];
  readonly colors = ['#3B82F6', '#10B981', '#8B5CF6', '#F59E0B', '#EF4444', '#06B6D4'];

  // Use signals for reactive state management (Angular 20 best practice)
  studentGroups = signal<StudentGroupDto[]>([]);
  isLoading = signal<boolean>(false);
  error = signal<string | null>(null);
  timetableLoading = signal<boolean>(false);
  timetableError = signal<string | null>(null);
  dropdownOpen = signal<boolean>(false);
  expandedYears = signal<Set<string>>(new Set(['1ère année']));
  selectedGroups = signal<Set<string>>(new Set());
  currentWeekStart = signal<Date>(this.getWeekStart(new Date()));

  minDate = new Date(2025, 8, 1); // September 1, 2025
  maxDate = new Date(2026, 7, 31); // August 31, 2026

  studentGroupCodes = signal<string[]>([]);

  onDateChange(event: MatDatepickerInputEvent<Date>): void {
    if (event.value) {
      this.currentWeekStart.set(this.getWeekStart(event.value));
      this.loadTimetableForSelectedGroups();
    }
  }

  ngOnInit(): void {
    this.loadStudentGroups();
  }

  /**
   * Fetches all student groups from the backend on component initialization.
   */
  private loadStudentGroups(): void {
    this.isLoading.set(true);
    this.error.set(null);

    this.studentGroupService.getAllStudentGroups().subscribe({
      next: (groups) => {
        this.studentGroups.set(groups);
        console.log(
          'Student group codes:',
          groups.map((group) => group.code),
        );
        if (groups.length > 0) {
          this.studentGroupCodes.set(groups.map((group) => group.code));
          const firstCode = groups[0].code;
          this.loadTimetableForSelectedGroups();
        } else {
          this.studentGroupCodes.set([]);
          this.events = [];
        }
        this.isLoading.set(false);
      },
      error: (err) => {
        console.error('Error loading student groups:', err);
        this.error.set('Failed to load student groups');
        this.studentGroupCodes.set([]);
        this.selectedGroups.set(new Set());
        this.events = [];
        this.isLoading.set(false);
      },
    });
  }

  toggleDropdown(): void {
    this.dropdownOpen.set(!this.dropdownOpen());
  }

  @HostListener('document:click', ['$event'])
  onDocumentClick(event: MouseEvent): void {
    const target = event.target as HTMLElement;
    if (!target.closest('.dropdown')) {
      this.dropdownOpen.set(false);
    }
  }

  toggleYear(year: string): void {
    const expanded = new Set(this.expandedYears());
    if (expanded.has(year)) {
      expanded.delete(year);
    } else {
      expanded.add(year);
    }
    this.expandedYears.set(expanded);
  }

  isYearExpanded(year: string): boolean {
    return this.expandedYears().has(year);
  }

  isGroupSelected(code: string): boolean {
    return this.selectedGroups().has(code);
  }

  isBaseSelected(children: string[]): boolean {
    return children.every((code) => this.selectedGroups().has(code));
  }

  toggleGroup(code: string): void {
    const selected = new Set(this.selectedGroups());
    if (selected.has(code)) {
      selected.delete(code);
    } else {
      selected.add(code);
    }
    this.selectedGroups.set(selected);
    this.loadTimetableForSelectedGroups();
  }

  toggleBaseGroup(children: string[]): void {
    const selected = new Set(this.selectedGroups());
    const allSelected = children.every((code) => selected.has(code));
    children.forEach((code) => {
      if (allSelected) {
        selected.delete(code);
      } else {
        selected.add(code);
      }
    });
    this.selectedGroups.set(selected);
    this.loadTimetableForSelectedGroups();
  }

  clearSelectedGroups(): void {
    this.selectedGroups.set(new Set());
    this.events = [];
  }

  removeSelectedGroup(code: string): void {
    const selected = new Set(this.selectedGroups());
    selected.delete(code);
    this.selectedGroups.set(selected);
    this.loadTimetableForSelectedGroups();
  }

  getSelectedGroupsList(): string[] {
    return Array.from(this.selectedGroups()).sort();
  }

  changeWeek(offset: number): void {
    const current = new Date(this.currentWeekStart());
    current.setDate(current.getDate() + offset * 7);
    this.currentWeekStart.set(this.getWeekStart(current));
    this.loadTimetableForSelectedGroups();
  }

  getWeekLabel(): string {
    const formatter = new Intl.DateTimeFormat('fr-FR', {
      day: 'numeric',
      month: 'long',
      year: 'numeric',
    });
    return `Semaine du ${formatter.format(this.currentWeekStart())}`;
  }

  getDayWithDate(index: number): string {
    const date = new Date(this.currentWeekStart());
    date.setDate(date.getDate() + index);
    const formatter = new Intl.DateTimeFormat('fr-FR', { day: '2-digit' });
    return `${this.days[index]} ${formatter.format(date)}`;
  }

  private getWeekStart(date: Date): Date {
    const base = new Date(date);
    const day = base.getDay();
    const diff = day === 0 ? -6 : 1 - day;
    base.setDate(base.getDate() + diff);
    base.setHours(0, 0, 0, 0);
    return base;
  }

  private formatWeekStart(date: Date): string {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }

  private loadTimetableForSelectedGroups(): void {
    const selected = Array.from(this.selectedGroups());
    if (selected.length === 0 || this.isLoading() || this.error()) {
      this.events = [];
      return;
    }

    this.timetableLoading.set(true);
    this.timetableError.set(null);

    const weekStart = this.formatWeekStart(this.currentWeekStart());
    const requests = selected.map((code) =>
      this.timetableService.getTimetableForGroupWeek(code, weekStart),
    );

    forkJoin(requests).subscribe({
      next: (groupsEvents) => {
        const combined = groupsEvents.flat();
        this.events = this.mergeEvents(combined);
        this.timetableLoading.set(false);
      },
      error: (err) => {
        console.error('Error loading timetable:', err);
        this.timetableError.set('Failed to load timetable');
        this.events = [];
        this.timetableLoading.set(false);
      },
    });
  }

  private mergeEvents(events: TimetableEventDto[]): TimetableEvent[] {
    const map = new Map<string, TimetableEvent>();
    events.forEach((event) => {
      const key = event.icsUid ?? String(event.id);
      if (!map.has(key)) {
        map.set(key, {
          id: event.id,
          icsUid: event.icsUid ?? String(event.id),
          summary: event.summary,
          teachers: event.teachers,
          studentGroups: event.studentGroups,
          locations: event.locations,
          startAt: event.startAt,
          endAt: event.endAt,
        });
      }
    });

    return Array.from(map.values()).sort(
      (a, b) => new Date(a.startAt).getTime() - new Date(b.startAt).getTime(),
    );
  }

  getYearGroups(): { label: string; groups: { label: string; children: string[] }[] }[] {
    const codes = this.studentGroupCodes();
    if (this.isLoading() || this.error() || codes.length === 0) {
      return [];
    }
    const yearBuckets = new Map<string, string[]>();

    const getYearLabel = (code: string): string => {
      if (
        code.startsWith('BUT3') ||
        code.startsWith('LP') ||
        code.includes('RA') ||
        code.includes('AGED') ||
        code.includes('DACS')
      )
        return '3ème année';
      if (code.includes('S1') || code.includes('S2')) return '1ère année';
      if (code.includes('S3') || code.includes('S4') || code.includes('ASPE')) return '2ème année';
      return 'Autres';
    };

    codes.forEach((code) => {
      const year = getYearLabel(code);
      if (!yearBuckets.has(year)) {
        yearBuckets.set(year, []);
      }
      yearBuckets.get(year)!.push(code);
    });

    const toGroupItems = (yearCodes: string[]) => {
      const baseMap = new Map<string, string[]>();
      const singles: string[] = [];

      yearCodes.forEach((code) => {
        const match = code.match(/^(.*?)([AB])$/);
        if (match) {
          const base = match[1];
          if (!baseMap.has(base)) baseMap.set(base, []);
          baseMap.get(base)!.push(code);
        } else {
          singles.push(code);
        }
      });

      const groups: { label: string; children: string[] }[] = [];

      baseMap.forEach((children, base) => {
        if (children.length >= 2) {
          groups.push({ label: base, children: children.sort() });
        } else {
          singles.push(children[0]);
        }
      });

      singles.sort().forEach((code) => {
        groups.push({ label: code, children: [code] });
      });

      return groups;
    };

    const order = ['1ère année', '2ème année', '3ème année', 'Autres'];
    return order
      .filter((label) => yearBuckets.has(label))
      .map((label) => ({
        label,
        groups: toGroupItems(yearBuckets.get(label)!.sort()),
      }));
  }

  events: TimetableEvent[] = [];

  getEventsForDay(dayIndex: number): TimetableEvent[] {
    const dayEvents = this.events.filter((event) => {
      const eventDay = this.getParisDateParts(event.startAt).dayOfWeek;
      // Convert day (1=Mon..7=Sun) to our index (0=Mon..4=Fri)
      return eventDay === dayIndex + 1;
    });
    return this.layoutOverlaps(dayEvents);
  }

  getEventTop(event: TimetableEvent): number {
    const parts = this.getParisDateParts(event.startAt);
    const startHour = parts.hour;
    const startMinutes = parts.minute;
    return (startHour - 8) * 60 + startMinutes + 2;
  }

  getEventHeight(event: TimetableEvent): number {
    const start = new Date(event.startAt).getTime();
    const end = new Date(event.endAt).getTime();
    return (end - start) / (1000 * 60) - 4; // Duration in minutes
  }

  getEventLeft(event: TimetableEvent): string {
    const index = event.overlapIndex ?? 0;
    const count = Math.max(event.overlapCount ?? 1, 1);
    const percent = (100 / count) * index;
    return `calc(${percent}% + 4px)`;
  }

  getEventWidth(event: TimetableEvent): string {
    const count = Math.max(event.overlapCount ?? 1, 1);
    const percent = 100 / count;
    return `calc(${percent}% - 8px)`;
  }

  getEventColor(event: TimetableEvent): string {
    return this.colors[event.id % this.colors.length];
  }

  private getParisDateParts(isoDate: string): { dayOfWeek: number; hour: number; minute: number } {
    const formatter = new Intl.DateTimeFormat('fr-FR', {
      timeZone: 'Europe/Paris',
      weekday: 'short',
      hour: '2-digit',
      minute: '2-digit',
      hour12: false,
    });
    const parts = formatter.formatToParts(new Date(isoDate));
    const dayPart = parts.find((p) => p.type === 'weekday')?.value ?? '';
    const hour = Number(parts.find((p) => p.type === 'hour')?.value ?? 0);
    const minute = Number(parts.find((p) => p.type === 'minute')?.value ?? 0);
    const dayOfWeek = this.mapFrenchWeekday(dayPart);
    return { dayOfWeek, hour, minute };
  }

  private mapFrenchWeekday(value: string): number {
    const key = value.toLowerCase();
    if (key.startsWith('lun')) return 1;
    if (key.startsWith('mar')) return 2;
    if (key.startsWith('mer')) return 3;
    if (key.startsWith('jeu')) return 4;
    if (key.startsWith('ven')) return 5;
    if (key.startsWith('sam')) return 6;
    if (key.startsWith('dim')) return 7;
    return 1;
  }

  private layoutOverlaps(events: TimetableEvent[]): TimetableEvent[] {
    const sorted = [...events].sort(
      (a, b) => new Date(a.startAt).getTime() - new Date(b.startAt).getTime(),
    );

    type Active = { event: TimetableEvent; end: number; column: number };
    let active: Active[] = [];
    let cluster: TimetableEvent[] = [];
    let maxColumns = 0;

    const finalizeCluster = () => {
      if (cluster.length === 0) return;
      cluster.forEach((ev) => {
        ev.overlapCount = Math.max(maxColumns, 1);
      });
      cluster = [];
      maxColumns = 0;
    };

    for (const event of sorted) {
      const start = new Date(event.startAt).getTime();
      active = active.filter((item) => item.end > start);

      if (active.length === 0) {
        finalizeCluster();
      }

      const used = new Set(active.map((item) => item.column));
      let column = 0;
      while (used.has(column)) column += 1;

      event.overlapIndex = column;
      const end = new Date(event.endAt).getTime();
      active.push({ event, end, column });

      cluster.push(event);
      maxColumns = Math.max(maxColumns, active.length);
    }

    finalizeCluster();
    return sorted;
  }
}
