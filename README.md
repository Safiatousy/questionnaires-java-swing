# Application de questionnaires en ligne (Java Swing)

Application de bureau en Java pour **créer, remplir et analyser des questionnaires** : un enquêteur conçoit ses questionnaires, les participants y répondent, et les résultats sont analysés.

Projet universitaire de conception orientée objet (COO), L3 MIASHS, Université Toulouse Jean-Jaurès, réalisé en équipe (2026).

## Analyse et conception
- **Cas d'utilisation** et **scénarios** nominaux et alternatifs (`documents/Scenarios.pdf`).
- **Diagrammes UML** : cas d'utilisation, classes, vues MVC, patron Composite (`Diagrammes/`).

## Conception
- Architecture **MVC** (`src/modele`, `src/vue`, `src/controleur`).
- Patron **Composite** pour représenter les questionnaires et leurs questions.
- Maquette de l'interface : `documents/Maquette_UT2J.pdf`.

## Technologies
Java, Swing, Maven, JUnit 5, UML.

## Lancer le projet
Prérequis : Java (JDK 17 ou plus) et Maven.

```
mvn package          # compile et lance les tests
java -jar target/*.jar
```
Ou ouvrir le dossier dans un IDE (IntelliJ, Eclipse) et lancer `src/Application.java`.

Lancer seulement les tests : `mvn test`.

## Structure
```
src/          code source (modele, vue, controleur, Application.java)
tests/        tests unitaires et d'intégration
donnees/      exemples de questionnaires enregistrés
Diagrammes/   diagrammes UML
documents/    scénarios et maquette
```
