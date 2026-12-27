export type Role = 'ADMIN' | 'ENSEIGNANT' | 'ETUDIANT';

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
