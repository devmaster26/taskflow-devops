# TaskFlow — API Backend

API REST de gestion de tâches (Spring Boot 4, Java 21, Maven, PostgreSQL/H2),
support du cours **IGL4 — Qualité et intégration continue**.

## Prérequis

- JDK 21
- Git
- Maven (fourni via `./mvnw`)
- PostgreSQL (ou H2 pour un démarrage rapide)

## Cloner le projet

```bash
git clone <URL_DU_DEPOT>
cd igl4_ISSAM-2
```

## Lancer l'application

Avec PostgreSQL (valeurs par défaut) :

```bash
./mvnw spring-boot:run
```

Sans PostgreSQL, en utilisant H2 en mémoire :

```bash
DATABASE_URL=jdbc:h2:mem:dev ./mvnw spring-boot:run
```

Sous Windows PowerShell :

```powershell
$env:DATABASE_URL="jdbc:h2:mem:dev"; .\mvnw.cmd spring-boot:run
```

L'application est disponible sur http://localhost:8080.

## Endpoints

| Méthode | URL | Description |
| --- | --- | --- |
| `GET` | `/api/tasks` | Liste les tâches |
| `POST` | `/api/tasks` | Crée une tâche (`{"title": "...", "description": "..."}`) |
| `PATCH` | `/api/tasks/{id}` | Met à jour le statut (`todo`, `in_progress`, `done`) |
| `GET` | `/api/demo/slow` | Route lente de démonstration (désactivée par défaut) |
| `GET` | `/actuator/health` | Santé de l'application |

## Tests et couverture

```bash
./mvnw test      # exécute les tests
./mvnw verify    # tests + rapport JaCoCo + seuil de couverture 80 %
```

Le rapport de couverture est généré dans `target/site/jacoco/index.html`.

Les tests utilisent H2 (profil `test`, voir
`src/test/resources/application-test.properties`) : aucune base externe n'est
nécessaire.

## Intégration continue

Le workflow `.github/workflows/ci.yml` exécute à chaque push / pull request :

1. le build et les tests (`./mvnw -B verify`) ;
2. l'analyse SonarCloud (si le secret `SONAR_TOKEN` est configuré) ;
3. l'archivage du rapport JaCoCo.

Pour activer SonarCloud, remplacez `VOTRE_PROJECT_KEY` et `VOTRE_ORG` dans le
workflow et ajoutez le secret `SONAR_TOKEN` dans les paramètres GitHub.

CodeQL s'active dans **Settings → Code security → Code scanning → Set up →
Default**.
