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


## AI

- Claude Code: Opus 5.5
- generate starting files with TODOs to write after we wrote the UMLs
- double check project structure against the example

- contrats
