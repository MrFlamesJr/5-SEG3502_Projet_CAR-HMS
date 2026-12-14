# CAR-HMS : Livrable 3

Groupe 5

SEG 3502, automne 2026

Professeur : Kalonji Kalala

Date : 13 décembre 2026

- Clark Blagnon Jean-Kelyan Tahe (Tahe-clark), 300431528
- Mathys Bertin (MrFlamesJr), 300450417

## Résumé

Ce rapport est pour le professeur et les correcteurs. Il explique l'architecture, la sécurité, le déploiement et l'interface de CAR-HMS pour le livrable 3.

## Description de l'équipe et des rôles

| Membre | Tâches |
|---|---|
| Mathys | Backend (base de données, sécurité, contrôleurs, services externes, tâches planifiées), Docker Compose, README, rapport |
| Clark | **TODO** |

## Hypothèses

- Les sentiers viennent d'une copie des données de la CCN, gardée dans le backend.
- La CCN n'a pas de difficulté modérée. On utilise Easy pour facile, Difficult pour difficile et Most Difficult pour très difficile.
- Le point de départ d'un sentier est le premier point de son tracé.
- Il y a un avertissement météo si les précipitations prévues pour la journée sont plus grandes que 0.
- Dans le rapport d'utilisation, les participants sont les inscriptions confirmées.
- Les exigences ne disent pas quoi faire avec une capacité de 0, une date passée ou une date limite après la randonnée. Le backend ne les refuse pas.

### Changements au domaine et à l'application

- Ajout de GenerateTrailUsageReport, de ses DTO et de l'opération dans TrailFacade : ce cas n'était pas dans le livrable 2.
- Ajout de getHiker, getHikers, HikerDto et HikerRepository.findAll : le formulaire doit montrer les informations actuelles.
- Ajout de getSignUps, SignUpDto et SignUpRepository.findByHiker : le randonneur doit voir ses inscriptions pour en annuler une.
- Le courriel de liste d'attente donne maintenant la position : c'est demandé dans CAR-Req-01.

## Justification architecturale

### Attributs de qualité

**Authentification et autorisation**

- La connexion se fait avec Spring Security et une session (cookie).
- Sans connexion, on peut seulement consulter les randonnées ouvertes, s'enregistrer et se connecter.
- Les routes réservées vérifient le rôle (HIKER ou ADMINISTRATOR), et le domaine vérifie la certification de l'organisateur.

**Confidentialité des informations des randonneurs**

- Les mots de passe sont hachés avec BCrypt. Les autres informations ne sont pas chiffrées.
- La base de données demande un mot de passe et n'est pas accessible à l'extérieur de Docker.
- Un randonneur voit seulement son profil. Seul un administrateur voit la liste des randonneurs.

**Si un service externe ne répond pas**

- Météo : le rappel est envoyé sans l'avertissement.
- Courriel : l'erreur est écrite dans le journal et l'inscription est gardée.
- CCN : les sentiers sont déjà dans le backend, donc le site de la CCN n'est pas appelé.

### Concurrence et déploiement

Le style choisi est une application monopage avec une API REST.

- Le frontend est en Angular, demandé dans CAR-Req-01, et Angular sert à faire des applications monopages.
- Les règles restent dans le backend. Le frontend affiche les pages et appelle l'API.

**TODO : ajouter le frontend dans docker-compose.yml.**

```mermaid
flowchart LR
  N[Navigateur]
  subgraph DC[Docker Compose]
    F[frontend<br/>nginx et Angular]
    B[backend<br/>Spring Boot]
    D[(db<br/>PostgreSQL)]
    M[mailpit<br/>courriels]
  end
  W[Open-Meteo]
  N -->|HTTP| F
  F -->|HTTP, JSON /api| B
  B -->|JDBC| D
  B -->|SMTP| M
  B -->|HTTPS, JSON| W
  N -->|HTTP, lire les courriels| M
```

## Conception de l'expérience utilisateur

### Maquette

![Maquette](../diagrammes/L3-maquette.png)

### Storyboards

**TODO : connexion, déconnexion, créer une randonnée, s'inscrire à une randonnée.**

## Déclaration d'utilisation de l'IA générative

- Outil : Claude Code 2.1.346 (Claude Opus 5.5).
- Code : backend du livrable 3 (adapters, infrastructure, Docker Compose).
- Tâches : aide pour écrire ce code, réviser le livrable, et faire ce rapport et la maquette.
- Vérification : `./gradlew test`, et essai des cas d'utilisation avec curl dans Docker Compose, avec la météo et les courriels en panne. Ces essais ont aussi été faits avec Claude Code.
- **TODO : frontend.**

## Démonstration

**TODO : lien de la vidéo.**

## Références

- Exigences CAR-Req-01
- Rapports des livrables 1 et 2
- auction-system-tutorials, branche uc_realization
- [Sentiers de la CCN](https://ncc-hub-ncc-ccn.hub.arcgis.com/datasets/c0b7abc0c9a74a0285807ea257ae4e00_1/about)
- [Open-Meteo](https://open-meteo.com)
