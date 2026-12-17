-- StockMaster - schema.sql (MySQL)
-- Run this after creating the database, e.g.:
--   CREATE DATABASE IF NOT EXISTS stockmaster CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
--   USE stockmaster;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS mouvement_stock;
DROP TABLE IF EXISTS ligne_facture;
DROP TABLE IF EXISTS facture;
DROP TABLE IF EXISTS produit;
DROP TABLE IF EXISTS categorie;
DROP TABLE IF EXISTS client;
DROP TABLE IF EXISTS fournisseur;
DROP TABLE IF EXISTS utilisateur;

SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE categorie (
    id_categorie INT AUTO_INCREMENT PRIMARY KEY,
    libelle VARCHAR(150) NOT NULL,
    description VARCHAR(500) NULL,
    actif TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT uq_categorie_libelle UNIQUE (libelle)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE produit (
    id_produit INT AUTO_INCREMENT PRIMARY KEY,
    reference VARCHAR(100) NOT NULL,
    nom VARCHAR(200) NOT NULL,
    description VARCHAR(1000) NULL,
    id_categorie INT NOT NULL,
    prix_achat DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    prix_vente DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    quantite_stock INT NOT NULL DEFAULT 0,
    seuil_alerte INT NOT NULL DEFAULT 0,
    actif TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT uq_produit_reference UNIQUE (reference),
    CONSTRAINT fk_produit_categorie FOREIGN KEY (id_categorie) REFERENCES categorie (id_categorie),
    CONSTRAINT chk_produit_prix_achat CHECK (prix_achat >= 0),
    CONSTRAINT chk_produit_prix_vente CHECK (prix_vente >= 0),
    CONSTRAINT chk_produit_seuil CHECK (seuil_alerte >= 0),
    CONSTRAINT chk_produit_qte CHECK (quantite_stock >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE client (
    id_client INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(200) NOT NULL,
    telephone VARCHAR(50) NULL,
    email VARCHAR(200) NULL,
    adresse VARCHAR(500) NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE fournisseur (
    id_fournisseur INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(200) NOT NULL,
    telephone VARCHAR(50) NULL,
    email VARCHAR(200) NULL,
    adresse VARCHAR(500) NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE facture (
    id_facture INT AUTO_INCREMENT PRIMARY KEY,
    numero_facture VARCHAR(100) NOT NULL,
    date_facture DATETIME NOT NULL,
    id_client INT NOT NULL,
    total_ht DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    montant_tva DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    total_ttc DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    statut VARCHAR(50) NOT NULL DEFAULT 'BROUILLON',
    CONSTRAINT uq_facture_numero UNIQUE (numero_facture),
    CONSTRAINT fk_facture_client FOREIGN KEY (id_client) REFERENCES client (id_client),
    CONSTRAINT chk_facture_totaux CHECK (total_ht >= 0 AND montant_tva >= 0 AND total_ttc >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE ligne_facture (
    id_ligne INT AUTO_INCREMENT PRIMARY KEY,
    id_facture INT NOT NULL,
    id_produit INT NOT NULL,
    quantite INT NOT NULL,
    prix_unitaire DECIMAL(12,2) NOT NULL,
    montant_ligne DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_ligne_facture FOREIGN KEY (id_facture) REFERENCES facture (id_facture) ON DELETE CASCADE,
    CONSTRAINT fk_ligne_produit FOREIGN KEY (id_produit) REFERENCES produit (id_produit),
    CONSTRAINT chk_ligne_qte CHECK (quantite > 0),
    CONSTRAINT chk_ligne_prix CHECK (prix_unitaire >= 0 AND montant_ligne >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE mouvement_stock (
    id_mouvement INT AUTO_INCREMENT PRIMARY KEY,
    id_produit INT NOT NULL,
    type_mouvement VARCHAR(30) NOT NULL,
    sens VARCHAR(10) NOT NULL DEFAULT '+',
    quantite INT NOT NULL,
    date_mouvement DATETIME NOT NULL,
    motif VARCHAR(500) NULL,
    id_facture INT NULL,
    id_fournisseur INT NULL,
    annule TINYINT(1) NOT NULL DEFAULT 0,
    id_mouvement_origine INT NULL,
    CONSTRAINT fk_mvt_produit FOREIGN KEY (id_produit) REFERENCES produit (id_produit),
    CONSTRAINT fk_mvt_facture FOREIGN KEY (id_facture) REFERENCES facture (id_facture) ON DELETE SET NULL,
    CONSTRAINT fk_mvt_fournisseur FOREIGN KEY (id_fournisseur) REFERENCES fournisseur (id_fournisseur) ON DELETE SET NULL,
    CONSTRAINT fk_mvt_origine FOREIGN KEY (id_mouvement_origine) REFERENCES mouvement_stock (id_mouvement) ON DELETE SET NULL,
    CONSTRAINT chk_mvt_qte CHECK (quantite > 0),
    CONSTRAINT chk_mvt_type CHECK (type_mouvement IN ('ENTREE', 'SORTIE', 'AJUSTEMENT')),
    CONSTRAINT chk_mvt_sens CHECK (sens IN ('+', '-'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE utilisateur (
    id_utilisateur INT AUTO_INCREMENT PRIMARY KEY,
    login VARCHAR(100) NOT NULL,
    mot_de_passe_hash VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL DEFAULT 'STAFF',
    actif TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT uq_utilisateur_login UNIQUE (login)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
