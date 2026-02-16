export interface EdtEvent {
  id: number;
  icsUid: string;
  summary: string;
  startAt: string;
  endAt: string;
  locations: string[];
  teachers: string[];
  studentGroups: string[];
  overlapIndex?: number;
  overlapCount?: number;
}
