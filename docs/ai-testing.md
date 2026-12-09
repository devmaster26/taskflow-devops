# Tests générés par IA — TaskFlow

Ce document analyse les tests JUnit 5 / MockMvc produits pour `TaskController`
(dans le cadre du Jour 1 : qualité et intégration continue).

## Contexte

Les tests ont été rédigés en combinant :

- une génération assistée par IA (cas nominaux, erreurs 400/404, valeurs limites) ;
- une relecture manuelle pour supprimer les tests inutiles et corriger ceux qui
  testaient l'implémentation plutôt que le comportement observable.

Le fichier concerné est `src/test/java/com/taskflow/TaskControllerTest.java`.
Les tests tournent sur H2 en mémoire via le profil `test`
(`src/test/resources/application-test.properties`), sans dépendre de PostgreSQL.

## Tests pertinents retenus

| Test | Comportement vérifié |
| --- | --- |
| `createTask_returns201` | Création valide : 201, statut initial `todo`. |
| `createTask_blankTitle_returns400` | Titre vide/espaces : 400. |
| `createTask_missingTitle_returns400` | Titre absent (null) : 400. |
| `createTask_longTitle_returns201` | Valeur limite : titre de 255 caractères accepté. |
| `listTasks_returns200` | Liste des tâches accessible en 200. |
| `updateTask_statusChanged_returns200` | Créer → lire l'`id` → PATCH : statut mis à jour. |
| `updateTask_toDone_returns200` | Transition vers `done` acceptée. |
| `updateTask_invalidStatus_returns400` | Statut hors liste : 400. |
| `updateUnknownTask_returns404` | Identifiant inconnu : 404. |
| `malformedJson_returns400` | JSON invalide : 400. |
| `liveness_isUp` | Sonde de liveness Actuator `UP`. |
| `slowRoute_respondsOk` | Route lente activée en test : réponse `slow response`. |

Ces tests portent sur le contrat HTTP (codes de statut, corps JSON), pas sur les
détails internes (pas de mock du `TaskRepository`), ce qui les rend robustes aux
refactorings.

## Faux positifs / tests rejetés

- Tests qui vérifiaient qu'une méthode interne du contrôleur était appelée
  (vérification d'implémentation) : supprimés, car ils cassent dès qu'on
  refactorise sans changer le comportement.
- Tests uniquement du type « le contexte Spring démarre » : conservés une seule
  fois (`Igl4Issam2ApplicationTests`), sinon redondants.
- Tests qui supposaient un ordre de tri des tâches : supprimés, car l'API ne
  garantit aucun ordre.
- Assertions sur l'`id` ou le `createdAt` générés : remplacées par des assertions
  de format/type plutôt que de valeurs exactes.

## Lacunes restantes

- Pas de test de concurrence (deux PATCH simultanés sur la même tâche).
- Pas de test de pagination/filtrage (non implémentés dans l'API).
- Le titre de plus de 255 caractères n'est pas validé explicitement par l'API :
  un test à 256 caractères révélerait probablement une erreur serveur (500)
  plutôt qu'un 400. Amélioration à prévoir : validation `@Size(max = 255)`.
- Les tests d'intégration utilisent H2 ; certains comportements spécifiques à
  PostgreSQL (types, contraintes) ne sont donc pas couverts.

## Gain de productivité

- Génération initiale de la matrice de cas (nominal / 400 / 404 / limites) en
  quelques secondes, au lieu d'une écriture manuelle complète.
- Le temps gagné a été réinvesti dans la relecture critique et l'ajout de cas
  métier non proposés par l'IA (mise à jour réussie, statut invalide, titre
  limite).
- La couverture de lignes dépasse le seuil de 80 % imposé par JaCoCo.

## Conclusion

L'IA est utile pour produire rapidement une base de tests, mais la valeur vient
de la sélection : ne garder que les tests de comportement, ajouter les cas
limites propres au domaine et supprimer les assertions trop couplées à
l'implémentation.
