import { DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { forkJoin } from 'rxjs';
import { EdtEventCard } from './components/edt-event-card/edt-event-card';
import { GroupSelector } from './components/group-selector/group-selector';
import { WeekSelector } from './components/week-selector/week-selector';
import { DAYS, EVENT_COLORS, HOURS, MAX_DATE, MIN_DATE } from './edt.constants';
import { EdtEvent } from './models/edt-event';
import { EdtService } from './services/edt-service';
import { StudentGroupDto, StudentGroupService } from './services/student-group';
import { formatWeekStart, getParisDateParts, getWeekStart } from './utils/date-utils';
import { layoutOverlaps } from './utils/layout-utils';
import { AuthService } from '../../core/auth/services/auth';

@Component({
  selector: 'app-edt',
  imports: [GroupSelector, WeekSelector, EdtEventCard, DatePipe],
  templateUrl: './edt.html',
  styleUrl: './edt.css',
})
export class Edt implements OnInit {
  private readonly studentGroupService = inject(StudentGroupService);
  private readonly timetableService = inject(EdtService);
  private readonly authService = inject(AuthService);

  readonly days = DAYS;
  readonly hours = HOURS;
  readonly colors = EVENT_COLORS;
  readonly minDate = MIN_DATE;
  readonly maxDate = MAX_DATE;

  private courseColorMap = new Map<string, string>();
  private nextColorIndex = 0;

  studentGroups = signal<StudentGroupDto[]>([]);
  isLoading = signal<boolean>(false);
  error = signal<string | null>(null);

  timetableLoading = signal<boolean>(false);
  timetableError = signal<string | null>(null);

  selectedGroups = signal<Set<string>>(new Set());
  unusedRoomsSelected = signal<boolean>(false);
  currentWeekStart = signal<Date>(getWeekStart(new Date()));
  events = signal<EdtEvent[]>([]);
  selectedEvent = signal<EdtEvent | null>(null);

  // Track if we are currently displaying a specific teacher's auto-loaded schedule
  isViewingTeacherSchedule = signal<boolean>(false);

  studentGroupCodes = computed(() => this.studentGroups().map((g) => g.code));

  daysWithDates = computed(() => {
    return this.days.map((day, index) => {
      const date = new Date(this.currentWeekStart());
      date.setDate(date.getDate() + index);
      const formatter = new Intl.DateTimeFormat('fr-FR', { day: '2-digit' });
      return `${day} ${formatter.format(date)}`;
    });
  });

  ngOnInit(): void {
    const role = this.authService.getUserRole();
    if (role === 'TEACHER') {
      const teacherId = this.authService.getTeacherId();
      if (teacherId) {
        this.isViewingTeacherSchedule.set(true);
        this.loadTeacherTimetable(teacherId);
        this.loadStudentGroups(false);
      } else {
        this.loadStudentGroups(true);
      }
    } else if (role === 'STUDENT') {
      const groupCode = this.authService.getGroupCode();
      if (groupCode) {
        this.selectedGroups.set(new Set([groupCode]));
      }
      this.loadStudentGroups(true);
    } else {
      this.loadStudentGroups(true);
    }
  }

  private loadStudentGroups(autoLoadTimetable: boolean): void {
    this.isLoading.set(true);
    this.error.set(null);

    this.studentGroupService.getAllStudentGroups().subscribe({
      next: (groups) => {
        this.studentGroups.set(groups);
        if (autoLoadTimetable && groups.length > 0 && this.selectedGroups().size > 0) {
          this.loadTimetableForSelectedGroups();
        }
        this.isLoading.set(false);
      },
      error: (err) => {
        console.error('Error loading student groups:', err);
        this.error.set('Failed to load student groups');
        this.isLoading.set(false);
      },
    });
  }

  onSelectedGroupsChange(groups: Set<string>): void {
    this.selectedGroups.set(groups);
    this.isViewingTeacherSchedule.set(false);
    this.loadTimetableForSelectedGroups();
  }

  onUnusedRoomsChange(selected: boolean): void {
    this.unusedRoomsSelected.set(selected);
    this.loadTimetableForSelectedGroups();
  }

  onClearGroups(): void {
    this.selectedGroups.set(new Set());
    this.isViewingTeacherSchedule.set(false);
    this.unusedRoomsSelected.set(false);
    this.events.set([]);
  }

  onWeekStartChange(date: Date): void {
    this.currentWeekStart.set(date);
    if (this.isViewingTeacherSchedule()) {
      const teacherId = this.authService.getTeacherId();
      if (teacherId) this.loadTeacherTimetable(teacherId);
    } else {
      this.loadTimetableForSelectedGroups();
    }
  }

  private loadTeacherTimetable(teacherId: number): void {
    this.timetableLoading.set(true);
    this.timetableError.set(null);
    this.timetableService.getTimetableForTeacherWeek(teacherId, this.currentWeekStart()).subscribe({
      next: (events) => {
        this.events.set(this.mergeEvents(events));
        this.timetableLoading.set(false);
      },
      error: (err) => {
        console.error('Error loading teacher timetable:', err);
        this.timetableError.set('Failed to load schedule for teacher');
        this.events.set([]);
        this.timetableLoading.set(false);
      }
    });
  }

  private loadTimetableForSelectedGroups(): void {
    const selected = Array.from(this.selectedGroups());
    const fetchAll = this.unusedRoomsSelected();

    if ((selected.length === 0 && !fetchAll) || this.isLoading() || this.error()) {
      this.events.set([]);
      return;
    }

    this.timetableLoading.set(true);
    this.timetableError.set(null);

    const weekStart = formatWeekStart(this.currentWeekStart());
    const groupsToFetch = fetchAll ? this.studentGroupCodes() : selected;

    const requests = groupsToFetch.map((code) =>
      this.timetableService.getTimetableForGroupWeek(code, weekStart),
    );

    forkJoin(requests).subscribe({
      next: (groupsEvents) => {
        const combined = groupsEvents.flat();
        let finalEvents = this.mergeEvents(combined);

        if (fetchAll) {
          finalEvents = finalEvents.filter((e) =>
            e.studentGroups.some((g) => selected.includes(g)),
          );
          const unusedEvents = this.computeUnusedRoomsEvents(combined);
          finalEvents = [...finalEvents, ...unusedEvents].sort(
            (a, b) => new Date(a.startAt).getTime() - new Date(b.startAt).getTime(),
          );
        }

        this.events.set(finalEvents);
        this.timetableLoading.set(false);
      },
      error: (err) => {
        console.error('Error loading timetable:', err);
        this.timetableError.set('Failed to load timetable');
        this.events.set([]);
        this.timetableLoading.set(false);
      },
    });
  }

  private mergeEvents(events: EdtEvent[]): EdtEvent[] {
    const map = new Map<string, EdtEvent>();
    events.forEach((event) => {
      const key = event.icsUid ?? String(event.id);
      if (!map.has(key)) {
        map.set(key, {
          id: event.id,
          icsUid: event.icsUid ?? String(event.id),
          summary: event.summary,
          teachers: event.teachers,
          studentGroups: event.studentGroups,
          rooms: event.rooms,
          startAt: event.startAt,
          endAt: event.endAt,
        });
      }
    });

    return Array.from(map.values()).sort(
      (a, b) => new Date(a.startAt).getTime() - new Date(b.startAt).getTime(),
    );
  }

  private computeUnusedRoomsEvents(allEvents: EdtEvent[]): EdtEvent[] {
    const allRoomsArray = this.extractUniqueRooms(allEvents);
    if (allRoomsArray.length === 0) return [];

    const unusedEvents: EdtEvent[] = [];
    let fakeEventId = -1;

    // Iterate Mon(0) to Fri(4). Skip Saturday(5).
    for (let dayOffset = 0; dayOffset < 5; dayOffset++) {
      const baseDate = new Date(this.currentWeekStart());
      baseDate.setDate(baseDate.getDate() + dayOffset);
      const isThursdayOrFriday = dayOffset === 3 || dayOffset === 4;
      const daySlots = this.getSlotsForDay(isThursdayOrFriday);

      for (const slot of daySlots) {
        const slotStart = new Date(baseDate);
        slotStart.setHours(slot.startHour, slot.startMinute, 0, 0);

        const slotEnd = new Date(baseDate);
        slotEnd.setHours(slot.endHour, slot.endMinute, 0, 0);

        const unusedRoomsForSlot = this.getUnusedRoomsForSlot(
          allEvents,
          allRoomsArray,
          slotStart.getTime(),
          slotEnd.getTime(),
        );

        if (unusedRoomsForSlot.length > 0) {
          unusedEvents.push({
            id: fakeEventId--,
            icsUid: `unused-${fakeEventId}`,
            summary: 'Salles libres',
            startAt: slotStart.toISOString(),
            endAt: slotEnd.toISOString(),
            rooms: unusedRoomsForSlot,
            teachers: [],
            studentGroups: [],
          });
        }
      }
    }

    return unusedEvents;
  }

  private extractUniqueRooms(events: EdtEvent[]): string[] {
    const allRooms = new Set<string>();
    events.forEach((event) => {
      event.rooms.forEach((room) => {
        if (room && room.trim() !== '') {
          // Clean room name: "S18 - TP Réseau" -> "S18"
          const cleanRoom = room.split('-')[0].trim();
          allRooms.add(cleanRoom);
        }
      });
    });
    return Array.from(allRooms).sort();
  }

  private getSlotsForDay(
    isThursdayOrFriday: boolean,
  ): Array<{ startHour: number; startMinute: number; endHour: number; endMinute: number }> {
    if (isThursdayOrFriday) {
      return [
        { startHour: 8, startMinute: 0, endHour: 10, endMinute: 0 },
        { startHour: 10, startMinute: 0, endHour: 12, endMinute: 0 },
        { startHour: 13, startMinute: 30, endHour: 15, endMinute: 30 },
        { startHour: 15, startMinute: 30, endHour: 17, endMinute: 30 },
      ];
    }
    return [
      { startHour: 8, startMinute: 0, endHour: 10, endMinute: 0 },
      { startHour: 10, startMinute: 0, endHour: 12, endMinute: 0 },
      { startHour: 14, startMinute: 0, endHour: 16, endMinute: 0 },
      { startHour: 16, startMinute: 0, endHour: 18, endMinute: 0 },
    ];
  }

  private getUnusedRoomsForSlot(
    allEvents: EdtEvent[],
    allRooms: string[],
    slotStartMs: number,
    slotEndMs: number,
  ): string[] {
    const usedRooms = new Set<string>();

    for (const event of allEvents) {
      const eventStartMs = new Date(event.startAt).getTime();
      const eventEndMs = new Date(event.endAt).getTime();

      // Overlap condition: max(start1, start2) < min(end1, end2)
      if (Math.max(slotStartMs, eventStartMs) < Math.min(slotEndMs, eventEndMs)) {
        event.rooms.forEach((room) => {
          const cleanRoom = room.split(' - ')[0].trim();
          usedRooms.add(cleanRoom);
        });
      }
    }

    return allRooms.filter((room) => !usedRooms.has(room));
  }

  getEventsForDay(dayIndex: number): EdtEvent[] {
    const dayEvents = this.events().filter((event) => {
      const eventDay = getParisDateParts(event.startAt).dayOfWeek;
      return eventDay === dayIndex + 1;
    });
    return layoutOverlaps(dayEvents);
  }

  getEventColor(event: EdtEvent): string {
    if (event.summary === 'Salles libres') {
      return '#9CA3AF'; // Gray background
    }

    // Extract base name by removing common group suffixes (e.g., " PSA", " TD 1", " A")
    const baseName = event.summary
      .replace(/\s+(?:(?:PS|TD|TP|CM)\s*[A-Z0-9]{0,2}|[A-Z0-9])$/i, '')
      .trim()
      .toLowerCase();

    if (!this.courseColorMap.has(baseName)) {
      const color = this.colors[this.nextColorIndex % this.colors.length];
      this.courseColorMap.set(baseName, color);
      this.nextColorIndex++;
    }

    return this.courseColorMap.get(baseName)!;
  }
}
