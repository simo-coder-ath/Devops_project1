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