# Plan du rapport, captures et vidéo

Ce document est un guide. Le rapport complet reste à écrire.

- [1. Plan du rapport](#1-plan-du-rapport)
- [2. Captures à prendre](#2-captures-à-prendre)
- [3. Plan de la vidéo](#3-plan-de-la-vidéo)

## 1. Plan du rapport

Le sujet demande 15 à 20 pages, sans les annexes. Ce plan donne **19 pages**, sans compter la page de garde et le sommaire.

| Partie | Pages |
|---|---|
| 1. Introduction et cahier des charges | 1,5 |
| 2. Architecture logicielle | 3 |
| 3. Conception UML | 6,5 |
| 4. Réalisation technique | 4 |
| 5. Collaboration et intégration | 1 |
| 6. Tests et déploiement | 2 |
| Conclusion et limites | 1 |
| **Total** | **19** |

Les codes C1 à C14 sont les [captures](#2-captures-à-prendre). Les commentaires des diagrammes sont dans [uml/README.md](uml/README.md) : les réécrire avec vos mots.

### Partie 1. Introduction et cahier des charges (1,5 page)

**1.1 Contexte et objectifs (0,5 page)**
- Le problème : suivre les stages de plusieurs étudiants au même endroit.
- L'objectif : une application pour gérer les stages et suivre leur avancement.
- L'objectif technique : comparer le rendu côté serveur (SSR) et côté client (CSR) avec le même backend.

À insérer : rien.

**1.2 Acteurs et exigences (1 page)**
- Administrateur : étudiants, enseignants, entreprises, affectation, stages, statistiques.
- Enseignant : ses étudiants, réunions, observations, validation des étapes.
- Étudiant : son stage, son avancement, ses livrables, les observations reçues.
- Exigences non fonctionnelles : sécurité, validation, messages d'erreur clairs, tests, installation avec Docker.
- Nos décisions quand le sujet ne précise pas : un stage par étudiant, quatre étapes créées avec le stage, validation seulement à 100 %.

À insérer : un tableau « acteur / fonctions ».

### Partie 2. Architecture logicielle (3 pages)

**2.1 Style et découpage logique (1 page)**
- Architecture en couches : contrôleur, service, repository.
- Chaque couche appelle seulement la suivante.
- Les règles métier et les règles d'accès sont dans les services.
- Les contrôleurs Thymeleaf et REST partagent les mêmes services.

À insérer : le petit schéma « One shared service layer » de [PLAN.md](PLAN.md), traduit en français.

**2.2 Découpage physique (0,5 page)**
- Trois conteneurs : `frontend`, `backend`, `db`.
- Angular s'exécute dans le navigateur, pas dans le conteneur nginx.
- Le navigateur appelle directement l'API, d'où la configuration CORS.

À insérer : un renvoi vers le diagramme 6.

**2.3 Justification des choix (0,5 page)**

| Choix | Raison |
|---|---|
| Un seul backend, pas de microservices | Projet petit, plus simple à tester et à installer |
| Interface et implémentation pour chaque service | Style de l'atelier 2, le contrôleur ne dépend pas de la classe |
| DTO seulement dans l'API | Contrôler le JSON et ne jamais envoyer un mot de passe |
| Session pour Thymeleaf, JWT pour l'API | Chaque interface utilise le mécanisme qui lui convient |
| BCrypt | Un mot de passe n'est jamais enregistré en clair |
| MySQL dans Docker | Même version pour tout le monde |

À insérer : ce tableau, avec vos explications.

**2.4 Thymeleaf comparé à Angular (1 page)**
- Expliquer la même fonction dans les deux interfaces, par exemple « déclarer l'avancement ».
- Montrer ce qui est commun : services, règles, base de données.
- Dire quand choisir l'un ou l'autre.
- Donner votre avis personnel après avoir utilisé les deux.

| | Thymeleaf (SSR) | Angular (CSR) |
|---|---|---|
| Où le HTML est créé | Sur le serveur | Dans le navigateur |
| Ce que le serveur envoie | Une page complète | Des fichiers une fois, puis du JSON |
| Connexion | Session et cookie | Jeton JWT dans chaque demande |
| Après une action | Redirection et nouvelle page | Changement d'écran sans recharger la page |
| Erreurs | Pages 400, 403, 404, 500 | JSON, puis message affiché par Angular |
| Points forts | Un seul projet, moins de code | Navigation fluide, API réutilisable par un autre client |
| Points faibles | Une page entière à chaque action | Deux projets, CORS, vérifications écrites deux fois |

À insérer : ce tableau, captures C6 et C7 côte à côte.

### Partie 3. Conception UML (6,5 pages)

Pour chaque diagramme, le sujet demande deux choses : ce qu'il représente et pourquoi ce choix.

**3.1 Paquetages (0,75 page)**
- Le rôle de chaque paquetage.
- Le sens des flèches : aucune ne remonte d'un service vers un contrôleur.
- `dto` est utilisé par l'API et par l'erreur JSON de la sécurité, jamais par les services.

À insérer : diagramme 1.

**3.2 Classes du model (1 page)**
- `Personne`, classe mère sans table.
- `User` séparé, car l'administrateur n'est pas une `Personne`.
- La composition entre `Stage` et ses quatre listes.
- L'enseignant du stage est celui de l'étudiant.

À insérer : diagramme 2, sur 14 cm de large.

**3.3 Classes des autres couches (1,25 page)**
- Repository : une interface par entité.
- Service : interface et implémentation, `username` pour les règles d'accès.
- Contrôleurs : une famille pour les pages, une famille pour l'API.
- DTO : `depuis()` et `versEntite()`.

À insérer : diagramme 4b. Les diagrammes 3, 4a, 5a, 5b, 5c et 5d vont en annexe, avec un renvoi dans le texte.

**3.4 Déploiement (0,75 page)**
- Le rôle de chaque conteneur.
- Les ports et les protocoles.
- Le volume qui garde les données.

À insérer : diagramme 6, sur 12 cm de large.

**3.5 Séquence SSR : valider une étape (1,25 page)**
- Le chemin du clic jusqu'à la page HTML.
- Les trois vérifications du service.
- La redirection après l'enregistrement.

À insérer : diagramme 7, sur 15 cm de large.

**3.6 Séquence CSR : déclarer l'avancement (1,5 page)**
- Le rôle de l'intercepteur et du filtre JWT.
- Les deux cas : jeton refusé, jeton valide.
- La double vérification, dans Angular puis sur le serveur.
- La comparaison avec le diagramme 7.

À insérer : diagramme 8, sur 17 cm de large.

### Partie 4. Réalisation technique (4 pages)

Garder des extraits de code courts, 10 à 15 lignes au maximum.

**4.1 Technologies (0,5 page)**
- Java 17, Spring Boot 3.5.5, MySQL 8.4, Angular 22, Bootstrap 5.3.3.
- Le rôle de chaque technologie, en une phrase.
- Les versions choisies quand les ateliers étaient différents.

À insérer : un tableau « technologie / version / rôle ».

**4.2 Endpoints REST (1 page)**
- 43 endpoints, séparés par rôle : `/api/admin`, `/api/enseignant`, `/api/etudiant`.
- Le sens de GET, POST, PUT et DELETE.
- Les codes 200, 201, 204, 400, 401, 403 et 404.
- Les listes de l'administrateur sont paginées.

À insérer : 8 à 10 lignes de [API.md](API.md), le tableau complet en annexe. Code : `declarerAvancement` dans [EtapeRESTController](../backend/src/main/java/spring/stages/rest/EtapeRESTController.java).

**4.3 Persistance (0,75 page)**
- Les relations JPA et la suppression en cascade.
- Une requête écrite avec le nom de la méthode, une autre avec `@Query`.
- `@Transactional` : si une opération échoue, rien n'est enregistré.

À insérer : code de `trouverSansStage` dans [EtudiantRepository](../backend/src/main/java/spring/stages/repository/EtudiantRepository.java).

**4.4 Validation et erreurs (1 page)**
- `@Valid` vérifie les champs, le service vérifie les règles métier.
- Trois exceptions : `IntrouvableException`, `AccesInterditException`, `RegleMetierException`.
- Une erreur de page affiche du HTML, une erreur de l'API est en JSON.
- Le détail d'une erreur 500 va dans le journal, jamais à l'écran.

À insérer : code de `valider` dans [EtapeServiceImpl](../backend/src/main/java/spring/stages/service/EtapeServiceImpl.java), capture C9.

**4.5 Sécurité (0,75 page)**
- Deux configurations : session pour les pages, JWT pour `/api/**`.
- `@Secured` vérifie le rôle, le service vérifie à qui sont les données.
- Les mots de passe sont chiffrés avec BCrypt.
- Les secrets sont dans `.env`, qui n'est pas dans Git.

À insérer : un court extrait de `apiFilterChain` dans [SecurityConfig](../backend/src/main/java/spring/stages/security/SecurityConfig.java), capture C10.

### Partie 5. Collaboration et intégration (1 page)

Écrire seulement ce qui s'est vraiment passé.

**5.1 Organisation GitHub (0,5 page)**
- Une branche par étape, puis une fusion dans `main` avec `git merge --no-ff`.
- `--no-ff` garde chaque branche visible dans l'historique.
- **Une seule Pull Request a été utilisée, pour l'étape 15.** Les autres étapes ont été fusionnées sur l'ordinateur.
- Aucune fusion n'a créé de conflit. On peut expliquer comment on en résoudrait un, sans dire qu'il a eu lieu.

À insérer : captures C11 et C12.

**5.2 Qui a fait quoi (0,5 page)**

*À remplir par vous, avec la vérité.*

| Personne | Travail réalisé |
|---|---|
| | |
| | |
| | |

### Partie 6. Tests et déploiement (2 pages)

**6.1 Stratégie et résultats des tests (1 page)**
- 212 tests backend : repository, services, contrôleurs, API et sécurité.
- 70 tests Angular.
- Les tests backend utilisent une vraie base MySQL séparée, `gestion_stages_test`.
- Un test de bout en bout de l'API, de la création des comptes au stage terminé (`ScenarioRESTTest`).
- Relancer les tests avant d'écrire les chiffres dans le rapport.

À insérer : un tableau des résultats, capture C13. Code : un test court de `EtapeServiceTest`.

**6.2 Docker et installation (1 page)**
- Deux étapes dans chaque Dockerfile : construire, puis garder seulement le résultat.
- Le backend attend que MySQL soit prêt, le frontend attend le backend.
- Les ports sont ouverts seulement sur l'ordinateur local.
- La procédure : copier `.env.example`, écrire les secrets, lancer une commande.

À insérer : le service `backend` de [docker-compose.yml](../docker-compose.yml), les commandes du [README](../README.md), capture C14.

### Conclusion et limites (1 page)

- Bilan : ce qui fonctionne et ce que vous avez appris.
- Les limites connues, ci-dessous.
- Deux ou trois améliorations possibles, liées à ces limites.

| Limite | Explication |
|---|---|
| CSRF désactivé | Comme dans l'atelier 6. Un autre site pourrait essayer d'envoyer un formulaire avec la session de l'utilisateur. À activer pour une vraie utilisation. |
| JWT dans `sessionStorage` | Un script dangereux dans la page pourrait le lire. |
| JWT non annulable | Après une déconnexion ou la suppression du compte, un jeton copié reste accepté jusqu'à sa fin, une heure au maximum. |
| Pas de HTTPS | L'application est prévue pour un ordinateur local. |
| Adresse mal écrite | Une adresse interdite par Tomcat, comme `/api/[x]`, reçoit une erreur en HTML, avant d'arriver à Spring. |
| « Mes étudiants » dans Angular | Une demande est envoyée pour chaque stage. Ce serait lent avec beaucoup d'étudiants. |
| Liste de l'enseignant | Elle n'est pas triée. |
| Livrables | On enregistre un lien, pas un fichier. |

### Annexes (non comptées)

- Diagrammes 3, 4a, 5a, 5b, 5c et 5d.
- Tableau complet des endpoints.
- Captures supplémentaires.

## 2. Captures à prendre

Utiliser les données de démonstration : tous les noms sont inventés. Les commandes sont dans le [README](../README.md#demo-data).

- Prendre les captures **avant** d'enregistrer la vidéo, car la vidéo modifie les données.
- Ne jamais montrer `.env`, un mot de passe ou un jeton.
- Garder la même taille de fenêtre pour toutes les captures.

| Code | Écran | Compte | Partie |
|---|---|---|---|
| C1 | Page de connexion Thymeleaf | aucun | annexe |
| C2 | Statistiques, Thymeleaf : `/admin/statistiques/index` | `admin` | annexe |
| C3 | Liste des étudiants, Thymeleaf : `/admin/etudiants/index` | `admin` | annexe |
| C4 | Liste des stages, Angular : `/admin/stages` | `admin` | annexe |
| C5 | Détail du stage d'Oussama avec le bouton « Valider », Thymeleaf | `sonia.trabelsi` | annexe |
| C6 | « Mon stage », Thymeleaf : `/etudiant/stage` | `oussama.hammami` | 2.4 |
| C7 | « Mon stage », Angular : `/etudiant/stage` | `oussama.hammami` | 2.4 |
| C8 | Formulaire d'avancement, Angular | `oussama.hammami` | annexe |
| C9 | Même formulaire avec 150 % : message d'erreur | `oussama.hammami` | 4.4 |
| C10 | Page 403, Thymeleaf : ouvrir `/admin/etudiants/index` | `oussama.hammami` | 4.5 |
| C11 | Graphe des branches : `git log --oneline --graph -20` | aucun | 5.1 |
| C12 | La Pull Request de l'étape 15 sur GitHub | aucun | 5.1 |
| C13 | Résultats des tests backend et Angular dans le terminal | aucun | 6.1 |
| C14 | `docker compose -p stages-demo ps` : trois conteneurs `healthy` ou `running` | aucun | 6.2 |

Thymeleaf est sur http://localhost:8080 et Angular sur http://localhost:4200.

## 3. Plan de la vidéo

Le sujet ne donne pas de durée. Ce plan fait **5 minutes**.

**Avant d'enregistrer**
- Remettre la démonstration à zéro et relancer le script : [README](../README.md#demo-data).
- Ouvrir les deux sites et le diagramme de déploiement.
- Préparer deux fenêtres : une pour l'enseignante, une fenêtre privée pour l'étudiant.
- Fermer `.env`. Ne pas ouvrir les en-têtes des demandes dans les outils du navigateur : le jeton y est visible.
- Répéter une fois avec un chronomètre.

| Temps | À l'écran | À dire |
|---|---|---|
| 0:00 – 0:25 | Page de connexion | Le sujet, les trois acteurs, les deux interfaces |
| 0:25 – 1:05 | Diagrammes 6 puis 1 | Trois conteneurs, les couches, les mêmes services pour Thymeleaf et Angular |
| 1:05 – 1:55 | Thymeleaf, `admin` : statistiques, affecter un enseignant à Youssef Dridi, lui créer un stage | Les quatre étapes sont créées avec le stage |
| 1:55 – 2:35 | Thymeleaf, `sonia.trabelsi` : stage d'Oussama Hammami, valider « Démarrage » | Le bouton existe seulement à 100 %, et le service vérifie encore la règle |
| 2:35 – 3:35 | Angular, `oussama.hammami` : étape validée, passer « Analyse » de 40 à 60 %, déposer un livrable | Ce que l'enseignante a fait dans Thymeleaf est visible dans Angular : même base, mêmes services |
| 3:35 – 4:10 | Code : `EtapeController`, `EtapeRESTController`, puis `EtapeServiceImpl` | Deux contrôleurs courts, une seule règle, session d'un côté et JWT de l'autre |
| 4:10 – 4:35 | Résultats des tests, puis `docker compose -p stages-demo ps` | 212 tests backend, 70 tests Angular, démarrage avec une commande |
| 4:35 – 5:00 | Dépôt GitHub | Une branche par étape, une Pull Request pour l'étape 15, une limite connue, conclusion |

Les tests prennent du temps : les lancer avant et montrer seulement le résultat.
