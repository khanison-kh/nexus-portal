import { Component, computed, input, output } from '@angular/core';
import { MatNativeDateModule } from '@angular/material/core';
import { MatDatepickerInputEvent, MatDatepickerModule } from '@angular/material/datepicker';
import { getWeekStart } from '../../utils/date-utils';

@Component({
  selector: 'edt-week-selector',
  imports: [MatDatepickerModule, MatNativeDateModule],
  templateUrl: './week-selector.html',
  styleUrl: './week-selector.css',
})
export class WeekSelector {
  currentWeekStart = input.required<Date>();
  minDate = input.required<Date>();
  maxDate = input.required<Date>();

  weekStartChange = output<Date>();

  weekLabel = computed(() => {
    const formatter = new Intl.DateTimeFormat('fr-FR', {
      day: 'numeric',
      month: 'long',
      year: 'numeric',
    });
    return `Semaine du ${formatter.format(this.currentWeekStart())}`;
  });

  changeWeek(offset: number): void {
    const current = new Date(this.currentWeekStart());
    current.setDate(current.getDate() + offset * 7);
    this.weekStartChange.emit(getWeekStart(current));
  }

  onDateChange(event: MatDatepickerInputEvent<Date>): void {
    if (event.value) {
      this.weekStartChange.emit(getWeekStart(event.value));
    }
  }
}
