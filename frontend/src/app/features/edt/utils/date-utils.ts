export function getWeekStart(date: Date): Date {
  const base = new Date(date);
  const day = base.getDay();
  const diff = day === 0 ? -6 : 1 - day;
  base.setDate(base.getDate() + diff);
  base.setHours(0, 0, 0, 0);
  return base;
}

export function formatWeekStart(date: Date): string {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
}

export function getParisDateParts(isoDate: string): {
  dayOfWeek: number;
  hour: number;
  minute: number;
} {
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
  const dayOfWeek = mapFrenchWeekday(dayPart);
  return { dayOfWeek, hour, minute };
}

export function mapFrenchWeekday(value: string): number {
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
