import { DatePipe } from '@angular/common';
import { Component, computed, input, output } from '@angular/core';
import { EdtEvent } from '../../models/edt-event';
import { getEventHeight, getEventLeft, getEventTop, getEventWidth } from '../../utils/layout-utils';

@Component({
  selector: 'edt-event-card',
  imports: [DatePipe],
  templateUrl: './edt-event-card.html',
  styleUrl: './edt-event-card.css',
})
export class EdtEventCard {
  event = input.required<EdtEvent>();
  color = input.required<string>();
  eventClicked = output<EdtEvent>();

  top = computed(() => getEventTop(this.event()));
  height = computed(() => getEventHeight(this.event()));
  left = computed(() => getEventLeft(this.event()));
  width = computed(() => getEventWidth(this.event()));
}
