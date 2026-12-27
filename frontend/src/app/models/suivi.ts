import { Etudiant, Stage } from './admin';

// The dates are texts like "2027-02-01", as in models/admin.ts

// EtapeDTO
export interface Etape {
  id: number;
  libelle: string;
  pourcentage: number;
  commentaire: string | null;
  validee: boolean;
}

// LivrableDTO
export interface Livrable {
  id: number;
  titre: string;
  description: string | null;
  lien: string | null;
  dateDepot: string;
}

// ReunionDTO
export interface Reunion {
  id: number;
  date: string;
  sujet: string;
  compteRendu: string | null;
}

// ObservationDTO
export interface Observation {
  id: number;
  date: string;
  contenu: string;
  recommandation: string | null;
}

// What the forms send. The API adds the rest: the id, the date of the day, the validation.
export type EtapeSaisie = Pick<Etape, 'commentaire'> & { pourcentage: number | null };
export type LivrableSaisie = Pick<Livrable, 'titre' | 'description' | 'lien'>;
export type ReunionSaisie = Omit<Reunion, 'id'>;
export type ObservationSaisie = Pick<Observation, 'contenu' | 'recommandation'>;

// One line of the page "Mes étudiants"
export interface EtudiantAvecStage {
  etudiant: Etudiant;
  stage: Stage | null;
}
