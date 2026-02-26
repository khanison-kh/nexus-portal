import { Component, computed, effect, HostListener, input, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatIconModule } from '@angular/material/icon';
import { buildYearGroups } from '../../utils/group-utils';

@Component({
  selector: 'edt-group-selector',
  imports: [FormsModule, MatIconModule],
  templateUrl: './group-selector.html',
  styleUrl: './group-selector.css',
})
export class GroupSelector {
  studentGroupCodes = input.required<string[]>();
  isLoading = input<boolean>(false);
  error = input<string | null>(null);
  selectedGroups = input.required<Set<string>>();
  isUnusedRoomsSelected = input<boolean>(false);

  selectedGroupsChange = output<Set<string>>();
  unusedRoomsChange = output<boolean>();
  clearGroups = output<void>();

  searchTerm = signal<string>('');
  dropdownOpen = signal<boolean>(false);
  expandedYears = signal<Set<string>>(new Set());

  constructor() {
    effect(() => {
      const term = this.searchTerm().trim();
      if (term) {
        const allYears = this.yearGroups().map((yg) => yg.label);
        this.expandedYears.set(new Set(allYears));
      } else {
        this.expandedYears.set(new Set());
      }
    });
  }

  yearGroups = computed(() => {
    if (this.isLoading() || this.error()) return [];
    return buildYearGroups(this.studentGroupCodes(), this.searchTerm());
  });

  selectedGroupsList = computed(() => Array.from(this.selectedGroups()).sort());

  openDropdown(): void {
    this.dropdownOpen.set(true);
  }

  @HostListener('document:mousedown', ['$event'])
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
