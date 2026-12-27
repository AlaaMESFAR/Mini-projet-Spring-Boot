# Partie d'Ala : API REST et CSR

Ce guide montre la partie qu'Ala doit connaître et présenter. Il explique le code, il ne dit pas qui l'a écrit.

**En une phrase :** tu t'occupes de l'API, qui échange du JSON, et de l'application Angular, sur http://localhost:4200.

Ce que demande le sujet :
- développer les contrôleurs REST et les DTO ;
- réaliser l'interface CSR et les appels HTTP.

## 1. L'idée générale

**CSR** veut dire *Client-Side Rendering* : le navigateur fabrique la page. Le serveur envoie seulement des données.

Pense à un restaurant qui livre à la maison :

| Livraison | Projet | Qui |
|---|---|---|
| L'application sur le téléphone | **Angular** | Ala |
| Le livreur | **HTTP** | Ala |
| Le guichet du restaurant | **Contrôleur REST** | Ala |
| La boîte qui contient seulement le nécessaire | **DTO** | Ala |
| Le badge qui prouve qui tu es | **Jeton JWT** | Ala |
| Le cuisinier et le réfrigérateur | Service et base de données | Firas |

Le **JSON** est un texte simple pour échanger des données :

```json
{ "pourcentage": 60, "commentaire": "En cours" }
```

## 2. Tes dossiers

### Côté serveur (Spring Boot)

| Dossier ou fichier | Contenu |
|---|---|
| [rest/](../backend/src/main/java/spring/stages/rest/) | Les contrôleurs REST et les erreurs en JSON |
| [dto/](../backend/src/main/java/spring/stages/dto/) | La forme du JSON |
| [security/](../backend/src/main/java/spring/stages/security/) | Le jeton JWT et les droits d'accès |
| [API.md](API.md) | La liste des 43 adresses de l'API |
| [Tests de l'API](../backend/src/test/java/spring/stages/rest/) | Vérifient les réponses et les droits |

### Côté navigateur (Angular), dans `frontend/src/app/`

| Dossier ou fichier | Contenu |
|---|---|
| [pages/](../frontend/src/app/pages/) | Les écrans : connexion, administrateur, enseignant, étudiant |
| [services/](../frontend/src/app/services/) | Les appels HTTP vers l'API |
| [models/](../frontend/src/app/models/) | La forme des données, comme les DTO |
| [security/](../frontend/src/app/security/) | Ajoute le jeton et protège les pages |
| [app.routes.ts](../frontend/src/app/app.routes.ts) | Quelle adresse ouvre quel écran |
| [config.ts](../frontend/src/app/config.ts) | L'adresse du backend |

Un écran a en général deux fichiers : `.ts` pour le comportement et `.html` pour l'affichage. Un fichier `.spec.ts` est un test.

## 3. Un exemple complet : l'étudiant déclare 60 %

1. L'étudiant écrit 60 et clique sur « Enregistrer ».
2. [etape-form.component.ts](../frontend/src/app/pages/etudiant/stage/etape-form.component.ts) vérifie le nombre.
3. [etudiant.service.ts](../frontend/src/app/services/etudiant.service.ts) envoie la demande :

```ts
declarerAvancement(id: number, donnees: EtapeSaisie): Observable<Etape> {
  return this.http.put<Etape>(URL + '/etapes/' + id, donnees);
}
```

4. [auth.interceptor.ts](../frontend/src/app/security/auth.interceptor.ts) ajoute le jeton à la demande.
5. Sur le serveur, [JwtTokenFilter](../backend/src/main/java/spring/stages/security/JwtTokenFilter.java) lit et vérifie le jeton.
6. [EtapeRESTController](../backend/src/main/java/spring/stages/rest/EtapeRESTController.java) appelle le service :

```java
return EtapeDTO.depuis(etapeService.declarerAvancement(id, dto.getPourcentage(),
        dto.getCommentaire(), principal.getName()));
```

7. Le service enregistre. Le DTO repart en JSON.
8. Angular ouvre la page « Mon stage », sans recharger tout le site.

## 4. Les mots à connaître

| Mot | Explication simple |
|---|---|
| `@RestController` | Cette classe répond en JSON, pas avec une page |
| `@RequestBody` | Transforme le JSON reçu en objet Java |
| `@PathVariable` | Prend une valeur dans l'adresse, comme le 5 de `/etapes/5` |
| DTO | Un objet qui contient seulement ce qu'on accepte d'échanger |
| `depuis()` | Entité → DTO |
| `versEntite()` | DTO → entité |
| Composant Angular | Un écran |
| Service Angular | Le code qui parle avec l'API |
| `Observable` et `subscribe` | « Quand la réponse arrive, fais ceci » |
| `signal` | Une valeur : quand elle change, l'écran change aussi |
| Intercepteur | Passe sur chaque demande avant son départ |
| Guard | Vérifie le rôle avant d'ouvrir un écran |
| CORS | La permission donnée au site du port 4200 d'appeler le port 8080 |

### Les verbes et les codes HTTP

| Verbe | Action |
|---|---|
| GET | Lire |
| POST | Créer, et aussi se connecter |
| PUT | Modifier |
| DELETE | Supprimer |

| Code | Sens |
|---|---|
| 200, 201, 204 | Réussi, créé, réussi sans contenu |
| 400 | Données ou demande incorrectes |
| 401 | Pas connecté |
| 403 | Connecté, mais interdit |
| 404 | N'existe pas |

## 5. Le jeton JWT

1. L'utilisateur envoie son nom et son mot de passe à `/api/auth/login`.
2. Le serveur renvoie un jeton signé, valable une heure. Il contient le nom et le rôle.
3. Angular garde le jeton dans `sessionStorage`.
4. Chaque demande suivante porte ce jeton.

Le jeton est **signé**, pas secret : on peut le lire, mais on ne peut pas le modifier sans casser la signature. On n'y met donc jamais un mot de passe.

## 6. Par où commencer

Lis les fichiers dans cet ordre :
1. `dto/EtapeDTO.java`
2. `rest/EtapeRESTController.java`
3. `frontend/src/app/app.routes.ts`
4. `frontend/src/app/services/etudiant.service.ts`
5. `etape-form.component.ts` et son fichier `.html`
6. `auth.interceptor.ts`

**Petit exercice :** lance Angular avec `npm.cmd start`, puis change le titre « Mon stage » dans `mon-stage.component.html`. La page change toute seule. Remets ensuite l'ancien titre.

## 7. Questions possibles du professeur

**Pourquoi un DTO et pas l'entité ?**
Pour choisir ce qui sort. Par exemple, le mot de passe ne doit jamais sortir.

**Le guard Angular suffit-il pour la sécurité ?**
Non. Il cache seulement les écrans. La vraie protection est dans l'API.

**Quelle est la différence entre 401 et 403 ?**
401 : je ne sais pas qui tu es. 403 : je sais qui tu es, mais tu n'as pas le droit.

**Diagrammes à connaître :** [5b, 5c, 5d et 8](uml/README.md). Le diagramme 8 raconte l'exemple de ce guide.
