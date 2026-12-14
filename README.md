# CAR-HMS

Système de gestion des randonnées du Club de randonnée Cairn (SEG 3502, livrable 3).

## Lancer l'application

Il faut Docker.

```
docker compose up --build
```

- application (frontend Angular) : http://localhost:4200
- backend : http://localhost:8080
- courriels envoyés (Mailpit) : http://localhost:8025

La première fois, la compilation du backend prend quelques minutes.

Sans Docker, le backend roule avec une base H2 en mémoire (Java 17) :

```
cd backend
./gradlew bootRun
```

Pour développer le frontend sans Docker (le backend doit tourner sur le port 8080) :

```
cd frontend
npm install
npm start
```

L'application est alors sur http://localhost:4200 et `/api` est envoyé au backend.

## Tests

```
cd backend
./gradlew test
```

## Comptes de test

- administrateur : admin@example.com, mot de passe admin123
- organisateur de randonnée : organisateur@example.com, mot de passe organisateur123
- randonneur : randonneur@example.com, mot de passe randonneur123

## Codes d'invitation

CAIRN-001, CAIRN-002, CAIRN-003, CAIRN-004, CAIRN-005 (chaque code sert une seule fois)

## Fermeture et rappels planifiés

Le système ferme les randonnées et envoie les rappels chaque jour à minuit (`CARHMS_JOBS_CRON` dans docker-compose.yml).

Pour ne pas attendre :

1. Dans docker-compose.yml, mettre `CARHMS_JOBS_CRON: "0 * * * * *"` (chaque minute), puis relancer `docker compose up`.
2. Fermeture : créer une randonnée dont la date limite d'inscription est aujourd'hui. Elle est fermée à la minute suivante.
3. Rappel : créer une randonnée qui a lieu demain (date limite demain) et s'y inscrire. Le rappel arrive dans Mailpit à la minute suivante.

## Service météo injoignable

Dans docker-compose.yml, mettre `CARHMS_WEATHER_URL: http://adresse-invalide`, puis relancer `docker compose up`. Le rappel est quand même envoyé, sans avertissement météo.
