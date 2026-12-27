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

// StageDTO. A date is the text "2027-02-01": never a Date object, so no time zone can move it.
export interface Stage {
  id: number;
  sujet: string;
  dateDebut: string;
  dateFin: string;
  etudiantId: number;
  etudiantNom: string;
  entrepriseId: number;
  entrepriseNom: string;
  enseignantNom: string | null;
  termine: boolean;
}

// What the internship form sends
export interface StageSaisie {
  sujet: string;
  dateDebut: string;
  dateFin: string;
  etudiantId: number | null;
  entrepriseId: number | null;
}

// LigneStatistiqueDTO
export interface LigneStatistique {
  nom: string;
  nombre: number;
}

// StatistiquesDTO
export interface Statistiques {
  total: number;
  enCours: number;
  termines: number;
  parEntreprise: LigneStatistique[];
  parEnseignant: LigneStatistique[];
}
