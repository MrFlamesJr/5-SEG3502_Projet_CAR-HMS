# TODO L3

## frontend (angular dans frontend/)
- pages et routes de l'api :
  - parcourir les randonnées : GET /api/hikes (trailName, date, difficulty en option)
  - enregistrer un randonneur : POST /api/hikers
  - connexion : POST /api/login en formulaire (username, password) puis GET /api/me pour le rôle et le hikerId
  - déconnexion : POST /api/logout
  - randonnées pour mon niveau : GET /api/hikes/for-hiker
  - s'inscrire : POST /api/signups
  - mes inscriptions et annuler : GET /api/signups, POST /api/signups/cancel
  - mon profil : GET et PUT /api/hikers/me
  - créer une randonnée (organisateur) : POST /api/hikes
  - annuler une randonnée (organisateur ou admin) : POST /api/hikes/cancel
  - admin, randonneurs : GET /api/hikers, PUT /api/hikers/membership, PUT /api/hikers/certification
  - admin, rapport : GET /api/reports/trail-usage (trailName, startDate, endDate)
- le body c'est le DTO du L1 en json, le backend met l'id de l'utilisateur connecté (on peut envoyer "")
- dates en iso (2026-12-20, 2026-12-20T09:00:00), durée PT3H
- erreurs : 400 avec message, 401 pas connecté, 403 pas le bon rôle
- organisateur = organizerLevel pas null dans /api/hikers/me
- le sentier c'est le nom exact de la CCN (ex. Lauriault)
- docker : ajouter le frontend (nginx qui envoie /api vers backend:8080), en dev proxy.conf.json
- ajouter l'adresse du frontend dans le README

## rapport L3 (docs/rapport_livrable3.md)
- storyboards (Clark), tâches de Clark, frontend dans la déclaration IA, lien de la vidéo

## vidéo et remise
- vidéo ~10 min, tous les cas d'utilisation + météo injoignable (voir README)
- push et lien du dernier commit sur Brightspace

## terminés
- backend : base de données (postgres dans docker, H2 sinon), sécurité, contrôleurs, services, tâches planifiées
- nouveau code dans adapters/ (bd, courriel, météo, tâches) et infrastructure/ (contrôleurs, sécurité, DataLoader)
- docker-compose.yml (db, mailpit, backend), lancer avec docker compose up --build
- README (comptes de test, codes d'invitation, comment lancer les tâches)
- ./gradlew test passe, toutes les routes testées avec curl
