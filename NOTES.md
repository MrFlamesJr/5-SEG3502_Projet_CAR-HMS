# explication des décisions

## différences avec l'exemple (auction-system)

- objets-valeurs en data class (exemple: class)
  le cours dit qu'un objet-valeur est égal selon ses valeurs, data class fait ça tout seul

- listes fixes en enum (exemple: class UserRole(val role: String))
  nos valeurs sont données dans les exigences

- ids en String partout (exemple: UUID et String)
  nos DTO L1 utilisent déjà String

- EmailService.send(email) avec le VO Email (exemple: une méthode par courriel)
  le VO Email est dans notre modèle du domaine, une seule méthode suffit

- EmailServiceStub garde les courriels envoyés dans une liste (exemple: méthodes vides)
  nos features vérifient les courriels (ex. "a confirmation email is sent")

- steps avec @Given, @When, @Then de cucumber-java (exemple: cucumber-java8, cucumber-spring et @Mock)
  cucumber-java est déjà dans le build, et on a des stubs pour tout, donc pas besoin de CucumberBootstrap ni de Mockito

## autres choix

- une façade aussi pour notifications et weather, même si elles passent juste par EmailService et WeatherService
  l'énoncé dit que chaque sous-domaine donne ses opérations par une façade

- sentiers de la CCN dans TrailRepository, pas dans un service externe
  le stub du repo contient les sentiers des tests

- InvitationCode garde seulement used, pas le hikerId

- performedBy null veut dire le système (close hike, rando complète, rando réouverte)

- create hike, cancel hike et browse hikes for hiker prennent l'id dans le DTO du L1 (organizerId, userId, hikerId)
  sign up et cancel sign up vérifient le randonneur avec CurrentUserProvider, comme update hiker

- les façades lisent directement les dépôts des autres sous-domaines (comme le diagramme de sign up)
  TrailFacade n'a donc pas d'opération pour le L2

- saison des sentiers : hiver = décembre à mars, été = avril à novembre
  les exigences ne donnent pas les mois

- niveau d'habileté et difficulté comparés par leur ordre (BEGINNER et EASY, ..., EXPERT et VERY_DIFFICULT)
  la feature browse hikes for hiker donne intermediate -> jusqu'à difficult

- date limite atteinte = aujourd'hui est le jour de la date limite ou après
  même règle pour close hike, sign up et cancel sign up

- BrowseHikes retourne List<HikeDto> au lieu de List<String> (ids)
  le L1 (cas 11, étape 3) affiche les infos de chaque randonnée et ses places restantes, les ids ne suffisaient pas
  trailName et organizerName sont null si le sentier ou l'organisateur n'est pas trouvé

## livrable 3

- façades et cas d'utilisation créés dans infrastructure/BeansConfig.kt, pas d'annotation Spring dans domain et application
- base H2 en mémoire quand aucune base n'est donnée (./gradlew test, bootRun), Postgres dans docker compose
- connexion par session Spring Security (cookie), l'entité Session du domaine n'est pas utilisée
- les contrôleurs remplacent organizerId, userId et hikerId du DTO par ceux de l'utilisateur connecté
- sentiers : réponse de la couche NCC_Paths_and_Trails (HIKING = Y) copiée dans resources/ncc_trails.geojson
  un sentier par nom, le premier segment qui a une difficulté et une saison connues
  la CCN n'a pas de difficulté modérée : Easy = EASY, Difficult = DIFFICULT, Most Difficult = VERY_DIFFICULT
  point de départ = premier point du tracé (lat,lon), zone = PORTFOLIO, secteur = SECTOR
- météo : Open-Meteo (gratuit, sans clé), pluie ou neige = précipitations du jour plus grandes que 0
- courriels : Mailpit dans docker compose, les courriels restent sur la machine
- fermeture et rappels : une tâche planifiée par jour lit HikeRepository et appelle CloseHike et SendHikeReminder
- ajouts pour l'interface : getHiker et getHikers (UpdateHiker), getSignUps (CancelSignUp)
  HikerRepository.findAll et SignUpRepository.findByHiker, stubs mis à jour
  HikerDto contient aussi la certification, pour le formulaire de l'administrateur
- le courriel de liste d'attente donne la position (CAR-Req-01, s'inscrire à une randonnée)
- rapport d'utilisation : randonnées du sentier dont la date est dans la période, participants = inscriptions confirmées

## AI

- Claude Code: Opus 5.5
- generate starting files with TODOs to write after we wrote the UMLs
- double check project structure against the example

- contrats
- aide avec backend du livrable 3 : adapters, sécurité, contrôleurs, docker compose
- aide avec le rapport du livrable 3 et la maquette
