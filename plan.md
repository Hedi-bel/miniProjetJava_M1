# Plan — StockMaster (Mini-Projet Java M1, MP2L)

Plan de travail basé sur le **CAHIER DES CHARGES DU MINI-PROJET (StockMaster)** (voir `tmp_cdc.txt` / document Word). Objectif : livrer une application desktop **Java + JavaFX + JDBC + MySQL + Maven** avec séparation **UI / logique métier / accès données** et une **facturation transactionnelle** fiable.

---

## 1) Contexte & objectifs (rappel CDC)

- **Contexte** : application desktop pour PME : catalogue produits, catégories, clients, fournisseurs, mouvements de stock, inventaire, factures. UI **JavaFX**, métier **Java**, données **MySQL**.
- **Objectif général** : application fonctionnelle mobilisant POO, JavaFX, bases relationnelles et **transactions SQL**.
- **Périmètre obligatoire (modules)** : authentification & navigation, catégories, produits, clients, fournisseurs, entrées/sorties/ajustements, inventaire, factures + consultation, **mise à jour stock après validation facture**, tableau de bord + alertes stock faible.
- **Hors périmètre (obligatoire)** : achats complets avancés, paiements en ligne, comptabilité complète, déploiement multi-utilisateur réseau (sauf consignes tuteur).

---

## 2) Stack & contraintes techniques (à respecter)

- **Langage** : Java (JDK compatible avec la version JavaFX choisie).
- **UI** : JavaFX (FXML autorisé, Scene Builder optionnel). Interfaces lisibles, cohérentes, redimensionnables.
- **SGBD** : MySQL. Accès via **JDBC** (ou couche équivalente) ; **requêtes paramétrées** obligatoires.
- **Build** : Maven (`pom.xml`) recommandé (gestion JavaFX + MySQL Connector/J).
- **Organisation** : code en packages ; **règles métier hors contrôleurs JavaFX**.
- **Montants** : **BigDecimal** côté Java (types DECIMAL côté SQL).
- **Sécurité / hygiène** :
  - pas d’identifiants DB en clair dans le dépôt ; utiliser config/propriétés ou variables d’environnement (ignorés par Git).
  - si authentification implémentée : mots de passe **hachés** (pas en clair).
- **Fiabilité** : erreurs SQL gérées, pas de facture partielle si échec (transactions). Messages d’erreur compréhensibles.

**Structure indicative (CDC / repo actuel)** :
- `model` : `Produit`, `Categorie`, `Client`, `Fournisseur`, `Facture`, `LigneFacture`, `MouvementStock` (+ `Utilisateur` si auth)
- `controller` : contrôleurs JavaFX
- `service` : règles métier + opérations transactionnelles (`ProduitService`, `StockService`, `InventaireService`, `FactureService`, …)
- `dao` : accès MySQL (`ProduitDAO`, `ClientDAO`, `FactureDAO`, `MouvementStockDAO`, …)
- `util` : connexion DB, validation, utilitaires
- `resources/fxml`, `resources/css`

> État actuel (repo) : module Maven `stockmaster/` (JavaFX + plugin Maven), écran login démo `App.java`, dossiers `src/main/resources/{fxml,css}`, `database/`, `docs/`, UML Mermaid dans `preperation/`.

---

## 3) Modèle de données (minimum CDC)

Tables attendues :
- `categorie` (`id_categorie` PK, `libelle`, `description?`)
- `produit` (`id_produit` PK, `reference` unique, `nom`, `description?`, `id_categorie` FK, `prix_achat`, `prix_vente`, `quantite_stock`, `seuil_alerte`, `actif`)
- `client` (`id_client` PK, `nom`, `telephone?`, `email?`, `adresse?`)
- `fournisseur` (`id_fournisseur` PK, `nom`, `telephone?`, `email?`, `adresse?`)
- `facture` (`id_facture` PK, `numero_facture` unique, `date_facture`, `id_client` FK, `total_ht`, `montant_tva`, `total_ttc`, `statut`)
- `ligne_facture` (`id_ligne` PK, `id_facture` FK, `id_produit` FK, `quantite`, `prix_unitaire`, `montant_ligne`)
- `mouvement_stock` (`id_mouvement` PK, `id_produit` FK, `type_mouvement`, `quantite`, `date_mouvement`, `motif`, `id_facture` FK optionnel)
- `utilisateur` (si auth) (`id_utilisateur` PK, `login` unique, `mot_de_passe_hash`, `role`, `actif`)

Règles clés :
- Intégrité référentielle en MySQL (FK). Types décimaux pour montants/prix. Contraintes métier côté service + validations.
- **Prix figés** dans `ligne_facture` (ne pas dépendre du prix catalogue après coup).
- Stock courant cohérent avec opérations tracées (`mouvement_stock`) ; éviter modifications arbitraires hors flux tracés.

---

## 4) Règles métier obligatoires (à implémenter)

1. Produit : **référence unique**, nom, catégorie, `prix_achat`, `prix_vente`, `quantite_stock`, `seuil_alerte`, `actif`. Prix ≥ 0, seuil ≥ 0 (et contrôles saisie).
2. **Vente non validable** si quantité demandée > stock disponible.
3. Facture = en-tête + **≥ 1 ligne**.
4. **Validation facture + décrément stock dans une transaction SQL** : en cas d’erreur, **rollback total** (pas de facture partielle).
5. Montants calculés en Java avec **BigDecimal** (formules CDC) ; TVA configurable/définie explicitement pour le prototype (à documenter).
6. Toute entrée/sortie/ajustement **traçable** (`mouvement_stock`).
7. Inventaire : `écart = quantite_physique - quantite_theorique`, ajustement après validation explicite (mouvement + MAJ stock).
8. Mouvements : quantité > 0, sens par type ; sortie ne rend pas stock négatif ; annulation via **opération inverse / procédure contrôlée** (pas d’effacement silencieux).

Formules facturation (CDC) :
- `Montant ligne = Quantité × Prix unitaire`
- `Total HT = Σ montants lignes HT`
- `Montant TVA = Total HT × Taux TVA`
- `Total TTC = Total HT + Montant TVA`

---

## 5) Interfaces (écrans minimaux CDC)

1. **Connexion** : identifiant, mot de passe, bouton connexion, message d’erreur (pas d’accès si échec).
2. **Tableau de bord** : nav, indicateurs (produits actifs, clients, factures, ventes période si faite), liste **stock faible**, raccourcis modules.
3. **Produits** : tableau, recherche (réf/nom), formulaire, liste catégories, boutons Ajouter/Modifier/Effacer/Rechercher ; refresh après MAJ.
4. **Clients & Fournisseurs** : tableau, formulaire, recherche, ajout/modification.
5. **Mouvements de stock** : sélecteur produit, type, quantité, motif, historique, validation.
6. **Inventaire** : liste produits, qté théorique, qté physique saisie, écart calculé, motif, validation ajustement.
7. **Facturation** : client, recherche/ajout produits, lignes (qte, prix unitaire affiché), retirer ligne, HT/TVA/TTC, valider, consulter factures.
8. **Consultation facture** : numéro/date, client, lignes, totaux, impression/export si retenu.

> Les maquettes PDF sont des références ; réaliser en **JavaFX** (FXML/CSS possibles).

---

## 6) Plan par phases (exécution recommandée)

### Phase A — Analyse & conception (avant gros code métier)
- [ ] Relire CDC et valider hypothèses (TVA, compte démo auth, règles d’annulation).
- [ ] **UML** : cas d’utilisation, diagramme de classes (model + services/DAOs), séquence pour “valider facture” (transaction).
- [ ] **Modèle relationnel / ER** : finaliser tables, PK/FK, contraintes ; aligner avec `preperation/er-diagram.mmd`.
- [ ] Maquettes écrans (papier ou outil) pour les 8 écrans.

**Livrables phase A** : docs UML/ER dans `docs/` (et/ou `preperation/`), notes de décisions.

### Phase B — Configuration & squelette projet
- [ ] Vérifier JDK / Maven / MySQL installés ; versions JavaFX compatibles.
- [ ] Finaliser `stockmaster/pom.xml` (JavaFX + plugin + **MySQL Connector/J**).
- [ ] Créer packages : `model`, `dao`, `service`, `controller`, `util` (et `resources/fxml`, `resources/css` déjà prévus).
- [ ] `util` : configuration DB (fichier ex. `db.properties` **non commité** ou variables env) + classe de connexion JDBC + gestion erreurs.
- [ ] Smoke test : connexion DB + fenêtre JavaFX minimale.

**Livrables phase B** : projet compilable/lancable, connexion DB validée.

### Phase C — Base de données
- [ ] `database/schema.sql` : création DB/tables, FK, contraintes, types DECIMAL/INT/… (MySQL).
- [ ] `database/seed.sql` : jeu de données démo (catégories, produits, clients/fournisseurs, éventuellement utilisateur démo).
- [ ] Documenter dans `README.md` comment configurer la connexion **sans mot de passe personnel**.

### Phase D — Couche modèle & DAO (CRUD de base)
- [ ] Classes `model` alignées sur le schéma (BigDecimal pour prix/montants).
- [ ] DAOs avec **PreparedStatement** : `CategorieDAO`, `ProduitDAO`, `ClientDAO`, `FournisseurDAO`, `UtilisateurDAO` (si auth), puis `FactureDAO`, `LigneFactureDAO`, `MouvementStockDAO`.
- [ ] Tests manuels rapides (main/temp) ou tests JUnit simples si prévus (optionnel) pour requêtes critiques.

### Phase E — Services & règles métier (cœur)
- [ ] `ProduitService` : validations (ref unique, prix≥0, seuil≥0), règles désactivation si impacts (selon CDC).
- [ ] `StockService` : entrée/sortie/ajustement, contrôles (qte>0, sortie ne rend pas stock négatif), enregistrement `mouvement_stock`, cohérence `quantite_stock`.
- [ ] `InventaireService` : calcul écart, validation ajustement (mouvement + MAJ).
- [ ] `FactureService` : création draft/lignes, calculs HT/TVA/TTC, **validation transactionnelle** (vérifs + insert facture/lignes + décrément stock + mouvements sortie + commit / rollback). Snapshot prix dans lignes.
- [ ] Authentification (si incluse) : vérification identifiants, gestion session simple en mémoire.

### Phase F — Interfaces JavaFX (écrans + contrôleurs)
- [ ] Écran **Connexion** (remplacer/étendre le login démo actuel vers flux réel si DB).
- [ ] Navigation (menu/barre) vers tous les modules.
- [ ] Écrans : **Tableau de bord**, **Produits**, **Clients/Fournisseurs**, **Mouvements stock**, **Inventaire**, **Facturation**, **Consultation facture**.
- [ ] Contrôleurs minces : appels services, binding tableau/formulaires, messages d’erreur utilisateur, confirmations pour actions critiques (valider facture, ajustement).

### Phase G — Tests, documentation, livrables
- [ ] Exécuter scénarios **T1–T12** (CDC §9) et consigner résultats (tableau + captures).
- [ ] Vérifier scénarios “travail demandé” (§13) de bout en bout.
- [ ] Finaliser `README.md` (prérequis, config DB, exécution `mvn javafx:run`, structure).
- [ ] Rassembler livrables : code, `pom.xml`, `database/schema.sql` (+ seed), UML/ER, captures, rapport, README, démo.
- [ ] Préparer démo orale/devant tuteur (parcours complets).

---

## 7) Jalons suggérés (ordre pratique)

1. **M1** : env OK + Maven/JavaFX lance une app + connexion DB OK.
2. **M2** : `schema.sql` + seed + DAOs/Services de base (Catégorie/Produit/Client/Fournisseur) + écrans CRUD essentiels.
3. **M3** : Mouvements stock + Inventaire + historique.
4. **M4** : Facturation transactionnelle + consultation facture + dashboard/alertes.
5. **M5** : Tests T1–T12, corrections, documentation, démo prête.

---

## 8) Risques & points d’attention

- **Transactions facture** : tout faire dans une même transaction JDBC ; tester rollback (ex. erreur simulée après insert partiel).
- **Concurrence/simpleté** : pour un prototype mono-utilisateur, documenter les limites (pas de verrouillage avancé requis sauf consigne).
- **TVA** : fixer clairement un taux (ex. config) et l’indiquer dans l’UI/rapport.
- **Mots de passe / secrets** : ne jamais commiter `db.properties` réel ; fournir un `.example`.
- **Historique** : ne pas supprimer l’historique des mouvements ; préférer écritures complémentaires (ajustements inverses) si annulation métier.

---

## 9) Checklist livrables (CDC §11)

- [ ] Code source complet
- [ ] `pom.xml`
- [ ] Script SQL création base/tables (`database/schema.sql`)
- [ ] Jeu de données démo (`database/seed.sql`)
- [ ] Diagramme de classes UML
- [ ] Modèle relationnel / ER
- [ ] Captures des interfaces principales
- [ ] Rapport (architecture, choix techniques, tests)
- [ ] `README.md` (prérequis + exécution + config DB sans secrets)
- [ ] Démonstration fonctionnelle

---

## 10) Prochaines actions immédiates (si tu reprends maintenant)

1. Ajouter **MySQL Connector/J** dans `stockmaster/pom.xml` et valider une connexion JDBC depuis `util`.
2. Écrire `database/schema.sql` à partir de l’ER (et aligner `preperation/er-diagram.mmd` si écart).
3. Implémenter couche `model` + `CategorieDAO`/`CategorieService` + écran Catégories (petit vertical slice) pour valider l’architecture.
# Stock Management & Invoicing – JavaFX Project

This document describes every file in the project: its role, what it contains, and which screen it belongs to. The application follows an **MVC + DAO/Service** layout.

- **View**: FXML files (layout only, no logic)
- **Controller**: one Java class per FXML, handles events and binds data
- **Model**: plain Java objects (entities)
- **DAO**: database access (CRUD)
- **Service**: business rules (stock calculation, totals, validation)

---

## 1. Project tree

```
stock-app/
├── pom.xml
├── README.md
├── database/
│   └── schema.sql
└── src/main/
    ├── java/
    │   ├── module-info.java
    │   └── com/stockapp/
    │       ├── MainApp.java
    │       ├── controller/
    │       │   ├── LoginController.java
    │       │   ├── DashboardController.java
    │       │   ├── ProductController.java
    │       │   ├── PartnerController.java
    │       │   ├── StockMovementController.java
    │       │   ├── InventoryController.java
    │       │   ├── InvoiceController.java
    │       │   └── InvoiceViewController.java
    │       ├── model/
    │       │   ├── User.java
    │       │   ├── Product.java
    │       │   ├── Category.java
    │       │   ├── Customer.java
    │       │   ├── Supplier.java
    │       │   ├── StockMovement.java
    │       │   ├── InventoryLine.java
    │       │   ├── Invoice.java
    │       │   └── InvoiceLine.java
    │       ├── dao/
    │       │   ├── UserDAO.java
    │       │   ├── ProductDAO.java
    │       │   ├── CategoryDAO.java
    │       │   ├── CustomerDAO.java
    │       │   ├── SupplierDAO.java
    │       │   ├── StockMovementDAO.java
    │       │   └── InvoiceDAO.java
    │       ├── service/
    │       │   ├── AuthService.java
    │       │   ├── StockService.java
    │       │   ├── InventoryService.java
    │       │   └── InvoiceService.java
    │       └── util/
    │           ├── DBConnection.java
    │           ├── SceneManager.java
    │           ├── Session.java
    │           ├── AlertUtil.java
    │           └── PdfExporter.java
    └── resources/
        ├── fxml/
        │   ├── login.fxml
        │   ├── dashboard.fxml
        │   ├── products.fxml
        │   ├── partners.fxml
        │   ├── stock_movements.fxml
        │   ├── inventory.fxml
        │   ├── invoicing.fxml
        │   └── invoice_view.fxml
        └── css/
            └── style.css
```

---

## 2. Root and configuration files

| File | Description |
|---|---|
| `pom.xml` | Maven build file. Declares the JavaFX dependencies (`javafx-controls`, `javafx-fxml`), the JDBC driver (MySQL/SQLite/PostgreSQL), the `javafx-maven-plugin` (run with `mvn javafx:run`), and optionally a PDF library (iText/OpenPDF) for invoice export. |
| `README.md` | How to install, configure the database and launch the app. |
| `database/schema.sql` | SQL script that creates the tables: `users`, `categories`, `products`, `customers`, `suppliers`, `stock_movements`, `invoices`, `invoice_lines`, plus a default admin account and sample data. |
| `module-info.java` | Java module descriptor. Opens the `controller` package to `javafx.fxml` (required for `@FXML` injection) and exports the `model` package to `javafx.base` (required for `TableView` property binding). |

---

## 3. Entry point

### `MainApp.java`
Extends `javafx.application.Application`. Its `start(Stage)` method initializes `SceneManager` with the primary stage and loads `login.fxml` as the first screen. `main()` simply calls `launch()`.

---

## 4. Views (FXML) and controllers, screen by screen

### Screen 1 – Login

| File | Description |
|---|---|
| `login.fxml` | Layout with a `TextField` (username), a `PasswordField` (password), a **Se connecter** `Button`, and a `Label` for the error message (hidden by default). |
| `LoginController.java` | Reads the fields on button click or Enter key, calls `AuthService.login()`. On success: stores the user in `Session` and navigates to the dashboard. On failure: shows the error label ("Identifiant ou mot de passe incorrect") and clears the password field. Validates empty fields first. |

### Screen 2 – Dashboard

| File | Description |
|---|---|
| `dashboard.fxml` | `BorderPane`: a top/left navigation menu (Products, Partners, Movements, Inventory, Invoicing, Logout), indicator cards (total products, low-stock count, stock value, invoices of the day), a `TableView` of low-stock products, and shortcut buttons to each module. |
| `DashboardController.java` | On `initialize()`, loads the indicators from `StockService` / `InvoiceService` and fills the low-stock table (products where quantity ≤ alert threshold). Each menu item or module button calls `SceneManager.switchTo(...)`. The logout button clears `Session` and returns to login. |

### Screen 3 – Product management

| File | Description |
|---|---|
| `products.fxml` | A search bar with **Rechercher** button, a `TableView` of products (code, name, category, price, quantity, threshold), a form (code, name, description, price, quantity, threshold, category `ComboBox`), a category list, and the buttons **Ajouter / Modifier / Effacer**. |
| `ProductController.java` | Loads products and categories. Selecting a table row fills the form. **Ajouter** validates and inserts, **Modifier** updates the selected product, **Effacer** deletes it after a confirmation alert (or clears the form, depending on your spec), **Rechercher** filters by name/code/category. Refreshes the table after each action. |

### Screen 4 – Customers and suppliers

| File | Description |
|---|---|
| `partners.fxml` | A `TabPane` (or toggle) with Customers and Suppliers. Each has a `TableView`, a form (name, phone, email, address, tax ID), a search field, and Add/Edit buttons. |
| `PartnerController.java` | Manages both entity types: loading, search, validation (email/phone format), add and update. Selecting a row loads it into the form for editing. |

### Screen 5 – Stock movements

| File | Description |
|---|---|
| `stock_movements.fxml` | Form: product `ComboBox`, type (Entrée / Sortie) `ComboBox`, quantity `Spinner`/`TextField`, reason field, **Valider** button. Below: a `TableView` with the movement history (date, product, type, quantity, reason, user). |
| `StockMovementController.java` | Validates the input (quantity > 0, and for an outgoing movement, quantity ≤ available stock), calls `StockService.recordMovement()`, which saves the movement and updates the product quantity in one transaction. Then refreshes the history. |

### Screen 6 – Inventory

| File | Description |
|---|---|
| `inventory.fxml` | `TableView` with columns: product, theoretical quantity, **physical quantity (editable)**, computed difference, reason. A **Valider l'ajustement** button. |
| `InventoryController.java` | Loads products as `InventoryLine` rows. Listens to edits of the physical quantity and recalculates the difference (`physical − theoretical`) live. On validation, asks for a reason for each non-zero difference and calls `InventoryService.applyAdjustments()`, which creates adjustment movements and aligns stock. |

### Screen 7 – Invoicing

| File | Description |
|---|---|
| `invoicing.fxml` | Customer `ComboBox`, product search/selector, quantity and unit price fields, **Ajouter ligne / Retirer ligne** buttons, a `TableView` of invoice lines, labels for **Total HT / TVA / TTC**, and the buttons **Valider** and **Consulter factures**. |
| `InvoiceController.java` | Builds the invoice in memory as an observable list of `InvoiceLine`. On each add/remove, recomputes HT, VAT and TTC. On **Valider**: checks that a customer and at least one line exist and that stock is sufficient, then `InvoiceService.save()` stores the invoice, generates its number, and creates the outgoing stock movements. **Consulter factures** opens screen 8 (list). |

### Screen 8 – Invoice view

| File | Description |
|---|---|
| `invoice_view.fxml` | Read-only display: invoice number and date, customer details, lines table, totals. Optional **Imprimer / Exporter PDF** buttons. A selector or list to open another invoice. |
| `InvoiceViewController.java` | Receives an `Invoice` (or its ID) from `SceneManager`, displays it, and triggers print or `PdfExporter` if enabled. |

### Shared style

| File | Description |
|---|---|
| `css/style.css` | Global stylesheet: colors, button styles, table appearance, error label (red text), dashboard cards, menu highlighting. Loaded in every scene by `SceneManager`. |

---

## 5. Model package (entities)

| File | Fields / purpose |
|---|---|
| `User.java` | `id`, `username`, `passwordHash`, `role`. |
| `Category.java` | `id`, `name`. |
| `Product.java` | `id`, `code`, `name`, `description`, `unitPrice`, `quantity`, `alertThreshold`, `category`. Exposes JavaFX properties for `TableView` binding. |
| `Customer.java` | `id`, `name`, `phone`, `email`, `address`. |
| `Supplier.java` | Same structure as `Customer`. |
| `StockMovement.java` | `id`, `product`, `type` (IN/OUT/ADJUSTMENT), `quantity`, `reason`, `date`, `user`. |
| `InventoryLine.java` | UI-only model: `product`, `theoreticalQty`, `physicalQty`, `difference` (computed), `reason`. |
| `Invoice.java` | `id`, `number`, `date`, `customer`, `lines`, `totalHT`, `vat`, `totalTTC`. |
| `InvoiceLine.java` | `product`, `quantity`, `unitPrice`, computed `lineTotal`. |

---

## 6. DAO package (database access)

Each DAO uses `DBConnection` and `PreparedStatement` (never string concatenation, to avoid SQL injection).

| File | Main methods |
|---|---|
| `UserDAO.java` | `findByUsername()`. |
| `ProductDAO.java` | `findAll()`, `search(keyword)`, `findLowStock()`, `insert()`, `update()`, `delete()`, `updateQuantity()`. |
| `CategoryDAO.java` | `findAll()`, `insert()`, `delete()`. |
| `CustomerDAO.java` | `findAll()`, `search()`, `insert()`, `update()`. |
| `SupplierDAO.java` | Same as `CustomerDAO`. |
| `StockMovementDAO.java` | `insert()`, `findAll()`, `findByProduct()`. |
| `InvoiceDAO.java` | `insert(invoice)` (header and lines in one transaction), `findAll()`, `findById()`, `nextNumber()`. |

---

## 7. Service package (business logic)

| File | Role |
|---|---|
| `AuthService.java` | Verifies credentials (compares password hashes, e.g. BCrypt/SHA-256) and returns the `User` or `null`. |
| `StockService.java` | Records movements, updates quantities transactionally, refuses negative stock, computes dashboard indicators. |
| `InventoryService.java` | Computes differences and applies inventory adjustments as `ADJUSTMENT` movements. |
| `InvoiceService.java` | Computes HT / VAT / TTC, checks stock availability, saves the invoice and triggers the outgoing movements. |

---

## 8. Util package

| File | Role |
|---|---|
| `DBConnection.java` | Provides the JDBC `Connection` (URL, user, password in one place). |
| `SceneManager.java` | Holds the primary `Stage`; loads an FXML, applies `style.css`, switches scenes, and passes data to the next controller. |
| `Session.java` | Static holder of the currently logged-in user. |
| `AlertUtil.java` | Helpers for information, error and confirmation dialogs. |
| `PdfExporter.java` | (Optional) Generates a PDF from an `Invoice`. |

---

## 9. Navigation flow

```
Login ──► Dashboard ──┬─► Products
                      ├─► Customers & Suppliers
                      ├─► Stock Movements
                      ├─► Inventory
                      └─► Invoicing ──► Invoice View
```

## 10. Suggested build order

1. `schema.sql`, `DBConnection`, models
2. Login (screen 1) with `AuthService` and `UserDAO`
3. Products (screen 3), because most other modules depend on it
4. Customers and suppliers (4)
5. Stock movements (5) and `StockService`
6. Inventory (6)
7. Invoicing (7) and invoice view (8)
8. Dashboard (2) last, since it aggregates data from every module