# Partie de Firas : métier, persistance et intégration

Ce guide montre la partie que Firas doit connaître et présenter. Il explique le code, il ne dit pas qui l'a écrit.

**En une phrase :** tu t'occupes des règles de l'application, de la base de données et de Docker.

Ce que demande le sujet :
- développer les services et les repositories ;
- modéliser les entités JPA et leurs relations ;
- préparer l'intégration Docker et les tests de persistance.

## 1. L'idée générale

Pense à un restaurant :

| Restaurant | Projet | Qui |
|---|---|---|
| Le serveur prend la commande | Contrôleur | Mohamed et Ala |
| Le cuisinier suit les recettes | **Service** : les règles | Firas |
| L'aide va chercher les produits | **Repository** : lire et enregistrer | Firas |
| Les produits | **Entités** : étudiant, stage, étape... | Firas |
| Le réfrigérateur | **MySQL** | Firas |
| Le bâtiment | **Docker** | Firas |

Les pages de Mohamed et l'API d'Ala utilisent **les mêmes services**. Ta partie est donc au centre du projet.

## 2. Tes dossiers

| Dossier ou fichier | Contenu |
|---|---|
| [model/](../backend/src/main/java/spring/stages/model/) | Les entités, enregistrées dans des tables |
| [repository/](../backend/src/main/java/spring/stages/repository/) | L'accès à la base de données |
| [service/](../backend/src/main/java/spring/stages/service/) | Les règles métier et les règles d'accès |
| [exception/](../backend/src/main/java/spring/stages/exception/) | Les trois erreurs lancées par les services |
| [DonneesInitiales.java](../backend/src/main/java/spring/stages/DonneesInitiales.java) | Crée les rôles et le premier administrateur |
| [application.properties](../backend/src/main/resources/application.properties) | L'adresse de MySQL et les réglages |
| [docker-compose.yml](../docker-compose.yml) | Démarre les trois conteneurs |
| [backend/Dockerfile](../backend/Dockerfile) et [frontend/Dockerfile](../frontend/Dockerfile) | Construisent les images |
| [frontend/nginx.conf](../frontend/nginx.conf) | Réglage du serveur qui donne les fichiers Angular |
| [.env.example](../.env.example) | Modèle pour écrire les secrets dans `.env` |
| [Tests de persistance](../backend/src/test/java/spring/stages/repository/) | Vérifient les tables et les requêtes |
| [Tests des services](../backend/src/test/java/spring/stages/service/) | Vérifient les règles |

## 3. Les entités et leurs relations

Une **entité** est une classe Java enregistrée dans une table. Un objet correspond à une ligne.

| Relation | Sens |
|---|---|
| Étudiant → Enseignant | Plusieurs étudiants ont le même enseignant (`@ManyToOne`) |
| Stage ↔ Étudiant | Un étudiant a un seul stage (`@OneToOne`) |
| Stage → Entreprise | Une entreprise peut avoir plusieurs stages (`@ManyToOne`) |
| Stage → Étapes, réunions, observations, livrables | Un stage en a plusieurs (`@OneToMany`) |
| Étudiant ou enseignant → User | Chacun a un compte (`@OneToOne`) |

- `Personne` contient le nom, le prénom et l'email. `Etudiant` et `Enseignant` en héritent. Elle n'a pas de table.
- `cascade = CascadeType.ALL` : si on supprime un stage, ses étapes, réunions, observations et livrables sont supprimés aussi.

Regarde le [diagramme 2](uml/README.md#2-classes--model) : c'est le plus important pour toi.

## 4. Les repositories

Un repository est une **interface**. Spring écrit le code à notre place.

```java
Optional<Stage> findByEtudiantUserUsername(String username);
```

Spring lit le nom de la méthode : « trouve un stage par le nom d'utilisateur de son étudiant ».

Quand la question est trop compliquée pour un nom, on écrit la requête avec `@Query`. Exemple : `compterStagesTermines` dans [StageRepository](../backend/src/main/java/spring/stages/repository/StageRepository.java).

## 5. Les services : un exemple complet

Un enseignant valide une étape. Voici le code de [EtapeServiceImpl](../backend/src/main/java/spring/stages/service/EtapeServiceImpl.java) :

```java
public Etape valider(Long id, String username) {
    Etape etape = trouver(id);                                    // 1. chercher l'étape
    stageService.trouverPourEnseignant(etape.getStage().getId(), username);  // 2. est-ce son étudiant ?
    verifierNonValidee(etape);                                    // 3. pas encore validée ?
    if (etape.getPourcentage() != 100) {                          // 4. est-elle à 100 % ?
        throw new RegleMetierException("L'étape doit être à 100 % pour être validée");
    }
    etape.setValidee(true);
    return etapeRepos.save(etape);                                // 5. enregistrer
}
```

Chaque service a deux fichiers :
- `IEtapeService` : la liste de ce qu'on peut demander ;
- `EtapeServiceImpl` : le code qui le fait.

### Les règles principales

- Un étudiant a un seul stage.
- Un nouveau stage reçoit quatre étapes : Démarrage, Analyse, Réalisation, Rapport.
- La date de fin ne peut pas être avant la date de début.
- Le pourcentage est entre 0 et 100.
- Une étape est validée seulement à 100 %. Ensuite, elle ne change plus.
- Un stage est terminé quand toutes ses étapes sont validées.
- Un enseignant voit seulement ses étudiants. Un étudiant voit seulement son stage.
- On ne peut pas supprimer un étudiant qui a un stage.

### Les trois erreurs

| Exception | Quand |
|---|---|
| `IntrouvableException` | La donnée n'existe pas |
| `AccesInterditException` | La donnée est à quelqu'un d'autre |
| `RegleMetierException` | Une règle est refusée |

## 6. Docker

Un **conteneur** est une boîte qui contient un programme et tout ce qu'il lui faut.

| Conteneur | Rôle | Port |
|---|---|---|
| `db` | MySQL | 3306 |
| `backend` | Spring Boot | 8080 |
| `frontend` | nginx et les fichiers Angular | 4200 |

- Tout démarrer : `docker compose up -d --build --wait`
- Le backend attend que MySQL soit prêt (`depends_on` et `healthcheck`).
- Les données sont dans un **volume**, une sorte de disque séparé. Elles restent si on recrée le conteneur.
- **Ne jamais lancer `docker compose down -v` :** cette commande supprime les données.
- Les mots de passe sont dans `.env`. Ce fichier ne va jamais dans Git.

## 7. Les tests de persistance

Ils utilisent une vraie base MySQL, mais séparée : `gestion_stages_test`. Les vraies données ne changent donc pas.

Exemples dans [StageRepositoryTest](../backend/src/test/java/spring/stages/repository/StageRepositoryTest.java) :
- ajouter un stage ajoute aussi ses étapes ;
- supprimer un stage garde l'étudiant et l'entreprise ;
- deux stages pour le même étudiant sont refusés.

Pour les lancer, MySQL doit être démarré. Depuis la racine du projet :

```powershell
docker compose up -d --wait db
```

Puis, depuis le dossier `backend` :

```powershell
.\mvnw.cmd test
```

## 8. Par où commencer

Lis les fichiers dans cet ordre :
1. `model/Personne.java`, puis `model/Etudiant.java`
2. `model/Stage.java`
3. `repository/StageRepository.java`
4. `service/IEtapeService.java`, puis `service/EtapeServiceImpl.java`
5. `service/StageServiceImpl.java`
6. `docker-compose.yml`

**Petit exercice :** dans `EtapeServiceTest`, lis `refuserDeValiderAvant100`. Trouve dans `EtapeServiceImpl` la ligne qui fait réussir ce test.

## 9. Questions possibles du professeur

**Pourquoi mettre les règles dans les services ?**
Les pages et l'API utilisent les mêmes services. La règle est écrite une seule fois.

**À quoi sert `@Transactional` ?**
Tout réussit ou rien n'est enregistré. On n'a jamais un travail fait à moitié.

**Pourquoi une interface et une classe pour chaque service ?**
Le contrôleur connaît seulement ce qu'il peut demander, pas comment c'est fait.

**Diagrammes à connaître :** [2, 3, 4a, 4b et 6](uml/README.md).
