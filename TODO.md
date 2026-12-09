# TODO L2

## rapport
- diagrammes de classes dans le rapport (diagrammes/modele_du_domaine.md)
- diagrammes de séquence niv 1 et 2 dans le rapport (docs/diagrammes_de_sequence.md)

## diagrammes sign up et cancel sign up
- le courriel de liste d'attente n'a pas la position (L1 cas 3, A4.2). ajouter la position, ou garder comme le diagramme
- reopen() est appelé même si la randonnée était OPEN, donc HikeReopened est émis pour rien. ajouter "et la randonnée est FULL" à l'alt, ou garder comme le diagramme

## terminés
- entités, repos, factories, events, façades, Impl et stubs (point 6)
- diagrammes de séquence des 12 features
- password dans RegisterHikerDto
- contrats des 12 features (StepsDefinition, StepsUtils, CucumberContracts), ./gradlew test passe
