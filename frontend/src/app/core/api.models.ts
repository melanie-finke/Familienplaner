// Types of the server's REST interface. They mirror the Java records; business rules stay in the server.

export type MemberRole = 'PARENT' | 'CHILD';

export interface MemberView {
  id: number;
  displayName: string;
  role: MemberRole;
  color: string;
  colorLabel: string;
  colorHex: string;
  symbol: string;
  symbolLabel: string;
  symbolEmoji: string;
  hasPhoto: boolean;
}

export interface MemberDetails {
  member: MemberView;
  version: number;
  username: string | null;
  self: boolean;
}

export interface SessionInfo {
  member: MemberView;
  username: string;
  mustChangeCredentials: boolean;
}

export interface ColorOption {
  key: string;
  label: string;
  hex: string;
}

export interface SymbolOption {
  key: string;
  label: string;
  emoji: string;
}

export interface Options {
  colors: ColorOption[];
  symbols: SymbolOption[];
}

export interface SetupRequest {
  displayName: string;
  username: string;
  password: string;
  pin: string;
  color: string;
  symbol: string;
}

export interface MemberRequest {
  version?: number;
  displayName: string;
  role: MemberRole;
  color: string;
  symbol: string;
  username?: string | null;
  startPassword?: string | null;
}

export interface ChangeCredentialsRequest {
  currentPassword: string;
  newPassword?: string;
  newPin?: string;
}

/** Error body of the server: a stable code and a German message for the user. */
export interface ApiError {
  code: string;
  message: string;
}
