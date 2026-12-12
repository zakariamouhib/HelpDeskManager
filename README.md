# HelpDesk Manager

Application desktop de gestion des incidents informatiques, développée en Java avec une interface JavaFX.

Projet académique réalisé à l'École Marocaine des Sciences de l'Ingénieur (EMSI), filière Ingénierie Informatique et Réseaux, année universitaire 2026 / 2027.

- **Réalisé par** : Zakaria Mouhib
- **Encadrant** : Badr Hirchoua

## Fonctionnalités

- Création, consultation, modification et suppression des incidents (avec confirmation)
- Gestion des techniciens et des demandeurs (ajout, modification, suppression)
- Affectation d'un incident à un technicien
- Changement de statut : OUVERT, EN_COURS, RESOLU
- Recherche par identifiant, titre ou description
- Filtres par statut, priorité, catégorie et technicien
- Tri des colonnes du tableau
- Détail complet d'un incident
- Tableau de bord : total, ouverts, en cours, résolus, critiques, répartition par statut et incidents récents
- Validation des formulaires avec messages d'erreur explicites

## Règles de gestion principales

- Un incident est créé avec le statut OUVERT et une date de création automatique.
- Le titre, la description, la catégorie et la priorité sont obligatoires.
- Un incident résolu ne peut être rouvert qu'en EN_COURS.
- Un technicien qui a des incidents affectés ne peut pas être supprimé.
- Un demandeur qui a déclaré des incidents ne peut pas être supprimé.

## Prérequis

- JDK 21
- Maven 3.9 ou plus récent

## Lancer l'application

```
mvn clean compile javafx:run
```

Au démarrage, un jeu de données de démonstration est chargé (3 techniciens, 3 demandeurs, 8 incidents). Les données sont conservées en mémoire (ArrayList) : elles sont réinitialisées à chaque lancement.

## Lancer les tests

```
mvn test
```

## Organisation du code

```
src/main/java/helpdesk/
├── app/          Main : classe de lancement
├── model/        Classes métier et énumérations (Personne, Technicien, Demandeur, Incident, Priorite, Statut, Categorie)
├── service/      GestionnaireIncidents, IncidentService, IncidentException, DonneesDemo
└── controller/   Contrôleurs JavaFX

src/main/resources/view/   Fichiers FXML et feuille de style CSS
src/test/java/helpdesk/    Tests unitaires JUnit
```

Les règles métier sont dans le package `service` : les contrôleurs JavaFX ne font qu'appeler le service.