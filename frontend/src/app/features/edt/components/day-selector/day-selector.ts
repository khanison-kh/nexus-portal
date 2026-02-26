import { Component, computed, input, output } from '@angular/core';
import { MatNativeDateModule } from '@angular/material/core';
import { MatDatepickerInputEvent, MatDatepickerModule } from '@angular/material/datepicker';

@Component({
  selector: 'edt-day-selector',
  imports: [MatDatepickerModule, MatNativeDateModule],
  templateUrl: './day-selector.html',
  styleUrl: './day-selector.css',
})
export class DaySelector {
  currentDay = input.required<Date>();
  minDate = input.required<Date>();
  maxDate = input.required<Date>();

  dayChange = output<Date>();

  dayLabel = computed(() => {
    const date = this.currentDay();
    const day = date.getDate();

    // Short French weekday and month, remove trailing dots and capitalize
    const weekdayFormatter = new Intl.DateTimeFormat('fr-FR', { weekday: 'short' });
    const monthFormatter = new Intl.DateTimeFormat('fr-FR', { month: 'short' });

    let weekday = weekdayFormatter.format(date).replace(/\./g, '').trim();
    let month = monthFormatter.format(date).trim();

    weekday = weekday.charAt(0).toUpperCase() + weekday.slice(1);
    month = month.charAt(0).toUpperCase() + month.slice(1);

    return `${weekday} ${day} ${month}`;
  });

  changeDay(offset: number): void {
    const current = new Date(this.currentDay());
    current.setDate(current.getDate() + offset);
    this.dayChange.emit(current);
  }

  onDateChange(event: MatDatepickerInputEvent<Date>): void {
    if (event.value) {
      this.dayChange.emit(event.value);
    }
  }
}
