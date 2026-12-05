-- =====================================================
-- FastFood App - Script SQL complet (MySQL)
-- Modele Physique de Donnees (MPD)
-- =====================================================

-- Recreation propre : le script peut etre relance sans creer de doublons
DROP DATABASE IF EXISTS fastfood_db;

-- Creation de la base de donnees
CREATE DATABASE fastfood_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE fastfood_db;

-- =====================================================
-- TABLE : CATEGORIE
-- Stocke les categories de produits du restaurant
-- =====================================================
CREATE TABLE categorie (
    id_categorie    BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom_categorie   VARCHAR(100)  NOT NULL,
    description     VARCHAR(500),
    image_url       VARCHAR(500),
    date_creation   TIMESTAMP     DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- =====================================================
-- TABLE : CLIENT
-- Stocke les informations des clients inscrits
-- =====================================================
CREATE TABLE client (
    id_client        BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom              VARCHAR(100)  NOT NULL,
    prenom           VARCHAR(100)  NOT NULL,
    email            VARCHAR(255)  NOT NULL UNIQUE,
    telephone        VARCHAR(20),
    firebase_uid     VARCHAR(128)  NOT NULL UNIQUE,
    adresse          VARCHAR(500),
    date_inscription TIMESTAMP     DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- =====================================================
-- TABLE : PRODUIT
-- Stocke les produits du catalogue
-- FK : id_categorie -> categorie(id_categorie)
-- =====================================================
CREATE TABLE produit (
    id_produit        BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom_produit       VARCHAR(200)  NOT NULL,
    description       VARCHAR(1000),
    prix              DECIMAL(10,2) NOT NULL CHECK (prix > 0),
    image_url         VARCHAR(500),
    quantite_stock    INT           NOT NULL DEFAULT 0 CHECK (quantite_stock >= 0),
    id_categorie      BIGINT        NOT NULL,
    disponibilite     BOOLEAN       NOT NULL DEFAULT TRUE,
    date_creation     TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    date_modification TIMESTAMP     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_produit_categorie
        FOREIGN KEY (id_categorie)
        REFERENCES categorie(id_categorie)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE INDEX idx_produit_categorie ON produit(id_categorie);
CREATE INDEX idx_produit_disponibilite ON produit(disponibilite);

-- =====================================================
-- TABLE : ACHAT (Commande)
-- Stocke les commandes passees par les clients
-- FK : id_client -> client(id_client)
-- =====================================================
CREATE TABLE achat (
    id_achat          BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_client         BIGINT        NOT NULL,
    date_achat        TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    montant_total     DECIMAL(10,2) NOT NULL DEFAULT 0,
    mode_reception    VARCHAR(20)   NOT NULL CHECK (mode_reception IN ('LIVRAISON', 'RETRAIT')),
    adresse_livraison VARCHAR(500),
    statut            VARCHAR(20)   NOT NULL DEFAULT 'EN_PREPARATION'
                      CHECK (statut IN ('EN_PREPARATION', 'PRETE', 'LIVREE', 'ANNULEE')),
    mode_paiement     VARCHAR(30)   NOT NULL DEFAULT 'A_LA_RECEPTION',

    CONSTRAINT fk_achat_client
        FOREIGN KEY (id_client)
        REFERENCES client(id_client)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE INDEX idx_achat_client ON achat(id_client);
CREATE INDEX idx_achat_statut ON achat(statut);
CREATE INDEX idx_achat_date ON achat(date_achat);

-- =====================================================
-- TABLE : DETAIL_ACHAT (Ligne de commande)
-- Stocke chaque produit d'une commande avec son prix fige
-- FK : id_achat -> achat(id_achat)
-- FK : id_produit -> produit(id_produit)
-- =====================================================
CREATE TABLE detail_achat (
    id_detail      BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_achat       BIGINT        NOT NULL,
    id_produit     BIGINT        NOT NULL,
    quantite       INT           NOT NULL CHECK (quantite > 0),
    prix_unitaire  DECIMAL(10,2) NOT NULL CHECK (prix_unitaire > 0),
    sous_total     DECIMAL(10,2) NOT NULL,

    CONSTRAINT fk_detail_achat
        FOREIGN KEY (id_achat)
        REFERENCES achat(id_achat)
        ON UPDATE CASCADE
        ON DELETE CASCADE,

    CONSTRAINT fk_detail_produit
        FOREIGN KEY (id_produit)
        REFERENCES produit(id_produit)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE INDEX idx_detail_achat ON detail_achat(id_achat);
CREATE INDEX idx_detail_produit ON detail_achat(id_produit);

-- =====================================================
-- TABLE : VENTE
-- Enregistre les ventes finalisees (commandes livrees)
-- FK : id_achat -> achat(id_achat) UNIQUE
-- =====================================================
CREATE TABLE vente (
    id_vente         BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_achat         BIGINT        NOT NULL UNIQUE,
    date_vente       TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    montant_total    DECIMAL(10,2) NOT NULL,
    statut_paiement  VARCHAR(20)   NOT NULL DEFAULT 'EN_ATTENTE'
                     CHECK (statut_paiement IN ('EN_ATTENTE', 'PAYE')),

    CONSTRAINT fk_vente_achat
        FOREIGN KEY (id_achat)
        REFERENCES achat(id_achat)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE INDEX idx_vente_date ON vente(date_vente);
CREATE INDEX idx_vente_statut ON vente(statut_paiement);

-- =====================================================
-- DONNEES DE TEST
-- =====================================================

-- Categories
INSERT INTO categorie (nom_categorie, description) VALUES
('Hamburgers', 'Burgers classiques, cheese burgers et doubles'),
('Pizzas', 'Pizzas de differentes tailles et garnitures'),
('Sandwichs', 'Sandwichs chauds et froids'),
('Tacos', 'Tacos et wraps varies'),
('Boissons', 'Sodas, jus de fruits, eau et boissons chaudes');

-- Produits
INSERT INTO produit (nom_produit, description, prix, quantite_stock, id_categorie) VALUES
-- Hamburgers (categorie 1)
('Classic Burger', 'Steak de boeuf, salade, tomate, oignon, sauce maison', 450.00, 50, 1),
('Cheese Burger', 'Steak de boeuf, cheddar fondu, salade, tomate', 500.00, 50, 1),
('Double Burger', 'Double steak, double cheddar, salade, sauce speciale', 700.00, 30, 1),
('Chicken Burger', 'Filet de poulet pane, salade, sauce mayo', 480.00, 40, 1),
-- Pizzas (categorie 2)
('Pizza Margherita', 'Tomate, mozzarella, basilic', 800.00, 25, 2),
('Pizza Reine', 'Tomate, mozzarella, jambon, champignons', 900.00, 25, 2),
('Pizza 4 Fromages', 'Mozzarella, gorgonzola, chevre, parmesan', 950.00, 20, 2),
-- Sandwichs (categorie 3)
('Sandwich Poulet', 'Poulet grille, salade, tomate, sauce', 350.00, 40, 3),
('Sandwich Thon', 'Thon, mais, salade, mayo', 380.00, 35, 3),
('Panini Viande', 'Viande hachee, fromage fondu, poivrons', 420.00, 30, 3),
-- Tacos (categorie 4)
('Tacos Classique', 'Viande, frites, fromage, sauce blanche', 400.00, 40, 4),
('Tacos Mixte', 'Viande et poulet, frites, fromage, sauce algerienne', 500.00, 35, 4),
('Wrap Poulet', 'Poulet, crudites, sauce curry', 380.00, 30, 4),
-- Boissons (categorie 5)
('Coca-Cola 33cl', 'Coca-Cola canette 33cl', 100.00, 100, 5),
('Jus d''Orange', 'Jus d''orange frais 25cl', 150.00, 60, 5),
('Eau Minerale 50cl', 'Eau minerale 50cl', 50.00, 200, 5),
('Cafe', 'Cafe expresso', 80.00, 100, 5);

-- Clients de test
INSERT INTO client (nom, prenom, email, telephone, firebase_uid, adresse) VALUES
('Dupont', 'Jean', 'jean.dupont@email.com', '0612345678', 'firebase_test_uid_001', '12 Rue de la Paix, Alger'),
('Martin', 'Marie', 'marie.martin@email.com', '0698765432', 'firebase_test_uid_002', '5 Avenue des Champs, Oran');

-- Commandes de test
INSERT INTO achat (id_client, montant_total, mode_reception, adresse_livraison, statut) VALUES
(1, 1050.00, 'LIVRAISON', '12 Rue de la Paix, Alger', 'EN_PREPARATION'),
(2, 1300.00, 'RETRAIT', NULL, 'PRETE');

-- Details de commande
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(1, 2, 1, 500.00, 500.00),   -- 1 Cheese Burger
(1, 14, 2, 100.00, 200.00),  -- 2 Coca-Cola
(1, 11, 1, 400.00, 400.00),  -- 1 Tacos Classique
(2, 5, 1, 800.00, 800.00),   -- 1 Pizza Margherita
(2, 12, 1, 500.00, 500.00);  -- 1 Tacos Mixte

-- Vente de test (commande 2 finalisee)
INSERT INTO vente (id_achat, montant_total, statut_paiement) VALUES
(2, 1300.00, 'PAYE');
