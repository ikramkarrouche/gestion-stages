# StageHub – Plateforme de gestion des offres de stages

Projet 10 – 4ème année ISIC, ENSA d'El Jadida (2026/2027)

Application web qui centralise la gestion des stages entre les **entreprises**, les **étudiants** et l'**établissement** : publication des offres, recherche, candidature en ligne, sélection des stagiaires, puis suivi et validation des stages.

## Fonctionnalités

| Acteur | Fonctionnalités |
|---|---|
| **Administrateur** | Tableau de bord et statistiques, gestion des utilisateurs et des rôles, validation des entreprises, gestion des catégories, supervision des offres |
| **Entreprise** | Profil (logo, description, secteur…), publication et gestion des offres, traitement des candidatures (6 statuts), suivi des stagiaires |
| **Étudiant** | Profil (photo, CV, compétences, formation), recherche multicritère (mot-clé, domaine, lieu, durée, entreprise), candidature, suivi des candidatures, journal de stage et dépôt du rapport |
| **Responsable pédagogique** | Liste des stages, prise en charge d'un stage, suivi des activités, validation du stage |

## Technologies

- Java 21, Spring Boot (Spring MVC, Spring Security, Spring Data JPA / Hibernate)
- Thymeleaf, Bootstrap 5
- MariaDB / MySQL (XAMPP)
- Maven, Lombok
- Git / GitHub, Trello, PlantUML

## Installation et lancement

### Prérequis

- Java 21 (JDK)
- XAMPP (MySQL / MariaDB)
- Git

### Étapes

1. Cloner le dépôt :
   ```bash
   git clone https://github.com/ikramkarrouche/gestion-stages.git
   cd gestion-stages
   ```
2. Démarrer **MySQL** dans le panneau de contrôle XAMPP (port **3306**).
   La base `gestion_stages` est créée automatiquement au premier lancement.
3. Lancer l'application :
   ```bash
   # Windows (PowerShell)
   .\mvnw spring-boot:run
   # Linux / macOS
   ./mvnw spring-boot:run
   ```
4. Ouvrir http://localhost:8080

> La configuration de la base se trouve dans `src/main/resources/application.properties`
> (utilisateur `root`, sans mot de passe par défaut sous XAMPP).

## Comptes de test

Créés automatiquement au démarrage par la classe `DataInitializer` :

| Rôle | Email | Mot de passe |
|---|---|---|
| Administrateur | admin@stagehub.ma | `À COMPLÉTER` |
| Responsable pédagogique | responsable@stagehub.ma | `À COMPLÉTER` |
| Entreprise | entreprise@stagehub.ma | `À COMPLÉTER` |
| Étudiant | etudiant@stagehub.ma | `À COMPLÉTER` |

## Architecture

Architecture MVC en couches, package `ma.ensaj.stages` :

```
src/main/java/ma/ensaj/stages
├── config        # Sécurité, données initiales, configuration web
├── controller    # Contrôleurs de chaque espace (admin, entreprise, etudiant, responsable…)
├── dto           # Objets de formulaire
├── entity        # Entités JPA et énumérations
├── repository    # Interfaces Spring Data JPA
└── service       # Logique métier
src/main/resources
├── templates     # Vues Thymeleaf (une dossier par espace + fragments/layout.html)
└── static        # CSS, JS, images
uploads/          # Fichiers envoyés (CV, photos, logos, rapports) – créé au lancement
```

## Organisation Git

- `main` : version finale livrée
- `develop` : intégration du travail de l'équipe
- `feature/admin`, `feature/entreprise`, `feature/etudiant`, `feature/stage` : une branche par membre, fusionnée dans `develop` par pull request

## Équipe

| Membre | Module |
|---|---|
| KARROUCHE Ikram | Socle technique, sécurité, espace administrateur |
| KHARBACH Chaimae | Espace entreprise et offres |
| MOUAHAB Hamza | Espace étudiant et candidatures |
| SAKHSOUKHI Zahira | Suivi des stages et espace responsable |

Encadré par : **À COMPLÉTER**
