# Gestion d'utilisateurs

Application full stack (CRUD utilisateurs) : frontend Nginx, backend Spring Boot, base PostgreSQL, le tout dans Docker.

## Prérequis
- Docker Desktop (avec Docker Compose v2)

## Lancement
1. Copier le fichier d'exemple et choisir un mot de passe :
   `copy .env.example .env`
2. Lancer l'application :
   `docker compose up --build`
3. Ouvrir http://localhost:8080

## Arrêt
`docker compose down` (les données sont conservées dans le volume `db_data`).







## Workflow Git

### Cas 1 : 

- Une seule branche durable : `main`, toujours déployable.
- Chaque changement : branche courte `feature/*` → merge request → fusion dans `main`.
- **Revue** : dans la merge request, avant fusion.
- **Tests** : la CI tourne sur la MR (obligatoire avant fusion), puis sur `main`.


**Justification** : peu de branches, pas de cérémonie, fusion = livraison possible. Pas de versions multiples à maintenir.

### Cas 2 : 

- Branches durables : `main` (versions publiées), `develop` (intégration).
- Branches temporaires : `feature/*` (depuis `develop`), `release/*` (stabilisation), `hotfix/*` (correctif urgent depuis `main`), `support/1.x` et `support/2.x` (maintenance des anciennes majeures).
- **Revue** : en MR vers `develop` (features) et vers `main` (release, hotfix).
- **Tests** : CI sur chaque MR ; tests de recette sur `release/*` ; tests de non-régression sur les branches `support/*`.


**Justification** : releases rares et planifiées, plusieurs majeures en parallèle : il faut isoler la stabilisation et la maintenance.

### Choix pour ce projet

GitHub Flow : une seule version en production, livraisons fréquentes, équipe réduite.


## Tests

Ordre d'exécution : unitaires, puis composant, puis intégration, puis end-to-end.
Les tests ne touchent jamais le volume de développement (`db_data`).

### Dépendances

| Outil | Version | Pour |
|---|---|---|
| JDK | 21 | tests backend |
| Maven | 3.9+ | tests backend |
| Node.js | 20+ | tests frontend et E2E |
| Docker Desktop (Compose v2) | récent | intégration et E2E |

Bibliothèques (installées automatiquement) : JUnit 5, Mockito, Spring Boot Test, MockMvc, Vitest 2, jsdom 25, Playwright 1.49.

### Vue d'ensemble : réel, simulé, vérifié

| Niveau | Fichier | Réel | Simulé | Comportement vérifié |
|---|---|---|---|---|
| Unitaire backend | `UserServiceTest` | `UserService` | `UserRepository` (Mockito) | règles métier : email unique, utilisateur absent, création, modification, suppression |
| Unitaire frontend | `logic.test.js` | fonctions de `logic.js`, DOM jsdom | `fetch` (vi.fn) | préparation des requêtes, formatage des erreurs, affichage sans XSS, choix POST/PUT |
| Composant | `UserControllerTest` | controller, routes HTTP, JSON, validation, gestion d'erreurs | `UserService` (MockitoBean), pas de base | statuts 200/201/204, JSON, erreurs 400/404/409 |
| Intégration | `UserIntegrationIT` | backend complet + PostgreSQL de test | rien (pas de frontend) | création puis relecture, modification, suppression, erreurs 400/404/409 |
| E2E | `users.spec.js` | navigateur, Nginx, backend, PostgreSQL | rien | ajout via le formulaire, persistance après rechargement, suppression |

### Lancer les tests

**1. Unitaires et composant backend** (sans Docker) :

    cd backend
    mvn test

**2. Unitaires frontend** :

    cd frontend
    npm install
    npm test

**3. Intégration** (PostgreSQL de test sur le port 5433, sans volume) :

    docker compose -p devops_test -f compose.test.yaml up -d --wait
    cd backend
    mvn verify
    cd ..
    docker compose -p devops_test -f compose.test.yaml down

**4. End-to-end** (stack complète sur le port 8081, base jetable) :

    docker compose -p devops_e2e -f compose.e2e.yaml up -d --build
    cd e2e
    npm install
    npx playwright install chromium
    npm test
    cd ..
    docker compose -p devops_e2e -f compose.e2e.yaml down -v

Attendre environ 20 secondes après le `up` : Spring met du temps à démarrer.

### Isolation des données

- Intégration : conteneur `devops_test`, `tmpfs`, aucun volume.
- E2E : projet `devops_e2e`, port 8081, volume jetable supprimé par `down -v`.
- Dev : projet `devops_projet`, volume `db_data`, jamais touché.









## Contrôles avant commit (pre-commit)

Avant chaque commit, le lint et les tests unitaires tournent automatiquement et bloquent le commit en cas d'échec.

### Prérequis
- Python 3 et pip
- JDK 21 et Maven (backend)
- Node.js 20+ (frontend)

### Installation
    pip install pre-commit
    pre-commit install
    cd frontend
    npm install
    cd ..

### Lancer tous les contrôles manuellement
    pre-commit run --all-files

### Hooks configurés (`.pre-commit-config.yaml`)
| Hook | Outil | Déclenché par |
|---|---|---|
| Lint backend | Checkstyle (imports inutilisés) | fichiers `backend/**/*.java` |
| Lint frontend | ESLint | fichiers `frontend/**/*.js` |
| Tests unitaires backend | `mvn test` | fichiers `backend/**/*.java` |

Si un hook échoue, le commit est refusé : corrige, puis refais `git add` et `git commit`.



