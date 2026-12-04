# TODO L2

## rapport
- diagrammes de classes dans le rapport
- diagrammes de séquence niv 1 et 2 (clark)
- sous le diagramme hikemanagement, écrire que performedBy vide veut dire que c'est le système (close hike, rando complète, rando réouverte)

## pour les diagrammes de séquence
- register crée aussi le UserAccount avec le password du DTO, donc il faut UserAccountFactory
- CreateHikeDto et BrowseHikesDto donnent le nom du sentier, pas son id, donc on cherche le sentier avec TrailRepository.findByName(name)
- les règles et vérifications des features (niveau d'habileté, date limite, rando commencée) se font dans les façades, pas de service du domaine
- register met juste used à true dans InvitationCode

## après les diagrammes (chercher "TODO point 6")
- events (fichiers vides dans domain/*/events), 1 par changement d'état des postconditions L1
  - register: hiker créé, code utilisé, compte créé (pas dans les postconditions L1, à ajouter)
  - update: infos, statut, certif
  - sign up: inscription créée, rando complète
  - cancel sign up: inscription annulée, 1er en attente confirmé, rando réouverte
  - create: rando créée
  - cancel hike: rando annulée, inscriptions annulées
  - close: rando fermée
- coder les TODO("point 6") : méthodes des entités, recherches des repos, factories, services et leurs stubs. renommer ou ajouter des méthodes si le diagramme est différent
- les 7 façades: ajouter les opérations et le constructeur selon les diagrammes
- EventEmitterStub: une fonction par événement pour que les steps le retrouvent, comme retrieveNewItemAddedEvent dans l'exemple
- les 9 Impl (moi: create, cancel, close, reminder, browse / clark: le reste)

## contrats
- CucumberContracts: ajouter les annotations quand les steps sont écrits
- steps pour les 12 features (StepsDefinition avec @Given, @When, @Then + StepsUtils)

## terminés
- entités, repos save/find, DomainEvent + emitter + stubs
- password dans RegisterHikerDto
