import {
  ChangeDetectionStrategy,
  Component,
  computed,
  effect,
  input,
  output,
  signal,
} from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { TimetableRoomDto } from '../../../../services/room.service';
import { TeacherDto } from '../../services/teacher.service';
import { buildYearGroups } from '../../utils/group-utils';

@Component({
  selector: 'edt-group-selector',
  imports: [FormsModule, MatIconModule],
  templateUrl: './group-selector.html',
  styleUrl: './group-selector.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: {
    '(document:mousedown)': 'onDocumentClick($event)',
  },
})
export class GroupSelector {
  studentGroupCodes = input.required<string[]>();
  teachers = input.required<TeacherDto[]>();
  rooms = input.required<TimetableRoomDto[]>();
  isLoading = input<boolean>(false);
  error = input<string | null>(null);
  selectedGroups = input.required<Set<string>>();
  selectedTeachers = input.required<Set<number>>();
  selectedRooms = input.required<Set<number>>();
  isUnusedRoomsSelected = input<boolean>(false);

  selectedGroupsChange = output<Set<string>>();
  selectedTeachersChange = output<Set<number>>();
  selectedRoomsChange = output<Set<number>>();
  unusedRoomsChange = output<boolean>();
  clearGroups = output<void>();

  searchTerm = signal<string>('');
  dropdownOpen = signal<boolean>(false);
  teachersExpanded = signal<boolean>(false);
  roomsExpanded = signal<boolean>(false);
  expandedYears = signal<Set<string>>(new Set());

  constructor() {
    effect(() => {
      const term = this.searchTerm().trim();
      if (term) {
        this.teachersExpanded.set(true);
        this.roomsExpanded.set(true);
        const allYears = this.yearGroups().map((yg) => yg.label);
        this.expandedYears.set(new Set(allYears));
      } else {
        this.teachersExpanded.set(false);
        this.roomsExpanded.set(false);
        this.expandedYears.set(new Set());
      }
    });
  }

  yearGroups = computed(() => {
    if (this.isLoading() || this.error()) return [];
    return buildYearGroups(this.studentGroupCodes(), this.searchTerm());
  });

  selectedGroupsList = computed(() => Array.from(this.selectedGroups()).sort());
  filteredRooms = computed(() => {
    if (this.isLoading() || this.error()) return [];

    const term = this.searchTerm().trim().toLowerCase();
    const rooms = [...this.rooms()].sort((left, right) =>
      left.name.localeCompare(right.name, 'fr', { sensitivity: 'base' }),
    );

    if (!term) {
      return rooms;
    }

    return rooms.filter((room) => room.name.toLowerCase().includes(term));
  });
  filteredTeachers = computed(() => {
    if (this.isLoading() || this.error()) return [];

    const term = this.searchTerm().trim().toLowerCase();
    const teachers = [...this.teachers()].sort((left, right) =>
      left.displayName.localeCompare(right.displayName, 'fr', { sensitivity: 'base' }),
    );

    if (!term) {
      return teachers;
    }

    return teachers.filter(
      (teacher) =>
        teacher.displayName.toLowerCase().includes(term) ||
        teacher.firstName.toLowerCase().includes(term) ||
        teacher.lastName.toLowerCase().includes(term),
    );
  });
  selectedTeacherBadges = computed(() => {
    const selectedTeacherIds = Array.from(this.selectedTeachers());

    return selectedTeacherIds
      .map((teacherId) => {
        const teacher = this.teachers().find((item) => item.id === teacherId);

        return {
          id: teacherId,
          displayName: teacher?.displayName ?? `Enseignant ${teacherId}`,
        };
      })
      .sort((left, right) =>
        left.displayName.localeCompare(right.displayName, 'fr', { sensitivity: 'base' }),
      );
  });
  selectedRoomBadges = computed(() => {
    const selectedRoomIds = Array.from(this.selectedRooms());

    return selectedRoomIds
      .map((roomId) => {
        const room = this.rooms().find((item) => item.id === roomId);

        return {
          id: roomId,
          name: room?.name ?? `Salle ${roomId}`,
        };
      })
      .sort((left, right) => left.name.localeCompare(right.name, 'fr', { sensitivity: 'base' }));
  });

  openDropdown(): void {
    this.dropdownOpen.set(true);
  }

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

  toggleTeachers(): void {
    this.teachersExpanded.update((expanded) => !expanded);
  }

  isTeachersExpanded(): boolean {
    return this.teachersExpanded();
  }

  toggleRooms(): void {
    this.roomsExpanded.update((expanded) => !expanded);
  }

  isRoomsExpanded(): boolean {
    return this.roomsExpanded();
  }

  isGroupSelected(code: string): boolean {
    return this.selectedGroups().has(code);
  }

  isTeacherSelected(teacherId: number): boolean {
    return this.selectedTeachers().has(teacherId);
  }

  isRoomSelected(roomId: number): boolean {
    return this.selectedRooms().has(roomId);
  }

  isBaseSelected(subgroups: string[]): boolean {
    return subgroups.every((code) => this.selectedGroups().has(code));
  }

  toggleGroup(code: string): void {
    const selected = new Set(this.selectedGroups());
    if (selected.has(code)) {
      selected.delete(code);
    } else {
      selected.add(code);
    }
    this.selectedGroupsChange.emit(selected);
  }

  toggleBaseGroup(subgroups: string[]): void {
    const selected = new Set(this.selectedGroups());
    const allSelected = subgroups.every((code) => selected.has(code));
    subgroups.forEach((code) => {
      if (allSelected) {
        selected.delete(code);
      } else {
        selected.add(code);
      }
    });
    this.selectedGroupsChange.emit(selected);
  }

  removeSelectedGroup(code: string): void {
    const selected = new Set(this.selectedGroups());
    selected.delete(code);
    this.selectedGroupsChange.emit(selected);
  }

  toggleTeacher(teacherId: number): void {
    const selected = new Set(this.selectedTeachers());
    if (selected.has(teacherId)) {
      selected.delete(teacherId);
    } else {
      selected.add(teacherId);
    }
    this.selectedTeachersChange.emit(selected);
  }

  removeSelectedTeacher(teacherId: number): void {
    const selected = new Set(this.selectedTeachers());
    selected.delete(teacherId);
    this.selectedTeachersChange.emit(selected);
  }

  toggleRoom(roomId: number): void {
    const selected = new Set(this.selectedRooms());
    if (selected.has(roomId)) {
      selected.delete(roomId);
    } else {
      selected.add(roomId);
    }
    this.selectedRoomsChange.emit(selected);
  }

  removeSelectedRoom(roomId: number): void {
    const selected = new Set(this.selectedRooms());
    selected.delete(roomId);
    this.selectedRoomsChange.emit(selected);
  }

  onClearGroups(): void {
    this.clearGroups.emit();
  }

  clearSearch(): void {
    this.searchTerm.set('');
  }

  toggleUnusedRooms(): void {
    this.unusedRoomsChange.emit(!this.isUnusedRoomsSelected());
  }
}
