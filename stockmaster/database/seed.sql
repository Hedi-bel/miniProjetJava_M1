-- StockMaster - seed.sql (demo data)
USE stockmaster;

INSERT INTO categorie (libelle, description, actif) VALUES
('Papeterie', 'Articles de bureau et papeterie', 1),
('Informatique', 'Matériel et accessoires informatiques', 1),
('Boissons', 'Boissons et rafraîchissements', 1);

INSERT INTO client (nom, telephone, email, adresse) VALUES
('Client Comptant', NULL, NULL, 'Vente au comptant'),
('Société Alpha', '+216 00 000 001', 'contact@alpha.tn', 'Tunis'),
('SARL Beta', '+216 00 000 002', 'info@beta.tn', 'Sfax');

INSERT INTO fournisseur (nom, telephone, email, adresse) VALUES
('Fournisseur Général', '+216 00 000 100', 'fournisseur@example.tn', 'Tunis'),
('Tech Supply', '+216 00 000 101', 'sales@techsupply.tn', 'Ariana');

-- Note: quantite_stock should normally be changed via stock movements; these are demo starting points.
INSERT INTO produit (reference, nom, description, id_categorie, prix_achat, prix_vente, quantite_stock, seuil_alerte, actif) VALUES
('PAP-001', 'Ramette A4 500 feuilles', 'Papier blanc 80g', 1, 4.50, 6.90, 50, 10, 1),
('INF-001', 'Souris USB', 'Souris optique filaire', 2, 8.00, 15.00, 25, 5, 1),
('BOI-001', 'Eau 1.5L', 'Bouteille eau minérale', 3, 0.50, 1.00, 100, 20, 1);

-- Demo user
-- Login: admin / Password: admin (SHA-256 hash for local demo; replace with BCrypt in production)
INSERT INTO utilisateur (login, mot_de_passe_hash, role, actif) VALUES
('admin', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'ADMIN', 1);
