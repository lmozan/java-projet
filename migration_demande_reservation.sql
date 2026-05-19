-- ============================================================
--  MIGRATION : Demandes de réservation
--  À exécuter dans phpMyAdmin sur la base "coworking"
-- ============================================================

CREATE TABLE IF NOT EXISTS `demande_reservation` (
  `id`             INT(11)      NOT NULL AUTO_INCREMENT,
  `idMembre`       INT(11)      NOT NULL,
  `type`           VARCHAR(20)  NOT NULL,          -- 'Bureau' ou 'Salle'
  `idBureau`       INT(11)      DEFAULT NULL,
  `idSalleReunion` INT(11)      DEFAULT NULL,
  `dateDebut`      DATETIME     NOT NULL,
  `dateFin`        DATETIME     NOT NULL,
  `statut`         VARCHAR(20)  NOT NULL DEFAULT 'EN_ATTENTE',  -- EN_ATTENTE | ACCEPTEE | REFUSEE
  `dateCreation`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
