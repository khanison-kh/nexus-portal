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
    const start = this.currentWeekStart();
    const end = new Date(start);
    end.setDate(end.getDate() + 5);

    const startDay = start.getDate();
    const endDay = end.getDate();

    const monthFormatter = new Intl.DateTimeFormat('fr-FR', { month: 'short' });
    const formatMonth = (date: Date) => {
      let m = monthFormatter.format(date);
      return m.charAt(0).toUpperCase() + m.slice(1);
    };

    if (start.getMonth() === end.getMonth()) {
      return `${startDay} au ${endDay} ${formatMonth(end)}`;
    } else {
      return `${startDay} ${formatMonth(start)} au ${endDay} ${formatMonth(end)}`;
    }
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
