# Plan: Gestion des stages et du suivi des étudiants

Approved plan. References: `Mini-projet-Spring-Boot.pdf` (requirements) and the six ateliers (architecture and style).

## 1. Requirements checklist

**Administrateur**
- [x] A1. Manage students and teachers
- [x] A2. Manage host companies
- [x] A3. Assign a teacher to a student
- [x] A4. View internships and statistics

**Enseignant**
- [x] E1. View assigned students
- [x] E2. Manage follow-up meetings
- [x] E3. Add observations and recommendations
- [x] E4. Validate progress steps

**Étudiant**
- [x] S1. View their internship
- [x] S2. Declare progress
- [x] S3. Submit deliverable information or links
- [x] S4. View the teacher's observations

**Technical**
- [x] T1. Spring Boot, Spring MVC, Spring Data JPA, Thymeleaf (SSR)
- [x] T2. REST API with DTOs
- [x] T3. CSR interface (Angular)
- [x] T4. Layers and coherent packages
- [x] T5. Validation and error handling
- [x] T6. Persistence tests
- [x] T7. Docker and Docker Compose

**Deliverables**
- [ ] D1. GitHub work with branches. Partly done: only step 15 uses a Pull Request, and Ala works alone instead of a team of three
- [ ] D2. Report (15–20 pages) with commented UML diagrams. Partly done: the [diagrams](uml/README.md) and the [outline](RAPPORT-PLAN.md) exist, the report is still to write
- [ ] D3. Source code
- [ ] D4. Video. The plan is in the [outline](RAPPORT-PLAN.md#3-plan-de-la-vidéo), the recording is still to do

## 2. Decisions

| Subject | Decision |
|---|---|
| Internships | Created by the admin, one per student |
| Steps | Four, created with each internship: Démarrage, Analyse, Réalisation, Rapport |
| Step validation | By the teacher, only when the step is at 100% |
| Meetings | Not visible to students |
| Statistics | Total, in progress, finished, number per company, number of students per teacher |
| Interfaces | All three spaces twice: Thymeleaf (SSR), then Angular (CSR) |
| Passwords | `BCryptPasswordEncoder` |
| CSRF | Disabled as in atelier 6; limit mentioned in the report |
| Style | Bootstrap 5.3.3 in both interfaces |
| Database | MySQL in Docker |

Versions: Java 17, Spring Boot 3.5.5, jjwt 0.11.5, Angular 22, Bootstrap 5.3.3.

Where the ateliers differ:

| Subject | Difference | Choice |
|---|---|---|
| Spring Boot | 3.1.3, 3.1.5, 3.5.5 | 3.5.5, the newest one taught |
| MySQL driver | `mysql-connector-java` 5.1.6 or `mysql-connector-j` | `mysql-connector-j` |
| Data access | `EntityManager` or Spring Data | Spring Data, required by the brief |
| Business layer | Only in atelier 2 | Service layer: interface + implementation, as in atelier 2 |
| REST delete | `GET /delete/{id}` or `DELETE` with a body | `DELETE /{id}` |

## 3. Architecture

```text
mini-projet/
├─ docker-compose.yml, .env.example, README.md, CLAUDE.md
├─ docs/                       PLAN.md, API.md, RAPPORT-PLAN.md, uml/
├─ demo/                       donnees-demo.ps1: demo data, outside the application
├─ backend/
│  ├─ pom.xml, Dockerfile
│  └─ src/main/
│     ├─ java/spring/stages/
│     │  ├─ GestionStagesApplication, WebMVCConfig
│     │  ├─ DonneesInitiales   roles and first admin account
│     │  ├─ security/          SecurityConfig, JwtUtil, JwtTokenFilter, ErreurJson
│     │  ├─ model/             entities
│     │  ├─ repository/        EtudiantRepository, StageRepository...
│     │  ├─ service/           IStageService, StageServiceImpl...
│     │  ├─ exception/         IntrouvableException, AccesInterditException,
│     │  │                     RegleMetierException
│     │  ├─ dto/               used only by the REST controllers
│     │  ├─ controller/        EtudiantController... (Thymeleaf), ErreurAdvice
│     │  └─ rest/              EtudiantRESTController... (JSON)
│     └─ resources/            templates/, static/css/, application.properties
└─ frontend/
   ├─ Dockerfile, nginx.conf
   └─ src/app/
      ├─ app.routes.ts, app.config.ts
      ├─ config.ts             address of the API
      ├─ models/               TypeScript interfaces matching the DTOs
      ├─ services/             auth, admin, enseignant, etudiant
      ├─ security/             auth.interceptor.ts, auth.guard.ts
      └─ pages/                login/, admin/, enseignant/, etudiant/, erreur/
```

One shared service layer:

```text
Thymeleaf ← Controller ─────────┐
                                ├→ Service → Repository → MySQL
Angular ← RESTController + DTO ─┘
```

| Layer | Its only role | Calls |
|---|---|---|
| `controller` | Receive the request, choose the view | `service` |
| `rest` | Receive the request, convert entity ↔ DTO | `service` |
| `service` | Business rules, access rules, transactions | `repository` |
| `repository` | Database access | MySQL |
| `model` | Entities, passed between layers | – |
| `dto` | JSON shape of the API | – |

Services receive and return entities, never DTOs. Controllers contain no business rule.

**Entities**
- `Personne` (`@MappedSuperclass`: nom, prenom, email) is the parent of `Etudiant` and `Enseignant`
- `Etudiant` N–1 `Enseignant`
- `Stage` 1–1 `Etudiant`, `Stage` N–1 `Entreprise`
- `Stage` 1–N `Etape`, `Reunion`, `Observation`, `Livrable`
- `Etudiant` and `Enseignant` 1–1 `User`; `User` N–N `Role` (ADMIN, ENSEIGNANT, ETUDIANT)

A stage's teacher is always `stage.etudiant.enseignant`.

**Docker containers**

| Container | Content | Port |
|---|---|---|
| `db` | MySQL, with a volume | 3306 |
| `backend` | Spring Boot: Thymeleaf pages and API | 8080 |
| `frontend` | Angular files served by nginx | 4200 |

nginx returns `index.html` for unknown paths, so refreshing an Angular page such as `/admin/etudiants` does not give a 404.

## 4. REST API

Final list with the roles and status codes: [API.md](API.md).

**Public**

| Method and URL | Receives → returns |
|---|---|
| `POST /api/auth/login` | `LoginDTO` → `TokenDTO` |

**ADMIN: `/api/admin`**

| Method and URL | DTO |
|---|---|
| `GET, POST /etudiants` and `GET, PUT, DELETE /etudiants/{id}` | `EtudiantDTO` |
| `GET, POST /enseignants` and `GET, PUT, DELETE /enseignants/{id}` | `EnseignantDTO` |
| `GET, POST /entreprises` and `GET, PUT, DELETE /entreprises/{id}` | `EntrepriseDTO` |
| `PUT /etudiants/{id}/enseignant` | `AffectationDTO` → `EtudiantDTO` |
| `GET, POST /stages` and `GET, PUT, DELETE /stages/{id}` | `StageDTO` |
| `GET /etudiants/sans-stage`, `GET /enseignants/tous`, `GET /entreprises/tous` | Full lists for the `<select>` in Angular |
| `GET /statistiques` | `StatistiquesDTO` |

`GET /etudiants`, `/enseignants`, `/entreprises` and `/stages` accept `page` and `motCle`, and return a `PageDTO`.
Status codes: 200 read and edit, 201 add, 204 delete, 400 invalid data or refused rule, 401 no valid token, 403 wrong role, 404 not found.

**ENSEIGNANT: `/api/enseignant`**

| Method and URL | DTO |
|---|---|
| `GET /etudiants` | `EtudiantDTO` list |
| `GET /stages/{id}` | `StageDTO` |
| `GET /stages/{id}/etapes` and `/livrables` | `EtapeDTO`, `LivrableDTO` lists |
| `PUT /etapes/{id}/validation` | → `EtapeDTO` |
| `GET, POST /stages/{id}/reunions` | `ReunionDTO` |
| `PUT, DELETE /reunions/{id}` | `ReunionDTO` |
| `GET, POST /stages/{id}/observations` | `ObservationDTO` |

**ETUDIANT: `/api/etudiant`**

| Method and URL | DTO |
|---|---|
| `GET /stage` | `StageDTO`, or 404 if the student has no internship yet |
| `GET /stage/etapes` | `EtapeDTO` list |
| `PUT /etapes/{id}` | `EtapeDTO` (pourcentage, commentaire) |
| `GET, POST /stage/livrables` | `LivrableDTO` |
| `GET /stage/observations` | `ObservationDTO` list |

**DTO fields**

| DTO | Fields |
|---|---|
| `LoginDTO` | username, password |
| `TokenDTO` | token, username, role |
| `ErreurDTO` | status, message, erreurs (list of `ErreurChampDTO`) |
| `ErreurChampDTO` | champ, message |
| `PageDTO` | content, page, totalPages |
| `LigneStatistiqueDTO` | nom, nombre |
| `EtudiantDTO` | id, nom, prenom, email, username, password, enseignantId, enseignantNom, stageId |
| `EnseignantDTO` | id, nom, prenom, email, username, password |
| `EntrepriseDTO` | id, nom, adresse, email, telephone |
| `AffectationDTO` | enseignantId |
| `StageDTO` | id, sujet, dateDebut, dateFin, etudiantId, etudiantNom, entrepriseId, entrepriseNom, enseignantNom, termine |
| `EtapeDTO` | id, libelle, pourcentage, commentaire, validee |
| `ReunionDTO` | id, date, sujet, compteRendu |
| `ObservationDTO` | id, date, contenu, recommandation |
| `LivrableDTO` | id, titre, description, lien, dateDepot |
| `StatistiquesDTO` | total, enCours, termines, parEntreprise, parEnseignant |

`password` is accepted when creating or changing an account, but never returned.

## 5. Security

Two configurations in `SecurityConfig`. Spring uses the first one that matches the URL.

| | API | Thymeleaf |
|---|---|---|
| URLs | `/api/**`, checked first | Everything else |
| Login | `POST /api/auth/login` | Form on `/login` |
| Proof of identity | JWT sent with every request | Session cookie |
| Server memory | None (stateless) | Session (stateful) |
| Not logged in | 401 | Redirect to `/login` |

- Both use the same `users` table, roles and `BCryptPasswordEncoder`. Every controller method for one role is protected by `@Secured`, on the class or on the method.
- CORS allows only `http://localhost:4200`, and only on `/api/**`.
- Limits for the report: CSRF is disabled (this affects the Thymeleaf part, where the browser sends the cookie automatically); the JWT is kept in `sessionStorage`, readable by a malicious script; a token stays valid for up to 1 hour even if the account is disabled or deleted.

**JWT code reused from the teacher's repositories** (reference only, never run)

| File | Reused | Changed |
|---|---|---|
| `JwtUtil` | Create and read the token | Secret from configuration, 1 hour validity |
| `JwtTokenFilter` | Read `Authorization: Bearer ...` | Invalid token gives 401; no token in logs; not a `@Component` |
| `SecurityConfig` | Stateless mode, BCrypt, filter position | Users from the database |
| `AuthController` | The login URL | Calls a service instead of hard-coded passwords |
| `ApiClient.php`, `auth.php`, `logout.php` | Token handling on the client | Angular interceptor, `AuthService`, route guard |

**Secrets**: the JWT secret, MySQL password and first admin password come from environment variables, read from `.env`. `.env` is in `.gitignore`; only `.env.example`, with fake values, is committed.

## 6. Business and access rules (service layer)

The role says what a user can do; the service checks whose data it is. Controllers pass `principal.getName()` to the service.

- **Student**: never sends a stage id; the stage is found from the username. A step must belong to that stage.
- **Teacher**: `stage.etudiant.enseignant` must be the logged-in teacher, including for steps and meetings.
- **Admin**: no ownership limit.

Other rules:
- A student has at most one stage; creating it creates the four steps.
- A step can be validated only at 100%. A validated step can no longer be changed.
- A stage is finished when its four steps are validated.
- A company or student with a stage, or a teacher with students, cannot be deleted.
- Deleting a student or teacher also deletes their `User`.
- Deleting a stage also deletes its étapes, réunions, observations and livrables. Both interfaces ask for confirmation.
- When editing a student or teacher, an empty password keeps the old one.
- An email belongs to only one person, student or teacher.
- The role is set by the service when the account is created. No form can change it.

## 7. Errors and validation

| Problem | Thymeleaf | REST (always JSON) |
|---|---|---|
| Invalid form or DTO (`@Valid`) | Messages in the form | 400 with a list of field errors |
| `RegleMetierException` | Message in the form or at the top of the page | 400 with the message |
| Not logged in | Redirect to `/login` | 401 |
| `AccesInterditException` or wrong role | Error page | 403 |
| `IntrouvableException` or unknown URL | Error page | 404 |
| Wrong method (`GET` instead of `POST`...) | Error page | 405 |
| Body not declared as JSON | - | 415 |

- `ErreurAdvice` applies only to the package `controller` (Thymeleaf). `ErreurRESTAdvice` applies only to the package `rest`.
- For an unknown `/api` URL or a wrong method, no controller is found: `ErreurURLAdvice` looks at the URL.
- Errors outside the controllers, such as an unknown URL, use the same pages: Spring Boot finds them in `templates/error/`.
- An API error never returns an HTML page. This includes 401 and 403 errors raised by Spring Security, and unknown `/api/**` URLs.
- Angular shows the field errors in the form.

## 8. Two request examples

**Thymeleaf: a teacher validates step 5**
1. The form sends `POST /enseignant/etapes/valider` with `id=5` and the session cookie.
2. Spring Security finds the session and checks the ENSEIGNANT role.
3. `EtapeController` calls `etapeService.valider(5, username)`.
4. `EtapeServiceImpl` checks that this is the teacher's student and that the step is at 100%, then validates it.
5. `EtapeRepository` saves it in MySQL.
6. The controller redirects to the stage page, and Thymeleaf builds the HTML.

**Angular: a student declares progress on step 5**
1. The page calls `etudiantService.declarerAvancement(...)`.
2. The interceptor adds the token to `PUT /api/etudiant/etapes/5`.
3. `JwtTokenFilter` checks the token, then Spring checks the ETUDIANT role.
4. `EtapeRESTController` calls `etapeService.declarerAvancement(5, pourcentage, commentaire, username)`.
5. `EtapeServiceImpl` checks the owner and that the step is not validated; the repository saves.
6. The controller returns an `EtapeDTO` as JSON, and Angular opens the internship page, which reads the data again.

## 9. Build steps

One branch per step, merged into `main` with `git merge --no-ff`. Only step 15 uses a Pull Request, merged by Ala on GitHub.

| # | Step | Branch |
|---|---|---|
| | **Backend and Thymeleaf** | |
| 1 | Project, MySQL container, Git | `feature/squelette` |
| 2 | Entities, repositories, persistence tests | `feature/persistance` |
| 3 | Services, access rules, tests | `feature/services` |
| 4 | Session login, BCrypt, layout, home page | `feature/ssr-login` |
| 5 | Admin pages | `feature/ssr-admin` |
| 6 | Teacher and student pages | `feature/ssr-suivi` |
| 7 | Error pages, full Thymeleaf test | `feature/ssr-erreurs` |
| | **REST and JWT** | |
| 8 | JWT login, second security configuration, CORS | `feature/jwt` |
| 9 | DTOs and admin API | `feature/rest-admin` |
| 10 | Teacher and student API, JSON errors, tests | `feature/rest-suivi` |
| | **Angular** | |
| 11 | Project, login, interceptor, guard, menu | `feature/ng-login` |
| 12 | Admin space | `feature/ng-admin` |
| 13 | Teacher and student spaces | `feature/ng-suivi` |
| | **Docker and end** | |
| 14 | Two Dockerfiles, full Compose, nginx refresh | `feature/docker` |
| 15 | Checklist and run instructions | `feature/verification` |
| 16 | UML diagrams and report outline | `docs/rapport` |

**After each step**: compile, test, fix, explain each file, commit and merge, ask three questions a teacher could ask, then wait for "next".

**Git**, for every step:
1. Create the branch from `main`.
2. Show `git status` and check that `.env` is not in the list, then commit.
3. Merge into `main` with `git merge --no-ff`, which keeps the branch visible in the history.
4. Push `main` and the branch, after asking.

Commits use Ala's own Git name and email. Never force push.

**Step 16**: package, class (per layer), deployment and sequence diagrams, each with a comment. The report outline contains an empty "Who did what" section, for the team to fill in truthfully.

## 10. Libraries not in the ateliers' own code

| Library | Why |
|---|---|
| `jjwt-api`, `jjwt-impl`, `jjwt-jackson` 0.11.5 | Create and check JWTs; same version as the teacher's repository |
| Angular 22 | Separate CSR application |
| `bootstrap` 5.3.3 (npm) | Style in Angular |
| Docker images: MySQL, Java 17, Node, nginx | Run the three containers |

Any other library must be approved first.
