-- =====================================================================
--  CampusConnect — Base de données (conforme au Livrable 2, section 7)
--  6 tables : utilisateur, club, role_club, adhesion, abonnement, publication
--  + données de démonstration pour que toutes les pages soient remplies.
--
--  Utilisation (MySQL 8) :
--    mysql -u tp_user -p campusconnect < database/campusconnect.sql
--  ou ouvrez ce fichier dans MySQL Workbench / phpMyAdmin et exécutez-le.
--
--  ATTENTION : le script SUPPRIME puis recrée les 6 tables (les anciennes
--  colonnes hors livrable — active, titre, masquee, type_publication… — disparaissent).
--
--  Comptes de démonstration (mots de passe hachés BCrypt) :
--    admin@ensam.ma                 / Admin123!     (administrateur principal)
--    aya.smali@ensam.ma             / Etudiant123!  (responsable média · AI & Data Club)
--    ibtissame.eljezzar@ensam.ma    / Etudiant123!  (responsable adhésion · AI & Data, média · Robotics)
--    etudiant@ensam.ma              / Etudiant123!  (étudiante simple : Salma Benali)
--    … tous les autres étudiants    / Etudiant123!
-- =====================================================================

-- Si la base n'existe pas encore (à exécuter avec un compte qui a le droit CREATE) :
-- CREATE DATABASE IF NOT EXISTS campusconnect CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE campusconnect;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS publication;
DROP TABLE IF EXISTS abonnement;
DROP TABLE IF EXISTS adhesion;
DROP TABLE IF EXISTS role_club;
DROP TABLE IF EXISTS club;
DROP TABLE IF EXISTS utilisateur;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------
-- Table utilisateur
-- ---------------------------------------------------------------------
CREATE TABLE utilisateur (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    prenom         VARCHAR(100) NOT NULL,
    nom            VARCHAR(100) NOT NULL,
    email          VARCHAR(150) NOT NULL,
    mot_de_passe   VARCHAR(255) NOT NULL COMMENT 'haché (BCrypt)',
    photo_url      VARCHAR(255) NULL,
    role_global    ENUM('ADMIN','ETUDIANT') NOT NULL,
    actif          BOOLEAN      DEFAULT TRUE,
    date_creation  DATETIME     NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_utilisateur_email (email)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ---------------------------------------------------------------------
-- Table club
-- ---------------------------------------------------------------------
CREATE TABLE club (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    nom             VARCHAR(150) NOT NULL,
    description     TEXT         NULL,
    logo_url        VARCHAR(255) NULL,
    couverture_url  VARCHAR(255) NULL,
    actif           BOOLEAN      DEFAULT TRUE,
    date_creation   DATETIME     NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_club_nom (nom)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ---------------------------------------------------------------------
-- Table role_club : rôle de gestion d'un utilisateur dans un club
-- ---------------------------------------------------------------------
CREATE TABLE role_club (
    id                BIGINT NOT NULL AUTO_INCREMENT,
    utilisateur_id    BIGINT NOT NULL,
    club_id           BIGINT NOT NULL,
    role              ENUM('RESPONSABLE_MEDIA','RESPONSABLE_ADHESION') NOT NULL,
    date_attribution  DATETIME NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_club (utilisateur_id, club_id, role),
    CONSTRAINT fk_role_club_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateur (id),
    CONSTRAINT fk_role_club_club        FOREIGN KEY (club_id)        REFERENCES club (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ---------------------------------------------------------------------
-- Table adhesion : l'étudiant est-il membre du club ?
-- ---------------------------------------------------------------------
CREATE TABLE adhesion (
    id              BIGINT NOT NULL AUTO_INCREMENT,
    utilisateur_id  BIGINT NOT NULL,
    club_id         BIGINT NOT NULL,
    statut          ENUM('EN_ATTENTE','ACTIVE','INACTIVE') NOT NULL,
    date_adhesion   DATETIME NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_adhesion (utilisateur_id, club_id),
    CONSTRAINT fk_adhesion_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateur (id),
    CONSTRAINT fk_adhesion_club        FOREIGN KEY (club_id)        REFERENCES club (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ---------------------------------------------------------------------
-- Table abonnement : l'étudiant suit-il le club ?
-- ---------------------------------------------------------------------
CREATE TABLE abonnement (
    id               BIGINT NOT NULL AUTO_INCREMENT,
    utilisateur_id   BIGINT NOT NULL,
    club_id          BIGINT NOT NULL,
    date_abonnement  DATETIME NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_abonnement (utilisateur_id, club_id),
    CONSTRAINT fk_abonnement_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateur (id),
    CONSTRAINT fk_abonnement_club        FOREIGN KEY (club_id)        REFERENCES club (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- ---------------------------------------------------------------------
-- Table publication : club_id vide = publication de l'école (toujours publique)
-- ---------------------------------------------------------------------
CREATE TABLE publication (
    id                 BIGINT NOT NULL AUTO_INCREMENT,
    club_id            BIGINT NULL COMMENT 'vide = publication de l''école',
    auteur_id          BIGINT NOT NULL,
    contenu            TEXT   NOT NULL,
    image_url          VARCHAR(255) NULL,
    visibilite         ENUM('PUBLIQUE','PRIVEE') NOT NULL,
    type               ENUM('ACTUALITE','COMPETITION') NOT NULL DEFAULT 'ACTUALITE',
    date_creation      DATETIME NULL,
    date_modification  DATETIME NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_publication_club   FOREIGN KEY (club_id)   REFERENCES club (id),
    CONSTRAINT fk_publication_auteur FOREIGN KEY (auteur_id) REFERENCES utilisateur (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

-- =====================================================================
--  DONNÉES DE DÉMONSTRATION
-- =====================================================================

-- Mots de passe : Admin123!  et  Etudiant123!
SET @admin_pwd    = '$2b$10$aPMHKDkGOC8UBhD0GOewIuqRMEbsgwxs.TkQj2idrAGtTmDUmxBs.';
SET @etudiant_pwd = '$2b$10$ixwND.Mc7.AI6bzu4ucFguQG/0vWEBarDorpDO5QprM2txSqm47Ku';

INSERT INTO utilisateur (id, prenom, nom, email, mot_de_passe, photo_url, role_global, actif, date_creation) VALUES
 (1,  'Admin',     'ENSAM',      'admin@ensam.ma',              @admin_pwd,    NULL, 'ADMIN',    TRUE,  NOW() - INTERVAL 60 DAY),
 (2,  'Aya',       'Smali',      'aya.smali@ensam.ma',          @etudiant_pwd, NULL, 'ETUDIANT', TRUE,  NOW() - INTERVAL 55 DAY),
 (3,  'Ibtissame', 'El-Jezzar',  'ibtissame.eljezzar@ensam.ma', @etudiant_pwd, NULL, 'ETUDIANT', TRUE,  NOW() - INTERVAL 55 DAY),
 (4,  'Youssef',   'Kabbaj',     'youssef.kabbaj@ensam.ma',     @etudiant_pwd, NULL, 'ETUDIANT', TRUE,  NOW() - INTERVAL 50 DAY),
 (5,  'Salma',     'Benali',     'etudiant@ensam.ma',           @etudiant_pwd, NULL, 'ETUDIANT', TRUE,  NOW() - INTERVAL 45 DAY),
 (6,  'Hamza',     'Raji',       'hamza.raji@ensam.ma',         @etudiant_pwd, NULL, 'ETUDIANT', TRUE,  NOW() - INTERVAL 40 DAY),
 (7,  'Lina',      'Mouline',    'lina.mouline@ensam.ma',       @etudiant_pwd, NULL, 'ETUDIANT', TRUE,  NOW() - INTERVAL 38 DAY),
 (8,  'Omar',      'Tazi',       'omar.tazi@ensam.ma',          @etudiant_pwd, NULL, 'ETUDIANT', TRUE,  NOW() - INTERVAL 35 DAY),
 (9,  'Imane',     'Alaoui',     'imane.alaoui@ensam.ma',       @etudiant_pwd, NULL, 'ETUDIANT', TRUE,  NOW() - INTERVAL 33 DAY),
 (10, 'Mehdi',     'Bennani',    'mehdi.bennani@ensam.ma',      @etudiant_pwd, NULL, 'ETUDIANT', TRUE,  NOW() - INTERVAL 30 DAY),
 (11, 'Nora',      'Idrissi',    'nora.idrissi@ensam.ma',       @etudiant_pwd, NULL, 'ETUDIANT', FALSE, NOW() - INTERVAL 25 DAY);

INSERT INTO club (id, nom, description, logo_url, couverture_url, actif, date_creation) VALUES
 (1, 'Robotics & Automation',
     'Conception de robots, ateliers d''électronique embarquée et participation aux concours nationaux de robotique.',
     NULL, '/images/clubs/robotics/robotics.png', TRUE, NOW() - INTERVAL 58 DAY),
 (2, 'AI & Data Club',
     'Machine learning, data science et projets d''intelligence artificielle : workshops, challenges et conférences toute l''année.',
     NULL, '/images/clubs/ai-data/ai-data.png', TRUE, NOW() - INTERVAL 58 DAY),
 (3, 'Entrepreneuriat ENSAM',
     'Accompagnement de projets étudiants, rencontres avec des entrepreneurs et organisation de la Pitch Night annuelle.',
     NULL, '/images/clubs/entrepreneuriat/entrepreneurship.png', TRUE, NOW() - INTERVAL 57 DAY),
 (4, 'Club Photo & Cinéma',
     'Sorties photo, courts-métrages et projections. Le club couvre aussi les grands moments de la vie de l''école.',
     NULL, '/images/clubs/photo-cinema/photography.png', TRUE, NOW() - INTERVAL 56 DAY),
 (5, 'Open Source & Dev',
     'Contributions open source, hackathons internes et ateliers de programmation pour tous les niveaux.',
     NULL, '/images/clubs/open-source/coding.png', TRUE, NOW() - INTERVAL 56 DAY),
 (6, 'Sport & Bien-être',
     'Tournois inter-écoles, séances d''entraînement collectif et défis sportifs pour toute la promotion.',
     NULL, '/images/clubs/sport/sport.png', TRUE, NOW() - INTERVAL 55 DAY);

-- Rôles (F5). Règle : chaque responsable est aussi membre ACTIF de son club (voir table adhesion).
INSERT INTO role_club (utilisateur_id, club_id, role, date_attribution) VALUES
 (2,  2, 'RESPONSABLE_MEDIA',    NOW() - INTERVAL 50 DAY),
 (3,  2, 'RESPONSABLE_ADHESION', NOW() - INTERVAL 50 DAY),
 (3,  1, 'RESPONSABLE_MEDIA',    NOW() - INTERVAL 49 DAY),
 (4,  1, 'RESPONSABLE_ADHESION', NOW() - INTERVAL 49 DAY),
 (6,  3, 'RESPONSABLE_MEDIA',    NOW() - INTERVAL 45 DAY),
 (6,  3, 'RESPONSABLE_ADHESION', NOW() - INTERVAL 45 DAY),
 (9,  4, 'RESPONSABLE_MEDIA',    NOW() - INTERVAL 44 DAY),
 (9,  4, 'RESPONSABLE_ADHESION', NOW() - INTERVAL 44 DAY),
 (4,  5, 'RESPONSABLE_MEDIA',    NOW() - INTERVAL 43 DAY),
 (7,  5, 'RESPONSABLE_ADHESION', NOW() - INTERVAL 43 DAY),
 (10, 6, 'RESPONSABLE_MEDIA',    NOW() - INTERVAL 42 DAY),
 (10, 6, 'RESPONSABLE_ADHESION', NOW() - INTERVAL 42 DAY);

INSERT INTO adhesion (utilisateur_id, club_id, statut, date_adhesion) VALUES
 -- responsables : membres actifs de leur club
 (2,  2, 'ACTIVE',     NOW() - INTERVAL 50 DAY),
 (3,  2, 'ACTIVE',     NOW() - INTERVAL 50 DAY),
 (3,  1, 'ACTIVE',     NOW() - INTERVAL 49 DAY),
 (4,  1, 'ACTIVE',     NOW() - INTERVAL 49 DAY),
 (6,  3, 'ACTIVE',     NOW() - INTERVAL 45 DAY),
 (9,  4, 'ACTIVE',     NOW() - INTERVAL 44 DAY),
 (4,  5, 'ACTIVE',     NOW() - INTERVAL 43 DAY),
 (7,  5, 'ACTIVE',     NOW() - INTERVAL 43 DAY),
 (10, 6, 'ACTIVE',     NOW() - INTERVAL 42 DAY),
 -- autres membres
 (5,  2, 'ACTIVE',     NOW() - INTERVAL 30 DAY),
 (5,  6, 'ACTIVE',     NOW() - INTERVAL 20 DAY),
 (8,  1, 'ACTIVE',     NOW() - INTERVAL 28 DAY),
 (2,  4, 'ACTIVE',     NOW() - INTERVAL 26 DAY),
 (11, 6, 'ACTIVE',     NOW() - INTERVAL 24 DAY),
 -- adhésion désactivée
 (8,  2, 'INACTIVE',   NOW() - INTERVAL 27 DAY),
 -- demandes en attente (F19 / F17)
 (5,  1, 'EN_ATTENTE', NOW() - INTERVAL 2 DAY),
 (6,  2, 'EN_ATTENTE', NOW() - INTERVAL 5 HOUR),
 (7,  4, 'EN_ATTENTE', NOW() - INTERVAL 1 DAY),
 (8,  4, 'EN_ATTENTE', NOW() - INTERVAL 3 DAY),
 (3,  3, 'EN_ATTENTE', NOW() - INTERVAL 6 HOUR);

-- Abonnements (F12) : suivre un club est indépendant de l'adhésion.
INSERT INTO abonnement (utilisateur_id, club_id, date_abonnement) VALUES
 (2, 2, NOW() - INTERVAL 50 DAY), (2, 4, NOW() - INTERVAL 26 DAY), (2, 5, NOW() - INTERVAL 20 DAY),
 (3, 1, NOW() - INTERVAL 49 DAY), (3, 2, NOW() - INTERVAL 49 DAY), (3, 3, NOW() - INTERVAL 10 DAY),
 (4, 1, NOW() - INTERVAL 48 DAY), (4, 5, NOW() - INTERVAL 43 DAY), (4, 2, NOW() - INTERVAL 15 DAY),
 (5, 2, NOW() - INTERVAL 32 DAY), (5, 1, NOW() - INTERVAL 12 DAY), (5, 4, NOW() - INTERVAL 9 DAY), (5, 5, NOW() - INTERVAL 7 DAY),
 (6, 2, NOW() - INTERVAL 6 DAY),  (6, 3, NOW() - INTERVAL 45 DAY), (6, 6, NOW() - INTERVAL 4 DAY),
 (7, 4, NOW() - INTERVAL 8 DAY),  (7, 5, NOW() - INTERVAL 43 DAY), (7, 2, NOW() - INTERVAL 3 DAY),
 (8, 1, NOW() - INTERVAL 28 DAY), (8, 4, NOW() - INTERVAL 5 DAY),
 (9, 4, NOW() - INTERVAL 44 DAY), (9, 3, NOW() - INTERVAL 14 DAY),
 (10, 6, NOW() - INTERVAL 42 DAY), (10, 1, NOW() - INTERVAL 11 DAY), (10, 2, NOW() - INTERVAL 2 DAY);

-- Publications. Première ligne du contenu = titre affiché.
INSERT INTO publication (club_id, auteur_id, contenu, image_url, visibilite, type, date_creation, date_modification) VALUES
 -- Publications de l'école (F6) : club_id vide, toujours publiques
 (NULL, 1, 'Semaine d''intégration 2026 : le programme est en ligne\nAteliers de découverte, présentation des clubs dans le hall principal et soirée de bienvenue jeudi soir. Tous les étudiants de première année sont attendus.',
  '/images/campus/campus-life.jpg', 'PUBLIQUE', 'ACTUALITE', NOW() - INTERVAL 3 HOUR, NOW() - INTERVAL 3 HOUR),
 (NULL, 1, 'Concours inter-filières de projets innovants\nL''école lance son concours annuel : équipes de 3 à 5 étudiants, toutes filières confondues. Le règlement est disponible auprès de la direction des études.',
  '/images/campus/campus-building.png', 'PUBLIQUE', 'COMPETITION', NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 2 DAY),
 (NULL, 1, 'Horaires de la bibliothèque pendant les examens\nLa bibliothèque restera ouverte de 8 h à 22 h du lundi au samedi pendant toute la période des examens.',
  NULL, 'PUBLIQUE', 'ACTUALITE', NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 5 DAY),

 -- AI & Data Club (2) — responsable média : Aya
 (2, 2, 'Workshop : introduction au machine learning\nSéance pratique avec Python et scikit-learn ce mercredi à 14 h en salle B12. Apportez votre ordinateur !',
  '/images/publications/ai-workshop.jpg', 'PUBLIQUE', 'ACTUALITE', NOW() - INTERVAL 5 HOUR, NOW() - INTERVAL 5 HOUR),
 (2, 2, 'Data Challenge ENSAM : phase de qualification\nLe challenge de data science de l''école ouvre sa phase de qualification. Jeux de données et règlement sur le drive du club.',
  '/images/publications/hackathon.jpg', 'PUBLIQUE', 'COMPETITION', NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY),
 (2, 2, 'Réunion interne des membres\nPoint sur les projets du semestre et répartition des équipes. Réservé aux membres actifs du club.',
  NULL, 'PRIVEE', 'ACTUALITE', NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 3 DAY),

 -- Robotics & Automation (1) — responsable média : Ibtissame
 (1, 3, 'Retour sur l''atelier Arduino\nMerci aux 30 participants ! Les supports et les schémas de câblage sont disponibles au local du club.',
  '/images/publications/engineering-workshop.png', 'PUBLIQUE', 'ACTUALITE', NOW() - INTERVAL 1 DAY - INTERVAL 4 HOUR, NOW() - INTERVAL 1 DAY - INTERVAL 4 HOUR),
 (1, 3, 'Sélection pour le concours national de robotique\nLes épreuves de sélection internes auront lieu samedi. Les critères du jury sont détaillés ci-dessous pour les membres.',
  NULL, 'PRIVEE', 'COMPETITION', NOW() - INTERVAL 4 DAY, NOW() - INTERVAL 4 DAY),

 -- Entrepreneuriat ENSAM (3) — responsable média : Hamza
 (3, 6, 'Pitch Night : appel à projets\nVous avez une idée de startup ? Présentez-la en 3 minutes devant un jury d''entrepreneurs. Dépôt des dossiers jusqu''à vendredi.',
  '/images/publications/event-1.png', 'PUBLIQUE', 'COMPETITION', NOW() - INTERVAL 2 DAY - INTERVAL 3 HOUR, NOW() - INTERVAL 2 DAY - INTERVAL 3 HOUR),

 -- Club Photo & Cinéma (4) — responsable média : Imane
 (4, 9, 'Concours photo « Vie de campus »\nLe club annonce son concours annuel. Thème : la vie étudiante à l''ENSAM. Trois photos maximum par participant.',
  '/images/campus/student-life.jpg', 'PUBLIQUE', 'COMPETITION', NOW() - INTERVAL 6 DAY, NOW() - INTERVAL 6 DAY),
 (4, 9, 'Sortie photo de nuit\nRendez-vous samedi 19 h devant l''entrée principale. Trépied conseillé. Réservé aux membres.',
  NULL, 'PRIVEE', 'ACTUALITE', NOW() - INTERVAL 20 HOUR, NOW() - INTERVAL 20 HOUR),

 -- Open Source & Dev (5) — responsable média : Youssef
 (5, 4, 'Hackathon interne : les résultats\nFélicitations à toutes les équipes ! Le classement final et les retours du jury sont affichés au local du club.',
  '/images/publications/hackathon.jpg', 'PUBLIQUE', 'COMPETITION', NOW() - INTERVAL 3 DAY - INTERVAL 2 HOUR, NOW() - INTERVAL 3 DAY - INTERVAL 2 HOUR),
 (5, 4, 'Atelier Git pour débutants\nApprenez à travailler en équipe avec Git et GitHub : branches, pull requests et résolution de conflits.',
  NULL, 'PUBLIQUE', 'ACTUALITE', NOW() - INTERVAL 30 MINUTE, NOW() - INTERVAL 30 MINUTE),

 -- Sport & Bien-être (6) — responsable média : Mehdi
 (6, 10, 'Tournoi de football inter-filières\nInscriptions des équipes auprès du club jusqu''à mercredi. Matchs le week-end sur le terrain de l''école.',
  '/images/campus/student-life.png', 'PUBLIQUE', 'COMPETITION', NOW() - INTERVAL 4 DAY - INTERVAL 5 HOUR, NOW() - INTERVAL 4 DAY - INTERVAL 5 HOUR),
 (6, 10, 'Planning des entraînements collectifs\nMardi et jeudi à 18 h. Le planning détaillé est réservé aux membres du club.',
  NULL, 'PRIVEE', 'ACTUALITE', NOW() - INTERVAL 2 DAY - INTERVAL 8 HOUR, NOW() - INTERVAL 2 DAY - INTERVAL 8 HOUR);

-- Fin du script
