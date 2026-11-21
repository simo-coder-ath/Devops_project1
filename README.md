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