export const ROLES = ['ADMIN', 'ENSEIGNANT', 'ETUDIANT'] as const;
export type Role = (typeof ROLES)[number];

// LoginDTO
export interface Login {
  username: string;
  password: string;
}

// TokenDTO
export interface Session {
  token: string;
  username: string;
  role: Role;
}
