IF DB_ID(N'HelpDeskManager') IS NULL
    CREATE DATABASE HelpDeskManager;
GO

USE HelpDeskManager;
GO

DROP TABLE IF EXISTS dbo.incident;
DROP TABLE IF EXISTS dbo.technicien;
DROP TABLE IF EXISTS dbo.demandeur;
GO

CREATE TABLE dbo.technicien (
    id          INT IDENTITY(1,1) PRIMARY KEY,
    nom         NVARCHAR(100) NOT NULL,
    email       NVARCHAR(150) NOT NULL,
    specialite  NVARCHAR(100) NOT NULL
);
GO

CREATE TABLE dbo.demandeur (
    id     INT IDENTITY(1,1) PRIMARY KEY,
    nom    NVARCHAR(100) NOT NULL,
    email  NVARCHAR(150) NOT NULL
);
GO

CREATE TABLE dbo.incident (
    id             INT IDENTITY(1,1) PRIMARY KEY,
    titre          NVARCHAR(150)  NOT NULL,
    description    NVARCHAR(1000) NOT NULL,
    date_creation  DATE NOT NULL DEFAULT CAST(GETDATE() AS DATE),
    priorite       VARCHAR(10) NOT NULL
        CHECK (priorite IN ('FAIBLE', 'MOYENNE', 'HAUTE', 'CRITIQUE')),
    statut         VARCHAR(10) NOT NULL DEFAULT 'OUVERT'
        CHECK (statut IN ('OUVERT', 'EN_COURS', 'RESOLU')),
    categorie      VARCHAR(10) NOT NULL
        CHECK (categorie IN ('RESEAU', 'MATERIEL', 'LOGICIEL', 'SERVEUR')),
    demandeur_id   INT NULL,
    technicien_id  INT NULL,
    CONSTRAINT fk_incident_demandeur
        FOREIGN KEY (demandeur_id) REFERENCES dbo.demandeur(id),
    CONSTRAINT fk_incident_technicien
        FOREIGN KEY (technicien_id) REFERENCES dbo.technicien(id)
);
GO