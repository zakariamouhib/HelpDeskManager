USE HelpDeskManager;
GO

-- on vide les tables (incidents d'abord a cause des cles etrangeres)
DELETE FROM dbo.incident;
DELETE FROM dbo.technicien;
DELETE FROM dbo.demandeur;
GO

-- les identifiants repartent de 1
DBCC CHECKIDENT ('dbo.incident', RESEED, 0);
DBCC CHECKIDENT ('dbo.technicien', RESEED, 0);
DBCC CHECKIDENT ('dbo.demandeur', RESEED, 0);
GO

INSERT INTO dbo.demandeur (nom, email) VALUES
    (N'Sara Benali',    N'sara.benali@mail.com'),
    (N'Youssef Amrani', N'youssef.amrani@mail.com'),
    (N'Salma Idrissi',  N'salma.idrissi@mail.com');
GO

INSERT INTO dbo.technicien (nom, email, specialite) VALUES
    (N'Zakaria Mouhib',  N'zakaria.mouhib@mail.com',  N'Réseau'),
    (N'Soukaina Traihy', N'soukaina.traihy@mail.com', N'Logiciel'),
    (N'Aya Elmottaky',   N'aya.elmottaky@mail.com',   N'Matériel');
GO

INSERT INTO dbo.incident (titre, description, priorite, statut, categorie, demandeur_id, technicien_id) VALUES
    (N'Imprimante en panne',            N'L''imprimante du bureau 12 n''imprime plus.',           'HAUTE',    'EN_COURS', 'MATERIEL', 1, 3),
    (N'Serveur de fichiers inaccessible', N'Impossible d''ouvrir les dossiers partagés.',         'CRITIQUE', 'EN_COURS', 'SERVEUR',  2, 1),
    (N'Wifi instable en salle 3',       N'La connexion coupe toutes les dix minutes.',            'MOYENNE',  'OUVERT',   'RESEAU',   3, 1),
    (N'Word se ferme tout seul',        N'Le logiciel plante à l''ouverture d''un document.',     'FAIBLE',   'RESOLU',   'LOGICIEL', 1, 2),
    (N'Écran qui clignote',             N'L''écran du poste 7 clignote par moments.',             'MOYENNE',  'OUVERT',   'MATERIEL', 2, NULL),
    (N'Accès VPN refusé',               N'Le mot de passe est refusé depuis hier.',               'HAUTE',    'EN_COURS', 'RESEAU',   3, 1),
    (N'Mise à jour de l''antivirus',    N'La mise à jour échoue sur plusieurs postes.',           'MOYENNE',  'RESOLU',   'LOGICIEL', 2, 2),
    (N'Base de données très lente',     N'Les requêtes mettent plus de trente secondes.',         'CRITIQUE', 'OUVERT',   'SERVEUR',  1, NULL);
GO

SELECT COUNT(*) AS incidents FROM dbo.incident;
SELECT COUNT(*) AS techniciens FROM dbo.technicien;
SELECT COUNT(*) AS demandeurs FROM dbo.demandeur;
GO