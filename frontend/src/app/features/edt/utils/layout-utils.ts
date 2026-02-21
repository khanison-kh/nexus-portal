import { EdtEvent } from '../models/edt-event';
import { getParisDateParts } from './date-utils';

type ActiveEvent = { event: EdtEvent; end: number; column: number };

export function layoutOverlaps(events: EdtEvent[]): EdtEvent[] {
  const sortedEvents = sortEventsByStartTime(events);

  let activeEvents: ActiveEvent[] = [];
  let currentCluster: EdtEvent[] = [];
  let maxColumnsInCluster = 0;

  for (const event of sortedEvents) {
    const start = new Date(event.startAt).getTime();

    // Remove events that have already ended before the current event starts
    activeEvents = activeEvents.filter((item) => item.end > start);

    // If no active events, the previous cluster is complete
    if (activeEvents.length === 0) {
      finalizeCluster(currentCluster, maxColumnsInCluster);
      currentCluster = [];
      maxColumnsInCluster = 0;
    }

    // Find the first available column for the current event
    const column = findFirstAvailableColumn(activeEvents);
    event.overlapIndex = column;

    const end = new Date(event.endAt).getTime();
    activeEvents.push({ event, end, column });
    currentCluster.push(event);

    maxColumnsInCluster = Math.max(maxColumnsInCluster, activeEvents.length);
  }

  // Finalize the last cluster
  finalizeCluster(currentCluster, maxColumnsInCluster);

  return sortedEvents;
}

function sortEventsByStartTime(events: EdtEvent[]): EdtEvent[] {
  return [...events].sort((a, b) => new Date(a.startAt).getTime() - new Date(b.startAt).getTime());
}

function finalizeCluster(cluster: EdtEvent[], maxColumns: number): void {
  if (cluster.length === 0) return;

  const overlapCount = Math.max(maxColumns, 1);
  cluster.forEach((ev) => {
    ev.overlapCount = overlapCount;
  });
}

function findFirstAvailableColumn(activeEvents: ActiveEvent[]): number {
  const usedColumns = new Set(activeEvents.map((item) => item.column));
  let column = 0;
  while (usedColumns.has(column)) {
    column++;
  }
  return column;
}

export function getEventTop(event: EdtEvent): string {
  const parts = getParisDateParts(event.startAt);
  const startHour = parts.hour;
  const startMinutes = parts.minute;
  const minutesFrom8 = (startHour - 8) * 60 + startMinutes;
  const percent = (minutesFrom8 / 660) * 100;
  return `calc(${percent}% + 2px)`;
}

export function getEventHeight(event: EdtEvent): string {
  const start = new Date(event.startAt).getTime();
  const end = new Date(event.endAt).getTime();
  const durationMinutes = (end - start) / (1000 * 60);
  const percent = (durationMinutes / 660) * 100;
  return `calc(${percent}% - 4px)`;
}

export function getEventLeft(event: EdtEvent): string {
  const index = event.overlapIndex ?? 0;
  const count = Math.max(event.overlapCount ?? 1, 1);
  const percent = (100 / count) * index;
  return `calc(${percent}% + 2px)`;
}

export function getEventWidth(event: EdtEvent): string {
  const count = Math.max(event.overlapCount ?? 1, 1);
  const percent = 100 / count;
  return `calc(${percent}% - 4px)`;
}
