// PageDTO: one page of a list
export interface Page<T> {
  content: T[];
  page: number;
  totalPages: number;
}

// EnseignantDTO
export interface Enseignant {
  id: number;
  nom: string;
  prenom: string;
  email: string;
  username: string;
}

// EtudiantDTO
export interface Etudiant extends Enseignant {
  enseignantId: number | null;
  enseignantNom: string | null;
  stageId: number | null;
}

// EntrepriseDTO
export interface Entreprise {
  id: number;
  nom: string;
  adresse: string | null;
  email: string | null;
  telephone: string | null;
}

// What the student and teacher forms send
export interface PersonneSaisie {
  nom: string;
  prenom: string;
  email: string;
  username: string;
  password: string;
}

// What the company form sends
export type EntrepriseSaisie = Omit<Entreprise, 'id'>;
