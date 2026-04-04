export interface JwtPayload {
  sub?: string;
  userId?: number;
  personId?: number;
  role?: string[] | string;
  exp?: number;
  teacherId?: number;
  groupCode?: string;
}
