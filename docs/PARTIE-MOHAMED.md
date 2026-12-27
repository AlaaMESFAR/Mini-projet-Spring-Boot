# Partie de Mohamed : SSR et interface web

Ce guide montre la partie que Mohamed doit connaître et présenter. Il explique le code, il ne dit pas qui l'a écrit.

**En une phrase :** tu t'occupes des pages web que Spring Boot fabrique avec Thymeleaf, sur http://localhost:8080.

Ce que demande le sujet :
- développer les pages Thymeleaf et les contrôleurs MVC ;
- réaliser les formulaires et la navigation.

## 1. L'idée générale

**SSR** veut dire *Server-Side Rendering* : le serveur fabrique la page HTML, puis il l'envoie au navigateur.

Pense à un restaurant :

| Restaurant | Projet | Qui |
|---|---|---|
| Le client | Le navigateur | |
| Le serveur prend la commande | Le **contrôleur** | Mohamed |
| L'assiette bien présentée | La **page Thymeleaf** | Mohamed |
| Le cuisinier suit les recettes | Le service | Firas |
| Le réfrigérateur | La base de données | Firas |

Le contrôleur ne cuisine pas : il demande au service, puis il choisit la page.

## 2. Tes dossiers

| Dossier ou fichier | Contenu |
|---|---|
| [controller/](../backend/src/main/java/spring/stages/controller/) | Les contrôleurs MVC et les erreurs des pages |
| [templates/](../backend/src/main/resources/templates/) | Les pages HTML |
| [static/css/](../backend/src/main/resources/static/css/) | Les styles : Bootstrap et `mon_style.css` |
| [messages.properties](../backend/src/main/resources/messages.properties) | Deux messages d'erreur en français |
| [WebMVCConfig.java](../backend/src/main/java/spring/stages/WebMVCConfig.java) | Ouvre la page `/login` et envoie `/` vers `/accueil` |
| [Tests des pages](../backend/src/test/java/spring/stages/controller/) | Vérifient les pages et les droits |

### Les pages

| Dossier dans `templates/` | Pour qui |
|---|---|
| `layout.html` | Le menu et le bas de page, communs à presque toutes les pages |
| `login.html`, `accueil.html` | Tout le monde |
| `admin/` | Administrateur |
| `enseignant/` | Enseignant |
| `etudiant/` | Étudiant |
| `error/` | Les erreurs 400, 403, 404, 500 |

Le nom d'une page aide à la comprendre : `formEtudiant` sert à ajouter, `editEtudiant` sert à modifier, `etudiants` affiche la liste.

## 3. Un exemple complet : ajouter un étudiant

1. L'administrateur ouvre `/admin/etudiants/form`.
2. [EtudiantController](../backend/src/main/java/spring/stages/controller/EtudiantController.java) renvoie la page `admin/formEtudiant`.
3. L'administrateur remplit le formulaire et clique sur le bouton d'enregistrement.
4. La méthode `save` reçoit les données :

```java
if (resultat.hasErrors()) {
    return "admin/formEtudiant";      // un champ est faux : on montre encore le formulaire
}
etudiantService.ajouter(etudiant, username, motDePasse);   // le service fait le travail
redirection.addFlashAttribute("message", "Étudiant ajouté");
return "redirect:index";              // on retourne à la liste
```

Ce code est un peu raccourci. Dans le vrai fichier, un `try / catch` affiche aussi le message quand le service refuse.

**Pourquoi `redirect` ?** Sans lui, actualiser la page enverrait le formulaire une deuxième fois.

## 4. Les mots à connaître

| Mot | Explication simple |
|---|---|
| `@Controller` | Cette classe reçoit les demandes et choisit une page |
| `@GetMapping` | Pour afficher une page |
| `@PostMapping` | Pour envoyer un formulaire ou faire une modification |
| `Model` | Un sac : le contrôleur y met les données pour la page |
| `@Valid` | Vérifie les champs du formulaire |
| `BindingResult` | Contient les erreurs trouvées par `@Valid` |
| `@Secured("ROLE_ADMIN")` | Seul un administrateur peut entrer |
| `th:text` | Écrit une valeur dans la page |
| `th:each` | Répète une ligne, comme une boucle `for` |
| `th:if` | Affiche seulement si la condition est vraie |
| `th:field` | Relie un champ du formulaire à un attribut Java |
| `layout:decorate` | Met la page dans le cadre commun `layout.html` |

## 5. Deux classes un peu spéciales

- [MenuAdvice](../backend/src/main/java/spring/stages/controller/MenuAdvice.java) donne le rôle de l'utilisateur à chaque page. Le menu montre ainsi les bons liens.
- [ErreurAdvice](../backend/src/main/java/spring/stages/controller/ErreurAdvice.java) attrape les erreurs et affiche une page simple, sans détail technique.

La connexion des pages utilise une **session** : le serveur se souvient de l'utilisateur grâce à un cookie. Elle est réglée à la fin de [SecurityConfig](../backend/src/main/java/spring/stages/security/SecurityConfig.java), dans la méthode `filterChain`.

## 6. Par où commencer

Lis les fichiers dans cet ordre :
1. `templates/layout.html`
2. `templates/admin/etudiants.html`
3. `EtudiantController.java`
4. `templates/admin/formEtudiant.html`
5. `EtapeController.java`

**Petit exercice :** change le titre `<h3>Étudiants</h3>` dans `etudiants.html`, redémarre le backend et regarde la page. Remets ensuite l'ancien titre.

## 7. Questions possibles du professeur

**Où est créé le HTML ?**
Sur le serveur, par Thymeleaf. Le navigateur reçoit une page déjà prête.

**Pourquoi n'y a-t-il pas de règle métier dans ton contrôleur ?**
Parce que l'API utilise les mêmes services. La règle est écrite une seule fois.

**Le bouton « Valider » est caché avant 100 %. Est-ce suffisant ?**
Non. Une personne peut envoyer la demande sans le bouton. Le service vérifie donc encore.

**Diagrammes à connaître :** [5a et 7](uml/README.md). Le diagramme 7 raconte la validation d'une étape.
