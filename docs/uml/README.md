# Diagrammes UML

Les diagrammes viennent du code réel. Chaque diagramme a une source Mermaid (`.mmd`) et une image (`.png`).

- **Dans le rapport :** insérer l'image en portrait, la plus grande possible (17 cm de large et 25 cm de haut au maximum). Le texte fait alors environ 7 points ou plus.
- **Modifier un diagramme :** changer le fichier `.mmd`, le coller sur https://mermaid.live, puis exporter en PNG. La mise en page peut être un peu différente, car nos images utilisent des réglages plus serrés.
- **Notation :** Mermaid n'a pas de vrai diagramme de paquetages ou de déploiement. Ces deux diagrammes utilisent donc des boîtes avec un stéréotype : `«package»`, `«container»`, `«artifact»`.

| N° | Diagramme | Place conseillée |
|---|---|---|
| 1 | [Paquetages](#1-paquetages) | rapport |
| 2 | [Classes : model](#2-classes--model) | rapport |
| 3 | [Classes : repository](#3-classes--repository) | annexe |
| 4 | [Classes : service](#4-classes--service) | 4b dans le rapport, 4a en annexe |
| 5 | [Classes : contrôleurs et DTO](#5-classes--contrôleurs-et-dto) | annexe |
| 6 | [Déploiement](#6-déploiement) | rapport |
| 7 | [Séquence Thymeleaf](#7-séquence--un-enseignant-valide-une-étape-thymeleaf) | rapport |
| 8 | [Séquence Angular](#8-séquence--un-étudiant-déclare-son-avancement-angular-et-jwt) | rapport |

## 1. Paquetages

![Diagramme de paquetages](01-paquetages.png)

Source : [01-paquetages.mmd](01-paquetages.mmd)

**Ce qu'il montre.** Les paquetages du backend et leurs dépendances. Les flèches épaisses sont le chemin normal d'une demande. Les flèches en pointillés sont les autres dépendances.

**Pourquoi ce choix.** Chaque couche appelle seulement la suivante. `controller` et `rest` utilisent les mêmes services : une règle métier est écrite une seule fois. Les services ne connaissent pas les DTO, donc changer le JSON ne change pas les règles.

Les trois classes à la racine (`GestionStagesApplication`, `WebMVCConfig`, `DonneesInitiales`) ne sont pas dessinées.

## 2. Classes : model

![Classes du model](02-classes-model.png)

Source : [02-classes-model.mmd](02-classes-model.mmd)

**Ce qu'il montre.** Les entités JPA et leurs relations. `Stage` est au centre.

**Pourquoi ce choix.**
- `Personne` évite d'écrire deux fois le nom, le prénom et l'email. Elle est abstraite et n'a pas de table.
- `User` est séparé de `Personne`, car l'administrateur a un compte mais n'est ni étudiant ni enseignant.
- Les losanges noirs sont des compositions : si on supprime un stage, ses étapes, réunions, observations et livrables sont supprimés aussi.
- L'enseignant n'est pas répété dans `Stage` : on le trouve avec l'étudiant. Il ne peut donc pas y avoir deux enseignants différents.

## 3. Classes : repository

![Classes du repository](03-classes-repository.png)

Source : [03-classes-repository.mmd](03-classes-repository.mmd)

**Ce qu'il montre.** Une interface par entité. Toutes héritent de `JpaRepository`, qui donne déjà `findAll`, `findById`, `save` et `delete`.

**Pourquoi ce choix.** Spring Data écrit le code à notre place. Une méthode comme `findBySujetLike` est comprise grâce à son nom. Les comptages et la liste des étudiants sans stage utilisent `@Query`.

## 4. Classes : service

La couche est coupée en deux images pour rester lisible sur une page A4.

### 4a. Comptes, administration et statistiques

![Services des comptes](04a-classes-service-comptes.png)

Source : [04a-classes-service-comptes.mmd](04a-classes-service-comptes.mmd)

### 4b. Stage et suivi

![Services du suivi](04b-classes-service-suivi.png)

Source : [04b-classes-service-suivi.mmd](04b-classes-service-suivi.mmd)

**Ce qu'ils montrent.** Chaque service est une interface et une classe qui la réalise (flèche en pointillés). Les objets injectés par Spring sont écrits comme attributs.

**Pourquoi ce choix.** Les contrôleurs connaissent seulement l'interface, comme dans l'atelier 2. Les services de suivi passent par `IStageService` pour savoir si le stage appartient à la personne connectée : cette règle d'accès est écrite à un seul endroit. C'est pourquoi beaucoup de méthodes reçoivent `username`.

## 5. Classes : contrôleurs et DTO

La couche est coupée en quatre images. Pour limiter les traits, une flèche montre un seul service et les autres services sont écrits comme attributs. Quand il y a deux flèches, comme pour `SuiviRESTController`, les deux services sont utilisés.

### 5a. Contrôleurs Thymeleaf

![Contrôleurs Thymeleaf](05a-classes-controller-thymeleaf.png)

Source : [05a-classes-controller-thymeleaf.mmd](05a-classes-controller-thymeleaf.mmd)

### 5b. Contrôleurs REST

![Contrôleurs REST](05b-classes-controller-rest.png)

Source : [05b-classes-controller-rest.mmd](05b-classes-controller-rest.mmd)

**Ce qu'ils montrent.** Les contrôleurs et les services qu'ils appellent. Les classes `Advice` traitent les erreurs. Seules les méthodes principales de ces classes d'erreur sont dessinées.

**Pourquoi ce choix.** Un contrôleur reçoit la demande, appelle un service et choisit la réponse. Il ne contient aucune règle métier. Les pages et l'API sont séparées, car une page renvoie du HTML et l'API renvoie toujours du JSON, même pour une erreur.

### 5c. DTO d'administration

![DTO d'administration](05c-classes-dto-administration.png)

Source : [05c-classes-dto-administration.mmd](05c-classes-dto-administration.mmd)

### 5d. DTO du suivi, du login et des erreurs

![DTO du suivi](05d-classes-dto-suivi.png)

Source : [05d-classes-dto-suivi.mmd](05d-classes-dto-suivi.mmd)

**Ce qu'ils montrent.** Les objets envoyés et reçus en JSON. `depuis()` crée un DTO à partir d'une entité, et `versEntite()` fait le contraire.

**Pourquoi ce choix.** Sans DTO, le JSON pourrait contenir le mot de passe chiffré, ou tourner sans fin entre un stage et ses étapes. Le champ `password` du DTO sert seulement à recevoir un nouveau mot de passe. Il n'est jamais renvoyé.

## 6. Déploiement

![Diagramme de déploiement](06-deploiement.png)

Source : [06-deploiement.mmd](06-deploiement.mmd)

**Ce qu'il montre.** Les trois conteneurs Docker, le volume et le navigateur, avec les ports et les protocoles.

**Pourquoi ce choix.**
- nginx donne seulement les fichiers Angular. L'application s'exécute dans le navigateur, qui appelle directement le backend. Il n'y a donc pas de flèche entre `frontend` et `backend`, et l'API doit autoriser `http://localhost:4200` (CORS).
- Un conteneur par rôle : on peut reconstruire une partie sans toucher aux autres.
- Les données sont dans un volume. Elles restent quand le conteneur MySQL est recréé.

## 7. Séquence : un enseignant valide une étape (Thymeleaf)

![Séquence SSR](07-sequence-ssr-validation.png)

Source : [07-sequence-ssr-validation.mmd](07-sequence-ssr-validation.mmd)

**Ce qu'il montre.** Le chemin complet, du clic sur « Valider » jusqu'à la nouvelle page HTML.

**Pourquoi ce choix.** Le service vérifie tout : l'étudiant est suivi par cet enseignant, l'étape est à 100 % et elle n'est pas encore validée. Après l'enregistrement, le serveur répond par une redirection. Ainsi, actualiser la page n'envoie pas le formulaire une deuxième fois.

**Simplification.** Si l'étudiant est suivi par un autre enseignant, le service lance `AccesInterditException` et la page 403 s'affiche. Ce cas n'est pas dessiné.

## 8. Séquence : un étudiant déclare son avancement (Angular et JWT)

![Séquence CSR](08-sequence-csr-avancement.png)

Source : [08-sequence-csr-avancement.mmd](08-sequence-csr-avancement.mmd)

**Ce qu'il montre.** Le chemin de la demande entre Angular, le filtre JWT et les couches Spring, avec le cas du jeton refusé.

**Pourquoi ce choix.** Le serveur ne garde pas de session pour l'API : chaque demande porte le jeton, ajouté à un seul endroit, l'intercepteur. Le nom de l'étudiant vient du jeton, jamais du JSON. Angular vérifie le formulaire pour aider l'utilisateur, mais le serveur vérifie toujours une deuxième fois.

**Simplifications.**
- Le filtre lit le jeton. C'est ensuite Spring Security qui répond 401 ou vérifie le rôle.
- `EtapeServiceImpl` demande le stage de l'étudiant à `StageServiceImpl`. Cet appel est résumé dans la note « étape de son stage ».
