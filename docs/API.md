# API REST

Base address: `http://localhost:8080`. Everything is JSON.

- Every request except the login needs the header `Authorization: Bearer <token>`.
- The role is checked before the data. The teacher and the student are always found with the token, never with the URL or the JSON.
- `id` and the fields marked *read only* are ignored if they are sent.

## All the endpoints

The last column does not repeat two codes that are possible everywhere except the login: **401** (no valid token) and **403** (wrong role).

| Method | URL | Role | Receives → returns | Status codes |
|---|---|---|---|---|
| POST | `/api/auth/login` | Everyone | `LoginDTO` → `TokenDTO` | 200, 400, 401 |
| GET | `/api/admin/etudiants?page=0&motCle=` | ADMIN | → `PageDTO` of `EtudiantDTO` | 200, 400 |
| GET | `/api/admin/etudiants/sans-stage` | ADMIN | → list of `EtudiantDTO` | 200 |
| GET | `/api/admin/etudiants/{id}` | ADMIN | → `EtudiantDTO` | 200, 400, 404 |
| POST | `/api/admin/etudiants` | ADMIN | `EtudiantDTO` → `EtudiantDTO` | 201, 400 |
| PUT | `/api/admin/etudiants/{id}` | ADMIN | `EtudiantDTO` → `EtudiantDTO` | 200, 400, 404 |
| DELETE | `/api/admin/etudiants/{id}` | ADMIN | nothing | 204, 400, 404 |
| PUT | `/api/admin/etudiants/{id}/enseignant` | ADMIN | `AffectationDTO` → `EtudiantDTO` | 200, 400, 404 |
| GET | `/api/admin/enseignants?page=0&motCle=` | ADMIN | → `PageDTO` of `EnseignantDTO` | 200, 400 |
| GET | `/api/admin/enseignants/tous` | ADMIN | → list of `EnseignantDTO` | 200 |
| GET | `/api/admin/enseignants/{id}` | ADMIN | → `EnseignantDTO` | 200, 400, 404 |
| POST | `/api/admin/enseignants` | ADMIN | `EnseignantDTO` → `EnseignantDTO` | 201, 400 |
| PUT | `/api/admin/enseignants/{id}` | ADMIN | `EnseignantDTO` → `EnseignantDTO` | 200, 400, 404 |
| DELETE | `/api/admin/enseignants/{id}` | ADMIN | nothing | 204, 400, 404 |
| GET | `/api/admin/entreprises?page=0&motCle=` | ADMIN | → `PageDTO` of `EntrepriseDTO` | 200, 400 |
| GET | `/api/admin/entreprises/tous` | ADMIN | → list of `EntrepriseDTO` | 200 |
| GET | `/api/admin/entreprises/{id}` | ADMIN | → `EntrepriseDTO` | 200, 400, 404 |
| POST | `/api/admin/entreprises` | ADMIN | `EntrepriseDTO` → `EntrepriseDTO` | 201, 400 |
| PUT | `/api/admin/entreprises/{id}` | ADMIN | `EntrepriseDTO` → `EntrepriseDTO` | 200, 400, 404 |
| DELETE | `/api/admin/entreprises/{id}` | ADMIN | nothing | 204, 400, 404 |
| GET | `/api/admin/stages?page=0&motCle=` | ADMIN | → `PageDTO` of `StageDTO` | 200, 400 |
| GET | `/api/admin/stages/{id}` | ADMIN | → `StageDTO` | 200, 400, 404 |
| POST | `/api/admin/stages` | ADMIN | `StageDTO` → `StageDTO` | 201, 400, 404 |
| PUT | `/api/admin/stages/{id}` | ADMIN | `StageDTO` → `StageDTO` | 200, 400, 404 |
| DELETE | `/api/admin/stages/{id}` | ADMIN | nothing | 204, 400, 404 |
| GET | `/api/admin/statistiques` | ADMIN | → `StatistiquesDTO` | 200 |
| GET | `/api/enseignant/etudiants` | ENSEIGNANT | → list of `EtudiantDTO` | 200 |
| GET | `/api/enseignant/stages/{id}` | ENSEIGNANT | → `StageDTO` | 200, 400, 404 |
| GET | `/api/enseignant/stages/{stageId}/etapes` | ENSEIGNANT | → list of `EtapeDTO` | 200, 400, 404 |
| PUT | `/api/enseignant/etapes/{id}/validation` | ENSEIGNANT | nothing → `EtapeDTO` | 200, 400, 404 |
| GET | `/api/enseignant/stages/{stageId}/livrables` | ENSEIGNANT | → list of `LivrableDTO` | 200, 400, 404 |
| GET | `/api/enseignant/stages/{stageId}/reunions` | ENSEIGNANT | → list of `ReunionDTO` | 200, 400, 404 |
| POST | `/api/enseignant/stages/{stageId}/reunions` | ENSEIGNANT | `ReunionDTO` → `ReunionDTO` | 201, 400, 404 |
| PUT | `/api/enseignant/reunions/{id}` | ENSEIGNANT | `ReunionDTO` → `ReunionDTO` | 200, 400, 404 |
| DELETE | `/api/enseignant/reunions/{id}` | ENSEIGNANT | nothing | 204, 400, 404 |
| GET | `/api/enseignant/stages/{stageId}/observations` | ENSEIGNANT | → list of `ObservationDTO` | 200, 400, 404 |
| POST | `/api/enseignant/stages/{stageId}/observations` | ENSEIGNANT | `ObservationDTO` → `ObservationDTO` | 201, 400, 404 |
| GET | `/api/etudiant/stage` | ETUDIANT | → `StageDTO` | 200, 404 |
| GET | `/api/etudiant/stage/etapes` | ETUDIANT | → list of `EtapeDTO` | 200, 404 |
| PUT | `/api/etudiant/etapes/{id}` | ETUDIANT | `EtapeDTO` → `EtapeDTO` | 200, 400, 404 |
| GET | `/api/etudiant/stage/livrables` | ETUDIANT | → list of `LivrableDTO` | 200, 404 |
| POST | `/api/etudiant/stage/livrables` | ETUDIANT | `LivrableDTO` → `LivrableDTO` | 201, 400, 404 |
| GET | `/api/etudiant/stage/observations` | ETUDIANT | → list of `ObservationDTO` | 200, 404 |

A teacher also gets **403** for the internship, step or meeting of another teacher's student. A student gets **403** for the step of another student.

**Student without an internship:** `GET /api/etudiant/stage` returns **404** with the message "Vous n'avez pas encore de stage".

## Errors

Always the same format. `erreurs` is empty when no field is concerned.

```json
{"status": 400, "message": "Données invalides", "erreurs": [{"champ": "nom", "message": "ne doit pas être vide"}]}
```

| Code | Meaning |
|---|---|
| 400 | Invalid data, malformed JSON, or a rule refused by a service |
| 401 | No token, bad or expired token, or wrong login |
| 403 | Wrong role, or data of someone else |
| 404 | Not found, or unknown URL |
| 405 | This URL exists, but not with this method |
| 406 | The client does not accept JSON |
| 415 | The body is not declared as JSON |
| 500 | Unexpected error: the details are only in the server log |

## DTO fields

Dates are written `yyyy-MM-dd`. A star means required.

| DTO | Fields to send | Read only |
|---|---|---|
| `LoginDTO` | username\*, password\* | |
| `TokenDTO` | | token, username, role |
| `EtudiantDTO` | nom\*, prenom\*, email\*, username and password (required to add) | id, enseignantId, enseignantNom, stageId |
| `EnseignantDTO` | nom\*, prenom\*, email\*, username and password (required to add) | id |
| `EntrepriseDTO` | nom\*, adresse, email, telephone | id |
| `AffectationDTO` | enseignantId\* | |
| `StageDTO` | sujet\*, dateDebut\*, dateFin\*, entrepriseId\*, etudiantId (required to add) | id, etudiantNom, entrepriseNom, enseignantNom, termine |
| `EtapeDTO` | pourcentage\* (0 to 100), commentaire | id, libelle, validee |
| `ReunionDTO` | date\*, sujet\*, compteRendu | id |
| `ObservationDTO` | contenu\*, recommandation | id, date |
| `LivrableDTO` | titre\*, description, lien (`http://` or `https://`) | id, dateDepot |
| `StatistiquesDTO` | | total, enCours, termines, parEntreprise, parEnseignant (lists of `nom`, `nombre`) |
| `PageDTO` | | content, page (starts at 0), totalPages |

- `password` is never returned. When editing, an empty password keeps the old one.
- `username` never changes after the account is created. The student of an internship never changes either.
