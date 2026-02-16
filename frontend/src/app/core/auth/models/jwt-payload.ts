export interface JwtPayload {
  sub?: string;
  role?: string[] | string;
  exp?: number;
}
