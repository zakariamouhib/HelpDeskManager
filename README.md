# HelpDesk Manager

Application desktop de gestion des incidents informatiques, développée en Java avec une interface JavaFX et une base de données SQL Server.

Projet académique réalisé à l'École Marocaine des Sciences de l'Ingénieur (EMSI), filière Ingénierie Informatique et Réseaux, année universitaire 2026 / 2027, dans le cadre du mini-projet de Programmation Java Avancée (4IIR).

- **Réalisé par** : Zakaria Mouhib, Soukaina Traihy, Aya Elmottaky
- **Encadrant** : Badr Hirchoua

## Fonctionnalités

- Écran d'accueil et navigation entre les écrans (SceneManager)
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
- Données conservées dans une base SQL Server

## Règles de gestion principales

- Un incident est créé avec le statut OUVERT et une date de création automatique.
- Le titre, la description, la catégorie et la priorité sont obligatoires.
- Un incident résolu ne peut être rouvert qu'en EN_COURS.
- Un technicien qui a des incidents affectés ne peut pas être supprimé.
- Un demandeur qui a déclaré des incidents ne peut pas être supprimé.

## Architecture

Architecture en couches, inspirée du modèle MVC :

```
Vue (FXML) <-> Contrôleur <-> Service <-> DAO <-> Base de données SQL Server
```

Une couche ne communique qu'avec la couche immédiatement adjacente : un contrôleur n'appelle jamais directement un DAO.

```
src/main/java/helpdesk/
├── app/          Main : classe de lancement
├── model/        Modèles (Personne, Technicien, Demandeur, Incident) et énumérations
├── dao/          Interfaces DAO ; dao/impl : implémentations JDBC
├── services/     Interfaces des services ; services/impl : règles métier
├── exceptions/   BusinessException
├── controller/   Contrôleurs JavaFX
└── utils/        DBConnection, ServiceFactory, SceneManager, Validateur

src/main/resources/
├── view/         Fichiers FXML et feuille de style CSS
├── sql/          schema.sql (création des tables) et donnees_demo.sql (jeu de démonstration)
└── db.properties Paramètres de connexion à la base

src/test/java/    Tests JUnit (services) et classes de test manuelles (DAO, base de données)
```

## Prérequis

- JDK 21
- Maven 3.9 ou plus récent
- SQL Server (avec SQL Server Management Studio pour exécuter les scripts)

## Mise en place de la base de données

1. Dans SSMS, exécuter `src/main/resources/sql/schema.sql` : crée la base `HelpDeskManager` et ses trois tables.
2. Exécuter `src/main/resources/sql/donnees_demo.sql` : charge 3 demandeurs, 3 techniciens et 8 incidents.
3. Créer le compte utilisé par l'application :

```sql
USE master;
CREATE LOGIN helpdesk_user WITH PASSWORD = 'HelpDesk@2026', CHECK_POLICY = OFF;
USE HelpDeskManager;
CREATE USER helpdesk_user FOR LOGIN helpdesk_user;
ALTER ROLE db_owner ADD MEMBER helpdesk_user;
```

4. Vérifier que SQL Server accepte les connexions TCP/IP sur le port 1433 et l'authentification SQL Server (mode mixte).
5. Si nécessaire, adapter l'adresse, l'utilisateur et le mot de passe dans `src/main/resources/db.properties`.

## Lancer l'application

```
mvn clean compile javafx:run
```

## Lancer les tests

Tests unitaires des services (sans base de données, avec des DAO factices) :

```
mvn test
```

Tests manuels sur la vraie base (après `donnees_demo.sql`) :

```
mvn test-compile exec:java "-Dexec.mainClass=helpdesk.dao.TestTechnicienDao" "-Dexec.classpathScope=test"
mvn test-compile exec:java "-Dexec.mainClass=helpdesk.dao.TestDemandeurDao" "-Dexec.classpathScope=test"
mvn test-compile exec:java "-Dexec.mainClass=helpdesk.dao.TestIncidentDao" "-Dexec.classpathScope=test"
mvn test-compile exec:java "-Dexec.mainClass=helpdesk.services.TestServicesBase" "-Dexec.classpathScope=test"
```