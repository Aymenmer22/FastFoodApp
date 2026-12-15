-- =====================================================
-- FastFood App - DONNEES DE DEMO SUPPLEMENTAIRES
-- A lancer APRES fastfood_db.sql (ne supprime rien).
-- Ajoute 10 clients, 30 commandes (tous statuts) et leurs ventes.
-- Ne pas relancer deux fois (erreur sur les emails deja presents).
-- =====================================================
USE fastfood_db;

INSERT INTO client (nom, prenom, email, telephone, firebase_uid, adresse, date_inscription) VALUES
('Benali','Sofiane','sofiane.benali@email.com','0551112233','demo_uid_001','3 Rue des Oliviers, Alger', DATE_SUB(NOW(), INTERVAL 40 DAY)),
('Haddad','Amina','amina.haddad@email.com','0662223344','demo_uid_002','4 Rue des Oliviers, Oran', DATE_SUB(NOW(), INTERVAL 37 DAY)),
('Khelifi','Yacine','yacine.khelifi@email.com','0773334455','demo_uid_003','5 Rue des Oliviers, Constantine', DATE_SUB(NOW(), INTERVAL 34 DAY)),
('Mansouri','Lina','lina.mansouri@email.com','0554445566','demo_uid_004','6 Rue des Oliviers, Blida', DATE_SUB(NOW(), INTERVAL 31 DAY)),
('Cherif','Karim','karim.cherif@email.com','0665556677','demo_uid_005','7 Rue des Oliviers, Annaba', DATE_SUB(NOW(), INTERVAL 28 DAY)),
('Bouzid','Sara','sara.bouzid@email.com','0776667788','demo_uid_006','8 Rue des Oliviers, Setif', DATE_SUB(NOW(), INTERVAL 25 DAY)),
('Salhi','Mehdi','mehdi.salhi@email.com','0557778899','demo_uid_007','9 Rue des Oliviers, Tizi Ouzou', DATE_SUB(NOW(), INTERVAL 22 DAY)),
('Amrani','Nadia','nadia.amrani@email.com','0668889900','demo_uid_008','10 Rue des Oliviers, Bejaia', DATE_SUB(NOW(), INTERVAL 19 DAY)),
('Rahmani','Omar','omar.rahmani@email.com','0779990011','demo_uid_009','11 Rue des Oliviers, Alger', DATE_SUB(NOW(), INTERVAL 16 DAY)),
('Taleb','Imane','imane.taleb@email.com','0550001122','demo_uid_010','12 Rue des Oliviers, Oran', DATE_SUB(NOW(), INTERVAL 13 DAY));

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='imane.taleb@email.com'), DATE_SUB(NOW(), INTERVAL 0 DAY), 3500.00, 'LIVRAISON', '35 Rue des Oliviers, Oran', 'EN_PREPARATION');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Wrap Poulet'), 3, 380.00, 1140.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Cheese Burger'), 1, 500.00, 500.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Chicken Burger'), 2, 480.00, 960.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Classic Burger'), 2, 450.00, 900.00);

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='amina.haddad@email.com'), DATE_SUB(NOW(), INTERVAL 3 DAY), 4620.00, 'LIVRAISON', '37 Rue des Oliviers, Oran', 'LIVREE');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Panini Viande'), 3, 420.00, 1260.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Pizza Reine'), 3, 900.00, 2700.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Cheese Burger'), 1, 500.00, 500.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Cafe'), 2, 80.00, 160.00);
INSERT INTO vente (id_achat, date_vente, montant_total, statut_paiement) VALUES (@a, DATE_SUB(NOW(), INTERVAL 3 DAY), 4620.00, 'PAYE');

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='imane.taleb@email.com'), DATE_SUB(NOW(), INTERVAL 18 DAY), 300.00, 'RETRAIT', NULL, 'LIVREE');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Eau Minerale 50cl'), 2, 50.00, 100.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Coca-Cola 33cl'), 2, 100.00, 200.00);
INSERT INTO vente (id_achat, date_vente, montant_total, statut_paiement) VALUES (@a, DATE_SUB(NOW(), INTERVAL 18 DAY), 300.00, 'PAYE');

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='karim.cherif@email.com'), DATE_SUB(NOW(), INTERVAL 9 DAY), 1950.00, 'RETRAIT', NULL, 'ANNULEE');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Pizza Reine'), 1, 900.00, 900.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Sandwich Poulet'), 3, 350.00, 1050.00);

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='sara.bouzid@email.com'), DATE_SUB(NOW(), INTERVAL 24 DAY), 2010.00, 'RETRAIT', NULL, 'LIVREE');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Jus d''Orange'), 1, 150.00, 150.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Panini Viande'), 3, 420.00, 1260.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Eau Minerale 50cl'), 2, 50.00, 100.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Cheese Burger'), 1, 500.00, 500.00);
INSERT INTO vente (id_achat, date_vente, montant_total, statut_paiement) VALUES (@a, DATE_SUB(NOW(), INTERVAL 24 DAY), 2010.00, 'PAYE');

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='nadia.amrani@email.com'), DATE_SUB(NOW(), INTERVAL 10 DAY), 4360.00, 'RETRAIT', NULL, 'ANNULEE');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Cheese Burger'), 3, 500.00, 1500.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Double Burger'), 3, 700.00, 2100.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Wrap Poulet'), 2, 380.00, 760.00);

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='imane.taleb@email.com'), DATE_SUB(NOW(), INTERVAL 22 DAY), 1750.00, 'LIVRAISON', '4 Rue des Oliviers, Oran', 'LIVREE');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Jus d''Orange'), 1, 150.00, 150.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Double Burger'), 2, 700.00, 1400.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Coca-Cola 33cl'), 2, 100.00, 200.00);
INSERT INTO vente (id_achat, date_vente, montant_total, statut_paiement) VALUES (@a, DATE_SUB(NOW(), INTERVAL 22 DAY), 1750.00, 'PAYE');

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='imane.taleb@email.com'), DATE_SUB(NOW(), INTERVAL 11 DAY), 3690.00, 'LIVRAISON', '40 Rue des Oliviers, Oran', 'LIVREE');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Jus d''Orange'), 3, 150.00, 450.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Panini Viande'), 2, 420.00, 840.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Tacos Mixte'), 1, 500.00, 500.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Pizza 4 Fromages'), 2, 950.00, 1900.00);
INSERT INTO vente (id_achat, date_vente, montant_total, statut_paiement) VALUES (@a, DATE_SUB(NOW(), INTERVAL 11 DAY), 3690.00, 'PAYE');

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='nadia.amrani@email.com'), DATE_SUB(NOW(), INTERVAL 7 DAY), 2210.00, 'RETRAIT', NULL, 'LIVREE');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Pizza 4 Fromages'), 1, 950.00, 950.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Panini Viande'), 3, 420.00, 1260.00);
INSERT INTO vente (id_achat, date_vente, montant_total, statut_paiement) VALUES (@a, DATE_SUB(NOW(), INTERVAL 7 DAY), 2210.00, 'EN_ATTENTE');

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='nadia.amrani@email.com'), DATE_SUB(NOW(), INTERVAL 8 DAY), 2250.00, 'LIVRAISON', '28 Rue des Oliviers, Bejaia', 'LIVREE');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Pizza Reine'), 2, 900.00, 1800.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Jus d''Orange'), 3, 150.00, 450.00);
INSERT INTO vente (id_achat, date_vente, montant_total, statut_paiement) VALUES (@a, DATE_SUB(NOW(), INTERVAL 8 DAY), 2250.00, 'PAYE');

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='mehdi.salhi@email.com'), DATE_SUB(NOW(), INTERVAL 7 DAY), 1430.00, 'LIVRAISON', '1 Rue des Oliviers, Tizi Ouzou', 'ANNULEE');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Wrap Poulet'), 1, 380.00, 380.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Sandwich Poulet'), 1, 350.00, 350.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Double Burger'), 1, 700.00, 700.00);

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='nadia.amrani@email.com'), DATE_SUB(NOW(), INTERVAL 0 DAY), 4960.00, 'RETRAIT', NULL, 'EN_PREPARATION');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Pizza Reine'), 1, 900.00, 900.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Sandwich Thon'), 2, 380.00, 760.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Pizza Margherita'), 3, 800.00, 2400.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Classic Burger'), 2, 450.00, 900.00);

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='yacine.khelifi@email.com'), DATE_SUB(NOW(), INTERVAL 12 DAY), 2640.00, 'RETRAIT', NULL, 'ANNULEE');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Cafe'), 3, 80.00, 240.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Cheese Burger'), 3, 500.00, 1500.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Sandwich Poulet'), 2, 350.00, 700.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Coca-Cola 33cl'), 2, 100.00, 200.00);

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='amina.haddad@email.com'), DATE_SUB(NOW(), INTERVAL 5 DAY), 1840.00, 'LIVRAISON', '22 Rue des Oliviers, Oran', 'LIVREE');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Wrap Poulet'), 1, 380.00, 380.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Cheese Burger'), 1, 500.00, 500.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Chicken Burger'), 2, 480.00, 960.00);
INSERT INTO vente (id_achat, date_vente, montant_total, statut_paiement) VALUES (@a, DATE_SUB(NOW(), INTERVAL 5 DAY), 1840.00, 'PAYE');

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='amina.haddad@email.com'), DATE_SUB(NOW(), INTERVAL 0 DAY), 3040.00, 'LIVRAISON', '5 Rue des Oliviers, Oran', 'EN_PREPARATION');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Pizza Margherita'), 2, 800.00, 1600.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Chicken Burger'), 3, 480.00, 1440.00);

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='lina.mansouri@email.com'), DATE_SUB(NOW(), INTERVAL 0 DAY), 4060.00, 'LIVRAISON', '8 Rue des Oliviers, Blida', 'EN_PREPARATION');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Wrap Poulet'), 2, 380.00, 760.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Pizza Margherita'), 3, 800.00, 2400.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Tacos Classique'), 2, 400.00, 800.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Eau Minerale 50cl'), 2, 50.00, 100.00);

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='nadia.amrani@email.com'), DATE_SUB(NOW(), INTERVAL 23 DAY), 930.00, 'RETRAIT', NULL, 'PRETE');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Eau Minerale 50cl'), 1, 50.00, 50.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Cafe'), 1, 80.00, 80.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Pizza Margherita'), 1, 800.00, 800.00);

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='karim.cherif@email.com'), DATE_SUB(NOW(), INTERVAL 22 DAY), 4080.00, 'LIVRAISON', '34 Rue des Oliviers, Annaba', 'LIVREE');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Pizza Reine'), 3, 900.00, 2700.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Classic Burger'), 2, 450.00, 900.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Chicken Burger'), 1, 480.00, 480.00);
INSERT INTO vente (id_achat, date_vente, montant_total, statut_paiement) VALUES (@a, DATE_SUB(NOW(), INTERVAL 22 DAY), 4080.00, 'PAYE');

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='amina.haddad@email.com'), DATE_SUB(NOW(), INTERVAL 24 DAY), 3810.00, 'RETRAIT', NULL, 'PRETE');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Sandwich Thon'), 2, 380.00, 760.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Tacos Mixte'), 1, 500.00, 500.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Jus d''Orange'), 3, 150.00, 450.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Double Burger'), 3, 700.00, 2100.00);

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='lina.mansouri@email.com'), DATE_SUB(NOW(), INTERVAL 0 DAY), 3540.00, 'RETRAIT', NULL, 'EN_PREPARATION');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Pizza 4 Fromages'), 3, 950.00, 2850.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Sandwich Poulet'), 1, 350.00, 350.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Coca-Cola 33cl'), 1, 100.00, 100.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Cafe'), 3, 80.00, 240.00);

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='sara.bouzid@email.com'), DATE_SUB(NOW(), INTERVAL 19 DAY), 3840.00, 'RETRAIT', NULL, 'PRETE');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Classic Burger'), 2, 450.00, 900.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Cafe'), 2, 80.00, 160.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Wrap Poulet'), 1, 380.00, 380.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Pizza Margherita'), 3, 800.00, 2400.00);

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='nadia.amrani@email.com'), DATE_SUB(NOW(), INTERVAL 10 DAY), 2060.00, 'LIVRAISON', '31 Rue des Oliviers, Bejaia', 'LIVREE');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Tacos Mixte'), 1, 500.00, 500.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Cafe'), 1, 80.00, 80.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Cheese Burger'), 2, 500.00, 1000.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Chicken Burger'), 1, 480.00, 480.00);
INSERT INTO vente (id_achat, date_vente, montant_total, statut_paiement) VALUES (@a, DATE_SUB(NOW(), INTERVAL 10 DAY), 2060.00, 'PAYE');

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='nadia.amrani@email.com'), DATE_SUB(NOW(), INTERVAL 15 DAY), 2600.00, 'LIVRAISON', '28 Rue des Oliviers, Bejaia', 'LIVREE');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Tacos Mixte'), 1, 500.00, 500.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Double Burger'), 2, 700.00, 1400.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Coca-Cola 33cl'), 3, 100.00, 300.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Tacos Classique'), 1, 400.00, 400.00);
INSERT INTO vente (id_achat, date_vente, montant_total, statut_paiement) VALUES (@a, DATE_SUB(NOW(), INTERVAL 15 DAY), 2600.00, 'PAYE');

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='amina.haddad@email.com'), DATE_SUB(NOW(), INTERVAL 4 DAY), 2280.00, 'LIVRAISON', '10 Rue des Oliviers, Oran', 'PRETE');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Wrap Poulet'), 1, 380.00, 380.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Jus d''Orange'), 3, 150.00, 450.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Pizza 4 Fromages'), 1, 950.00, 950.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Tacos Mixte'), 1, 500.00, 500.00);

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='imane.taleb@email.com'), DATE_SUB(NOW(), INTERVAL 17 DAY), 2850.00, 'LIVRAISON', '2 Rue des Oliviers, Oran', 'LIVREE');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Pizza Margherita'), 2, 800.00, 1600.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Eau Minerale 50cl'), 1, 50.00, 50.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Tacos Classique'), 3, 400.00, 1200.00);
INSERT INTO vente (id_achat, date_vente, montant_total, statut_paiement) VALUES (@a, DATE_SUB(NOW(), INTERVAL 17 DAY), 2850.00, 'PAYE');

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='amina.haddad@email.com'), DATE_SUB(NOW(), INTERVAL 9 DAY), 1480.00, 'LIVRAISON', '38 Rue des Oliviers, Oran', 'LIVREE');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Pizza Margherita'), 1, 800.00, 800.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Coca-Cola 33cl'), 1, 100.00, 100.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Eau Minerale 50cl'), 2, 50.00, 100.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Chicken Burger'), 1, 480.00, 480.00);
INSERT INTO vente (id_achat, date_vente, montant_total, statut_paiement) VALUES (@a, DATE_SUB(NOW(), INTERVAL 9 DAY), 1480.00, 'PAYE');

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='karim.cherif@email.com'), DATE_SUB(NOW(), INTERVAL 0 DAY), 4650.00, 'RETRAIT', NULL, 'EN_PREPARATION');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Coca-Cola 33cl'), 2, 100.00, 200.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Pizza Margherita'), 2, 800.00, 1600.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Classic Burger'), 3, 450.00, 1350.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Tacos Mixte'), 3, 500.00, 1500.00);

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='omar.rahmani@email.com'), DATE_SUB(NOW(), INTERVAL 19 DAY), 2050.00, 'LIVRAISON', '10 Rue des Oliviers, Alger', 'LIVREE');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Pizza Margherita'), 2, 800.00, 1600.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Classic Burger'), 1, 450.00, 450.00);
INSERT INTO vente (id_achat, date_vente, montant_total, statut_paiement) VALUES (@a, DATE_SUB(NOW(), INTERVAL 19 DAY), 2050.00, 'PAYE');

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='yacine.khelifi@email.com'), DATE_SUB(NOW(), INTERVAL 17 DAY), 5640.00, 'RETRAIT', NULL, 'LIVREE');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Chicken Burger'), 3, 480.00, 1440.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Cheese Burger'), 3, 500.00, 1500.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Pizza Reine'), 3, 900.00, 2700.00);
INSERT INTO vente (id_achat, date_vente, montant_total, statut_paiement) VALUES (@a, DATE_SUB(NOW(), INTERVAL 17 DAY), 5640.00, 'PAYE');

INSERT INTO achat (id_client, date_achat, montant_total, mode_reception, adresse_livraison, statut) VALUES ((SELECT id_client FROM client WHERE email='omar.rahmani@email.com'), DATE_SUB(NOW(), INTERVAL 24 DAY), 1650.00, 'LIVRAISON', '33 Rue des Oliviers, Alger', 'LIVREE');
SET @a = LAST_INSERT_ID();
INSERT INTO detail_achat (id_achat, id_produit, quantite, prix_unitaire, sous_total) VALUES
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Sandwich Poulet'), 2, 350.00, 700.00),
(@a, (SELECT id_produit FROM produit WHERE nom_produit='Pizza 4 Fromages'), 1, 950.00, 950.00);
INSERT INTO vente (id_achat, date_vente, montant_total, statut_paiement) VALUES (@a, DATE_SUB(NOW(), INTERVAL 24 DAY), 1650.00, 'EN_ATTENTE');

SELECT (SELECT COUNT(*) FROM client) AS clients, (SELECT COUNT(*) FROM achat) AS commandes, (SELECT COUNT(*) FROM vente) AS ventes;
