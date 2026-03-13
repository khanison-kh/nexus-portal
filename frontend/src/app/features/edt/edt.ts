import { DatePipe } from '@angular/common';
import {
  ChangeDetectionStrategy,
  Component,
  OnDestroy,
  OnInit,
  computed,
  inject,
  signal,
} from '@angular/core';
import { Subscription, forkJoin, of } from 'rxjs';
import { AuthService } from '../../core/auth/services/auth';
import { RoomService, TimetableRoomDto } from '../../services/room.service';
import { EdtEventCard } from './components/edt-event-card/edt-event-card';
import { GroupSelector } from './components/group-selector/group-selector';
import { WeekSelector } from './components/week-selector/week-selector';
import { DAYS, EVENT_COLORS, HOURS, MAX_DATE, MIN_DATE } from './edt.constants';
import { EdtEvent } from './models/edt-event';
import { EdtService } from './services/edt-service';
import { StudentGroupDto, StudentGroupService } from './services/student-group';
import { TeacherDto, TeacherService } from './services/teacher.service';
import { formatWeekStart, getParisDateParts, getWeekStart } from './utils/date-utils';
import { layoutOverlaps } from './utils/layout-utils';

@Component({
  selector: 'app-edt',
  imports: [GroupSelector, WeekSelector, EdtEventCard, DatePipe],
  templateUrl: './edt.html',
  styleUrl: './edt.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Edt implements OnInit, OnDestroy {
  private readonly roomService = inject(RoomService);
  private readonly studentGroupService = inject(StudentGroupService);
  private readonly teacherService = inject(TeacherService);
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
  teachers = signal<TeacherDto[]>([]);
  rooms = signal<TimetableRoomDto[]>([]);
  isLoading = signal<boolean>(false);
  error = signal<string | null>(null);

  timetableLoading = signal<boolean>(false);
  timetableError = signal<string | null>(null);

  selectedGroups = signal<Set<string>>(new Set());
  selectedTeachers = signal<Set<number>>(new Set());
  selectedRooms = signal<Set<number>>(new Set());
  unusedRoomsSelected = signal<boolean>(false);
  currentWeekStart = signal<Date>(getWeekStart(new Date()));
  events = signal<EdtEvent[]>([]);
  selectedEvent = signal<EdtEvent | null>(null);

  private currentTimetableRequestId = 0;
  private activeTimetableRequest: Subscription | null = null;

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
        this.selectedTeachers.set(new Set([teacherId]));
      }
    } else if (role === 'STUDENT') {
      const groupCode = this.authService.getGroupCode();
      if (groupCode) {
        this.selectedGroups.set(new Set([groupCode]));
      }
    }

    this.loadFilters(true);
  }

  ngOnDestroy(): void {
    this.cancelActiveTimetableRequest();
  }

  private loadFilters(autoLoadTimetable: boolean): void {
    this.isLoading.set(true);
    this.error.set(null);

    forkJoin({
      groups: this.studentGroupService.getAllStudentGroups(),
      teachers: this.teacherService.getAllTeachers(),
      rooms: this.roomService.getRoomsUsedInTimetable(),
    }).subscribe({
      next: ({ groups, teachers, rooms }) => {
        this.studentGroups.set(groups);
        this.teachers.set(teachers);
        this.rooms.set(rooms);

        if (
          autoLoadTimetable &&
          (this.selectedGroups().size > 0 ||
            this.selectedTeachers().size > 0 ||
            this.selectedRooms().size > 0 ||
            this.unusedRoomsSelected())
        ) {
          this.loadTimetableForSelection();
        }

        this.isLoading.set(false);
      },
      error: (err) => {
        console.error('Error loading timetable filters:', err);
        this.error.set('Failed to load timetable filters');
        this.isLoading.set(false);
      },
    });
  }

  onSelectedGroupsChange(groups: Set<string>): void {
    this.selectedGroups.set(groups);
    this.loadTimetableForSelection();
  }

  onSelectedTeachersChange(teachers: Set<number>): void {
    this.selectedTeachers.set(teachers);
    this.loadTimetableForSelection();
  }

  onSelectedRoomsChange(rooms: Set<number>): void {
    this.selectedRooms.set(rooms);
    this.loadTimetableForSelection();
  }

  onUnusedRoomsChange(selected: boolean): void {
    this.unusedRoomsSelected.set(selected);
    this.loadTimetableForSelection();
  }

  onClearGroups(): void {
    this.selectedGroups.set(new Set());
    this.selectedTeachers.set(new Set());
    this.selectedRooms.set(new Set());
    this.unusedRoomsSelected.set(false);
    this.events.set([]);
  }

  onWeekStartChange(date: Date): void {
    this.currentWeekStart.set(date);
    this.loadTimetableForSelection();
  }

  private loadTimetableForSelection(): void {
    const requestId = ++this.currentTimetableRequestId;
    this.cancelActiveTimetableRequest();

    const selectedGroupCodes = Array.from(this.selectedGroups());
    const selectedTeacherIds = Array.from(this.selectedTeachers());
    const selectedRoomIds = Array.from(this.selectedRooms());
    const fetchUnusedRooms = this.unusedRoomsSelected();

    if (
      (selectedGroupCodes.length === 0 &&
        selectedTeacherIds.length === 0 &&
        selectedRoomIds.length === 0 &&
        !fetchUnusedRooms) ||
      this.isLoading() ||
      this.error()
    ) {
      this.events.set([]);
      return;
    }

    this.timetableLoading.set(true);
    this.timetableError.set(null);

    const weekStart = formatWeekStart(this.currentWeekStart());
    const selectedGroupRequests = selectedGroupCodes.map((code) =>
      this.timetableService.getTimetableForGroupWeek(code, weekStart),
    );
    const teacherRequests = selectedTeacherIds.map((teacherId) =>
      this.timetableService.getTimetableForTeacherWeek(teacherId, this.currentWeekStart()),
    );
    const roomRequests = selectedRoomIds.map((roomId) =>
      this.timetableService.getTimetableForRoomWeek(roomId, this.currentWeekStart()),
    );

    if (fetchUnusedRooms) {
      const allGroupRequests = this.studentGroupCodes().map((code) =>
        this.timetableService.getTimetableForGroupWeek(code, weekStart),
      );

      this.activeTimetableRequest = forkJoin({
        allGroupEvents:
          allGroupRequests.length > 0 ? forkJoin(allGroupRequests) : of([] as EdtEvent[][]),
        teacherEvents:
          teacherRequests.length > 0 ? forkJoin(teacherRequests) : of([] as EdtEvent[][]),
        roomEvents: roomRequests.length > 0 ? forkJoin(roomRequests) : of([] as EdtEvent[][]),
      }).subscribe({
        next: ({ allGroupEvents, teacherEvents, roomEvents }) => {
          if (requestId !== this.currentTimetableRequestId) {
            return;
          }

          const allGroupCombined = allGroupEvents.flat();
          const selectedGroupEvents =
            selectedGroupCodes.length > 0
              ? allGroupCombined.filter((event) =>
                  event.studentGroups.some((groupCode) => selectedGroupCodes.includes(groupCode)),
                )
              : [];
          const selectedTeacherEvents = teacherEvents.flat();
          const selectedRoomEvents = roomEvents.flat();
          const mergedSelectionEvents = this.mergeEvents([
            ...selectedGroupEvents,
            ...selectedTeacherEvents,
            ...selectedRoomEvents,
          ]);
          const unusedEvents = this.computeUnusedRoomsEvents(allGroupCombined);

          this.events.set(this.sortEvents([...mergedSelectionEvents, ...unusedEvents]));
          this.timetableLoading.set(false);
          this.activeTimetableRequest = null;
        },
        error: (err) => {
          if (requestId !== this.currentTimetableRequestId) {
            return;
          }

          console.error('Error loading timetable:', err);
          this.timetableError.set('Failed to load timetable');
          this.events.set([]);
          this.timetableLoading.set(false);
          this.activeTimetableRequest = null;
        },
      });

      return;
    }

    const requests = [...selectedGroupRequests, ...teacherRequests, ...roomRequests];

    if (requests.length === 0) {
      this.events.set([]);
      this.timetableLoading.set(false);
      return;
    }

    this.activeTimetableRequest = forkJoin(requests).subscribe({
      next: (selectionEvents) => {
        if (requestId !== this.currentTimetableRequestId) {
          return;
        }

        this.events.set(this.mergeEvents(selectionEvents.flat()));
        this.timetableLoading.set(false);
        this.activeTimetableRequest = null;
      },
      error: (err) => {
        if (requestId !== this.currentTimetableRequestId) {
          return;
        }

        console.error('Error loading timetable:', err);
        this.timetableError.set('Failed to load timetable');
        this.events.set([]);
        this.timetableLoading.set(false);
        this.activeTimetableRequest = null;
      },
    });
  }

  private cancelActiveTimetableRequest(): void {
    if (!this.activeTimetableRequest) {
      return;
    }

    this.activeTimetableRequest.unsubscribe();
    this.activeTimetableRequest = null;
    this.timetableLoading.set(false);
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

  private sortEvents(events: EdtEvent[]): EdtEvent[] {
    return [...events].sort(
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
