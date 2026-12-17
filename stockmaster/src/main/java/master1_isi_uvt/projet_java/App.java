package master1_isi_uvt.projet_java;

import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import master1_isi_uvt.projet_java.model.Categorie;
import master1_isi_uvt.projet_java.model.Client;
import master1_isi_uvt.projet_java.model.Fournisseur;
import master1_isi_uvt.projet_java.model.Invoice;
import master1_isi_uvt.projet_java.model.InvoiceLine;
import master1_isi_uvt.projet_java.model.Produit;
import master1_isi_uvt.projet_java.model.StockMovement;
import master1_isi_uvt.projet_java.model.Utilisateur;
import master1_isi_uvt.projet_java.service.AuthService;
import master1_isi_uvt.projet_java.service.CategorieService;
import master1_isi_uvt.projet_java.service.ClientService;
import master1_isi_uvt.projet_java.service.FournisseurService;
import master1_isi_uvt.projet_java.service.InvoiceService;
import master1_isi_uvt.projet_java.service.ProduitService;
import master1_isi_uvt.projet_java.service.StockService;

public class App extends Application {

    private final CategorieService categorieService = new CategorieService();
    private final ProduitService produitService = new ProduitService();
    private final ClientService clientService = new ClientService();
    private final FournisseurService fournisseurService = new FournisseurService();
    private final StockService stockService = new StockService();
    private final InvoiceService invoiceService = new InvoiceService();
    private final AuthService authService = new AuthService();
    private final master1_isi_uvt.projet_java.dao.InvoiceDAO invoiceDAO = new master1_isi_uvt.projet_java.dao.InvoiceDAO();
    private Stage primaryStage;
    private Utilisateur currentUser;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        showLoginScene();
    }

    private void showLoginScene() {
        Label title = new Label("StockMaster — Login");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setMaxWidth(260);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(260);

        Label messageLabel = new Label();
        messageLabel.setStyle("-fx-text-fill: #b00020;");

        Button loginButton = new Button("Sign in");
        loginButton.setDefaultButton(true);

        loginButton.setOnAction(e -> {
            String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
            String password = passwordField.getText() == null ? "" : passwordField.getText();

            if (username.isEmpty() || password.isEmpty()) {
                messageLabel.setText("Please enter username and password.");
                return;
            }

            try {
                var user = authService.authenticate(username, password);
                if (user != null) {
                    currentUser = user;
                    showDashboardScene();
                } else {
                    messageLabel.setStyle("-fx-text-fill: #b00020;");
                    messageLabel.setText("Invalid username or password.");
                }
            } catch (Exception ex) {
                messageLabel.setStyle("-fx-text-fill: #b00020;");
                messageLabel.setText("Login error: " + ex.getMessage());
            }
        });

        VBox root = new VBox(12, title, usernameField, passwordField, loginButton, messageLabel);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(32));

        var iconUrl = App.class.getResource("/icon.png");
        if (iconUrl != null && primaryStage.getIcons().isEmpty()) {
            primaryStage.getIcons().add(new Image(iconUrl.toExternalForm()));
        }
        setSceneMaximized(root, "StockMaster");
        primaryStage.show();
    }

    private void showCategoriesScene() {
        Label title = new Label("Categories");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TableView<Categorie> table = new TableView<>();
        TableColumn<Categorie, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(60);

        TableColumn<Categorie, String> colLibelle = new TableColumn<>("Libelle");
        colLibelle.setCellValueFactory(new PropertyValueFactory<>("libelle"));
        colLibelle.setPrefWidth(200);

        TableColumn<Categorie, String> colDesc = new TableColumn<>("Description");
        colDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        colDesc.setPrefWidth(260);

        TableColumn<Categorie, Boolean> colActif = new TableColumn<>("Actif");
        colActif.setCellValueFactory(new PropertyValueFactory<>("actif"));
        colActif.setPrefWidth(70);

        table.getColumns().add(colId);
        table.getColumns().add(colLibelle);
        table.getColumns().add(colDesc);
        table.getColumns().add(colActif);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TextField searchField = new TextField();
        searchField.setPromptText("Rechercher categorie");
        TextField libelleField = new TextField();
        libelleField.setPromptText("Libelle");
        TextField descField = new TextField();
        descField.setPromptText("Description (optionnel)");
        CheckBox actifCheck = new CheckBox("Actif");
        actifCheck.setSelected(true);

        Button addButton = new Button("Ajouter");
        Button updateButton = new Button("Modifier");
        Button deactivateButton = new Button("Desactiver");
        Button searchButton = new Button("Rechercher");
        Button refreshButton = new Button("Rafraichir");

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldV, selected) -> {
            if (selected != null) {
                libelleField.setText(selected.getLibelle());
                descField.setText(selected.getDescription());
                actifCheck.setSelected(selected.isActif());
            }
        });

        addButton.setOnAction(e -> {
            try {
                categorieService.create(libelleField.getText(), descField.getText(), actifCheck.isSelected());
                libelleField.clear(); descField.clear(); actifCheck.setSelected(true);
                table.getSelectionModel().clearSelection();
                refreshCategorieTable(table);
            } catch (Exception ex) { showError("Erreur lors de l'ajout", ex.getMessage()); }
        });

        updateButton.setOnAction(e -> {
            Categorie selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) { showError("Selection", "Selectionnez une categorie a modifier."); return; }
            try {
                categorieService.update(selected.getId(), libelleField.getText(), descField.getText(), actifCheck.isSelected());
                refreshCategorieTable(table);
            } catch (Exception ex) { showError("Erreur modification", ex.getMessage()); }
        });

        deactivateButton.setOnAction(e -> {
            Categorie selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) { showError("Selection", "Selectionnez une categorie a desactiver."); return; }
            try {
                categorieService.deactivate(selected.getId());
                refreshCategorieTable(table);
            } catch (Exception ex) { showError("Erreur desactivation", ex.getMessage()); }
        });

        searchButton.setOnAction(e -> {
            try { table.getItems().setAll(categorieService.search(searchField.getText())); }
            catch (Exception ex) { showError("Erreur recherche", ex.getMessage()); }
        });
        refreshButton.setOnAction(e -> { searchField.clear(); refreshCategorieTable(table); });

        HBox form = new HBox(8, libelleField, descField, actifCheck, addButton, updateButton, deactivateButton);
        form.setAlignment(Pos.CENTER_LEFT);
        HBox searchBar = new HBox(8, searchField, searchButton, refreshButton);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        HBox nav = createNavBar("CATEGORIES");

        VBox root = new VBox(12, title, searchBar, table, form, nav);
        root.setPadding(new Insets(16));
        refreshCategorieTable(table);
        setSceneMaximized(root, "StockMaster - Categories");
    }

    private void refreshCategorieTable(TableView<Categorie> table) {
        try {
            table.getItems().setAll(categorieService.listAll());
        } catch (Exception ex) {
            showError("Erreur de chargement", ex.getMessage());
        }
    }

    private void showProductsScene() {
        Label title = new Label("Produits");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TableView<Produit> table = new TableView<>();
        TableColumn<Produit, String> colRef = new TableColumn<>("Ref.");
        colRef.setCellValueFactory(new PropertyValueFactory<>("reference"));
        TableColumn<Produit, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        TableColumn<Produit, String> colCat = new TableColumn<>("Categorie");
        colCat.setCellValueFactory(new PropertyValueFactory<>("categorieLibelle"));
        TableColumn<Produit, java.math.BigDecimal> colPa = new TableColumn<>("Prix achat");
        colPa.setCellValueFactory(new PropertyValueFactory<>("prixAchat"));
        TableColumn<Produit, java.math.BigDecimal> colPv = new TableColumn<>("Prix vente");
        colPv.setCellValueFactory(new PropertyValueFactory<>("prixVente"));
        TableColumn<Produit, Integer> colQte = new TableColumn<>("Stock");
        colQte.setCellValueFactory(new PropertyValueFactory<>("quantiteStock"));
        TableColumn<Produit, Integer> colSeuil = new TableColumn<>("Seuil");
        colSeuil.setCellValueFactory(new PropertyValueFactory<>("seuilAlerte"));
        TableColumn<Produit, Boolean> colActif = new TableColumn<>("Actif");
        colActif.setCellValueFactory(new PropertyValueFactory<>("actif"));
        table.getColumns().addAll(colRef, colNom, colCat, colPa, colPv, colQte, colSeuil, colActif);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TextField searchField = new TextField();
        searchField.setPromptText("Rechercher (ref/nom)");
        Button searchBtn = new Button("Rechercher");
        Button lowStockBtn = new Button("Stock faible");
        Button refreshButton = new Button("Rafraichir");

        TextField refField = new TextField(); refField.setPromptText("Reference"); refField.setPrefWidth(100);
        TextField nomField = new TextField(); nomField.setPromptText("Nom"); nomField.setPrefWidth(140);
        ComboBox<Categorie> catCombo = new ComboBox<>(); catCombo.setPromptText("Categorie"); catCombo.setPrefWidth(150);
        javafx.util.Callback<javafx.scene.control.ListView<Categorie>, javafx.scene.control.ListCell<Categorie>> catCellFactory = lv -> new javafx.scene.control.ListCell<>() {
            @Override protected void updateItem(Categorie item, boolean empty) { super.updateItem(item, empty); setText(empty || item == null ? null : item.getLibelle()); }
        };
        catCombo.setCellFactory(catCellFactory); catCombo.setButtonCell(catCellFactory.call(null));
        TextField descField = new TextField(); descField.setPromptText("Description"); descField.setPrefWidth(140);
        TextField paField = new TextField(); paField.setPromptText("P.achat"); paField.setPrefWidth(80);
        TextField pvField = new TextField(); pvField.setPromptText("P.vente"); pvField.setPrefWidth(80);
        TextField seuilField = new TextField(); seuilField.setPromptText("Seuil"); seuilField.setPrefWidth(70);
        CheckBox actifCheck = new CheckBox("Actif"); actifCheck.setSelected(true);
        Label info = new Label("Stock initial = 0 (ajouter via Mouvements de stock).");
        info.setStyle("-fx-font-size: 11px; -fx-text-fill: #555;");

        Button addButton = new Button("Ajouter");
        Button updateButton = new Button("Modifier");
        Button deactivateButton = new Button("Desactiver");
        Button detailButton = new Button("Voir fiche");

        Runnable loadCategories = () -> { try { catCombo.getItems().setAll(categorieService.listAll()); } catch (Exception ex) { showError("Erreur chargement categories", ex.getMessage()); } };
        loadCategories.run();

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldV, p) -> {
            if (p == null) return;
            refField.setText(p.getReference());
            nomField.setText(p.getNom());
            descField.setText(p.getDescription());
            paField.setText(p.getPrixAchat() == null ? "" : p.getPrixAchat().toPlainString());
            pvField.setText(p.getPrixVente() == null ? "" : p.getPrixVente().toPlainString());
            seuilField.setText(String.valueOf(p.getSeuilAlerte()));
            actifCheck.setSelected(p.isActif());
            for (Categorie c : catCombo.getItems()) { if (c.getId() != null && c.getId().equals(p.getIdCategorie())) { catCombo.setValue(c); break; } }
        });

        addButton.setOnAction(e -> {
            try {
                Categorie cat = catCombo.getValue();
                if (cat == null) { showError("Validation", "Selectionnez une categorie."); return; }
                produitService.create(refField.getText(), nomField.getText(), descField.getText(), cat.getId(),
                        new java.math.BigDecimal(paField.getText().trim()), new java.math.BigDecimal(pvField.getText().trim()),
                        Integer.parseInt(seuilField.getText().trim()), actifCheck.isSelected());
                refField.clear(); nomField.clear(); descField.clear(); paField.clear(); pvField.clear(); seuilField.clear(); actifCheck.setSelected(true);
                table.getSelectionModel().clearSelection();
                refreshProduitTable(table);
            } catch (NumberFormatException nfe) { showError("Validation", "Prix/seuil doivent etre numeriques."); }
            catch (Exception ex) { showError("Erreur lors de l'ajout", ex.getMessage()); }
        });

        updateButton.setOnAction(e -> {
            Produit selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) { showError("Selection", "Selectionnez un produit a modifier."); return; }
            try {
                Categorie cat = catCombo.getValue();
                if (cat == null) { showError("Validation", "Selectionnez une categorie."); return; }
                produitService.update(selected.getId(), refField.getText(), nomField.getText(), descField.getText(), cat.getId(),
                        new java.math.BigDecimal(paField.getText().trim()), new java.math.BigDecimal(pvField.getText().trim()),
                        Integer.parseInt(seuilField.getText().trim()), actifCheck.isSelected());
                refreshProduitTable(table);
            } catch (NumberFormatException nfe) { showError("Validation", "Prix/seuil doivent etre numeriques."); }
            catch (Exception ex) { showError("Erreur modification", ex.getMessage()); }
        });

        deactivateButton.setOnAction(e -> {
            Produit selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) { showError("Selection", "Selectionnez un produit a desactiver."); return; }
            try { produitService.deactivate(selected.getId()); refreshProduitTable(table); }
            catch (Exception ex) { showError("Erreur desactivation", ex.getMessage()); }
        });

        detailButton.setOnAction(e -> {
            Produit p = table.getSelectionModel().getSelectedItem();
            if (p == null) { showError("Selection", "Selectionnez un produit."); return; }
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setTitle("Fiche produit");
            a.setHeaderText(p.getNom() + " (" + p.getReference() + ")");
            a.setContentText("Categorie: " + p.getCategorieLibelle()
                    + "\nDescription: " + (p.getDescription() == null ? "-" : p.getDescription())
                    + "\nPrix achat: " + p.getPrixAchat() + "\nPrix vente: " + p.getPrixVente()
                    + "\nStock: " + p.getQuantiteStock() + "\nSeuil alerte: " + p.getSeuilAlerte()
                    + "\nActif: " + (p.isActif() ? "Oui" : "Non"));
            a.showAndWait();
        });

        searchBtn.setOnAction(e -> { try { table.getItems().setAll(produitService.search(searchField.getText())); } catch (Exception ex) { showError("Erreur recherche", ex.getMessage()); } });
        lowStockBtn.setOnAction(e -> { try { table.getItems().setAll(produitService.listLowStock()); } catch (Exception ex) { showError("Erreur", ex.getMessage()); } });
        refreshButton.setOnAction(e -> { searchField.clear(); refreshProduitTable(table); });

        HBox searchBar = new HBox(8, searchField, searchBtn, lowStockBtn, refreshButton);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        HBox form1 = new HBox(6, refField, nomField, catCombo, descField, paField, pvField);
        form1.setAlignment(Pos.CENTER_LEFT);
        HBox form2 = new HBox(6, seuilField, actifCheck, addButton, updateButton, deactivateButton, detailButton);
        form2.setAlignment(Pos.CENTER_LEFT);

        VBox root = new VBox(10, title, searchBar, table, form1, form2, info, createNavBar("PRODUITS"));
        root.setPadding(new Insets(16));
        refreshProduitTable(table);

        setSceneMaximized(root, "StockMaster - Produits");
    }

    private void showClientsSuppliersScene() {
        Label title = new Label("Clients & Fournisseurs");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Clients table
        Label clientsLbl = new Label("Clients");
        clientsLbl.setStyle("-fx-font-weight: bold;");
        TextField clientSearchField = new TextField();
        clientSearchField.setPromptText("Rechercher client (nom/tel/email)");
        Button clientSearchBtn = new Button("Rechercher");
        Button clientRefreshBtn = new Button("Rafraîchir");
        HBox clientSearchBar = new HBox(8, clientSearchField, clientSearchBtn, clientRefreshBtn);
        clientSearchBar.setAlignment(Pos.CENTER_LEFT);

        TableView<Client> clientsTable = new TableView<>();
        TableColumn<Client, Integer> cId = new TableColumn<>("ID");
        cId.setCellValueFactory(new PropertyValueFactory<>("id"));
        cId.setPrefWidth(50);
        TableColumn<Client, String> cNom = new TableColumn<>("Nom");
        cNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        TableColumn<Client, String> cTel = new TableColumn<>("Téléphone");
        cTel.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        TableColumn<Client, String> cEmail = new TableColumn<>("Email");
        cEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        TableColumn<Client, String> cAdr = new TableColumn<>("Adresse");
        cAdr.setCellValueFactory(new PropertyValueFactory<>("adresse"));
        clientsTable.getColumns().addAll(cId, cNom, cTel, cEmail, cAdr);
        clientsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        clientsTable.setPrefHeight(170);

        TextField clientNom = new TextField();
        clientNom.setPromptText("Nom client");
        TextField clientTel = new TextField();
        clientTel.setPromptText("Téléphone");
        TextField clientEmail = new TextField();
        clientEmail.setPromptText("Email");
        TextField clientAdr = new TextField();
        clientAdr.setPromptText("Adresse");
        Button addClientBtn = new Button("Ajouter");
        Button updateClientBtn = new Button("Modifier");
        Button detailClientBtn = new Button("Voir fiche");

        clientsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldV, sel) -> {
            if (sel != null) {
                clientNom.setText(sel.getNom());
                clientTel.setText(sel.getTelephone() == null ? "" : sel.getTelephone());
                clientEmail.setText(sel.getEmail() == null ? "" : sel.getEmail());
                clientAdr.setText(sel.getAdresse() == null ? "" : sel.getAdresse());
            }
        });

        addClientBtn.setOnAction(e -> {
            try {
                clientService.create(clientNom.getText(), clientTel.getText(), clientEmail.getText(), clientAdr.getText());
                clientNom.clear(); clientTel.clear(); clientEmail.clear(); clientAdr.clear();
                clientsTable.getSelectionModel().clearSelection();
                clientsTable.getItems().setAll(clientService.listAll());
            } catch (Exception ex) {
                showError("Erreur client", ex.getMessage());
            }
        });
        updateClientBtn.setOnAction(e -> {
            Client sel = clientsTable.getSelectionModel().getSelectedItem();
            if (sel == null) { showError("Sélection", "Sélectionnez un client à modifier."); return; }
            try {
                clientService.update(sel.getId(), clientNom.getText(), clientTel.getText(), clientEmail.getText(), clientAdr.getText());
                clientsTable.getItems().setAll(clientService.listAll());
            } catch (Exception ex) {
                showError("Erreur modification client", ex.getMessage());
            }
        });
        detailClientBtn.setOnAction(e -> {
            Client sel = clientsTable.getSelectionModel().getSelectedItem();
            if (sel == null) { showError("Sélection", "Sélectionnez un client."); return; }
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setTitle("Fiche Client");
            a.setHeaderText(sel.getNom() + " (ID #" + sel.getId() + ")");
            a.setContentText("Téléphone : " + (sel.getTelephone() == null ? "-" : sel.getTelephone())
                    + "\nEmail : " + (sel.getEmail() == null ? "-" : sel.getEmail())
                    + "\nAdresse : " + (sel.getAdresse() == null ? "-" : sel.getAdresse()));
            a.showAndWait();
        });
        clientSearchBtn.setOnAction(e -> {
            try { clientsTable.getItems().setAll(clientService.search(clientSearchField.getText())); }
            catch (Exception ex) { showError("Erreur recherche client", ex.getMessage()); }
        });
        clientRefreshBtn.setOnAction(e -> {
            clientSearchField.clear();
            try { clientsTable.getItems().setAll(clientService.listAll()); }
            catch (Exception ex) { showError("Erreur chargement", ex.getMessage()); }
        });
        HBox clientForm = new HBox(6, clientNom, clientTel, clientEmail, clientAdr, addClientBtn, updateClientBtn, detailClientBtn);
        clientForm.setAlignment(Pos.CENTER_LEFT);

        // Suppliers table
        Label suppLbl = new Label("Fournisseurs");
        suppLbl.setStyle("-fx-font-weight: bold;");
        TextField suppSearchField = new TextField();
        suppSearchField.setPromptText("Rechercher fournisseur (nom/tel/email)");
        Button suppSearchBtn = new Button("Rechercher");
        Button suppRefreshBtn = new Button("Rafraîchir");
        HBox suppSearchBar = new HBox(8, suppSearchField, suppSearchBtn, suppRefreshBtn);
        suppSearchBar.setAlignment(Pos.CENTER_LEFT);

        TableView<Fournisseur> suppTable = new TableView<>();
        TableColumn<Fournisseur, Integer> fId = new TableColumn<>("ID");
        fId.setCellValueFactory(new PropertyValueFactory<>("id"));
        fId.setPrefWidth(50);
        TableColumn<Fournisseur, String> fNom = new TableColumn<>("Nom");
        fNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        TableColumn<Fournisseur, String> fTel = new TableColumn<>("Téléphone");
        fTel.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        TableColumn<Fournisseur, String> fEmail = new TableColumn<>("Email");
        fEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        TableColumn<Fournisseur, String> fAdr = new TableColumn<>("Adresse");
        fAdr.setCellValueFactory(new PropertyValueFactory<>("adresse"));
        suppTable.getColumns().addAll(fId, fNom, fTel, fEmail, fAdr);
        suppTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        suppTable.setPrefHeight(170);

        TextField suppNom = new TextField();
        suppNom.setPromptText("Nom fournisseur");
        TextField suppTel = new TextField();
        suppTel.setPromptText("Téléphone");
        TextField suppEmail = new TextField();
        suppEmail.setPromptText("Email");
        TextField suppAdr = new TextField();
        suppAdr.setPromptText("Adresse");
        Button addSuppBtn = new Button("Ajouter");
        Button updateSuppBtn = new Button("Modifier");
        Button detailSuppBtn = new Button("Voir fiche");

        suppTable.getSelectionModel().selectedItemProperty().addListener((obs, oldV, sel) -> {
            if (sel != null) {
                suppNom.setText(sel.getNom());
                suppTel.setText(sel.getTelephone() == null ? "" : sel.getTelephone());
                suppEmail.setText(sel.getEmail() == null ? "" : sel.getEmail());
                suppAdr.setText(sel.getAdresse() == null ? "" : sel.getAdresse());
            }
        });

        addSuppBtn.setOnAction(e -> {
            try {
                fournisseurService.create(suppNom.getText(), suppTel.getText(), suppEmail.getText(), suppAdr.getText());
                suppNom.clear(); suppTel.clear(); suppEmail.clear(); suppAdr.clear();
                suppTable.getSelectionModel().clearSelection();
                suppTable.getItems().setAll(fournisseurService.listAll());
            } catch (Exception ex) {
                showError("Erreur fournisseur", ex.getMessage());
            }
        });
        updateSuppBtn.setOnAction(e -> {
            Fournisseur sel = suppTable.getSelectionModel().getSelectedItem();
            if (sel == null) { showError("Sélection", "Sélectionnez un fournisseur à modifier."); return; }
            try {
                fournisseurService.update(sel.getId(), suppNom.getText(), suppTel.getText(), suppEmail.getText(), suppAdr.getText());
                suppTable.getItems().setAll(fournisseurService.listAll());
            } catch (Exception ex) {
                showError("Erreur modification fournisseur", ex.getMessage());
            }
        });
        detailSuppBtn.setOnAction(e -> {
            Fournisseur sel = suppTable.getSelectionModel().getSelectedItem();
            if (sel == null) { showError("Sélection", "Sélectionnez un fournisseur."); return; }
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setTitle("Fiche Fournisseur");
            a.setHeaderText(sel.getNom() + " (ID #" + sel.getId() + ")");
            a.setContentText("Téléphone : " + (sel.getTelephone() == null ? "-" : sel.getTelephone())
                    + "\nEmail : " + (sel.getEmail() == null ? "-" : sel.getEmail())
                    + "\nAdresse : " + (sel.getAdresse() == null ? "-" : sel.getAdresse()));
            a.showAndWait();
        });
        suppSearchBtn.setOnAction(e -> {
            try { suppTable.getItems().setAll(fournisseurService.search(suppSearchField.getText())); }
            catch (Exception ex) { showError("Erreur recherche fournisseur", ex.getMessage()); }
        });
        suppRefreshBtn.setOnAction(e -> {
            suppSearchField.clear();
            try { suppTable.getItems().setAll(fournisseurService.listAll()); }
            catch (Exception ex) { showError("Erreur chargement", ex.getMessage()); }
        });
        HBox suppForm = new HBox(6, suppNom, suppTel, suppEmail, suppAdr, addSuppBtn, updateSuppBtn, detailSuppBtn);
        suppForm.setAlignment(Pos.CENTER_LEFT);

        VBox root = new VBox(8, title, clientsLbl, clientSearchBar, clientsTable, clientForm,
                suppLbl, suppSearchBar, suppTable, suppForm, createNavBar("CLIENTS"));
        root.setPadding(new Insets(16));

        try {
            clientsTable.getItems().setAll(clientService.listAll());
            suppTable.getItems().setAll(fournisseurService.listAll());
        } catch (Exception ex) {
            showError("Erreur de chargement", ex.getMessage());
        }

        setSceneMaximized(root, "StockMaster — Clients & Fournisseurs");
    }

    private void showStockMovementsScene() {
        Label title = new Label("Mouvements de stock");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        ComboBox<Produit> productCombo = new ComboBox<>();
        productCombo.setPromptText("Produit");
        productCombo.setPrefWidth(320);
        javafx.util.Callback<javafx.scene.control.ListView<Produit>, javafx.scene.control.ListCell<Produit>> prodCellFactory = lv -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Produit item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getReference() + " - " + item.getNom());
                }
            }
        };
        productCombo.setCellFactory(prodCellFactory);
        productCombo.setButtonCell(prodCellFactory.call(null));
        try {
            productCombo.getItems().setAll(produitService.listAll());
        } catch (Exception ex) {
            showError("Erreur chargement produits", ex.getMessage());
        }

        ComboBox<String> typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll("ENTREE", "SORTIE", "AJUSTEMENT");
        typeCombo.setValue("ENTREE");
        typeCombo.setPrefWidth(125);

        ComboBox<Fournisseur> supplierCombo = new ComboBox<>();
        supplierCombo.setPromptText("Fournisseur (optionnel)");
        supplierCombo.setPrefWidth(200);
        javafx.util.Callback<javafx.scene.control.ListView<Fournisseur>, javafx.scene.control.ListCell<Fournisseur>> suppCellFactory = lv -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Fournisseur item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNom());
            }
        };
        supplierCombo.setCellFactory(suppCellFactory);
        supplierCombo.setButtonCell(suppCellFactory.call(null));
        try {
            supplierCombo.getItems().setAll(fournisseurService.listAll());
        } catch (Exception ex) {
            showError("Erreur chargement fournisseurs", ex.getMessage());
        }

        TextField qtyField = new TextField();
        qtyField.setPromptText("Quantité (>0)");
        qtyField.setPrefWidth(100);

        TextField motifField = new TextField();
        motifField.setPromptText("Motif");
        motifField.setPrefWidth(190);

        CheckBox negAdjust = new CheckBox("Ajustement négatif");
        negAdjust.setDisable(true);
        typeCombo.setOnAction(e -> {
            String t = typeCombo.getValue();
            negAdjust.setDisable(!"AJUSTEMENT".equals(t));
            boolean isEntree = "ENTREE".equals(t);
            supplierCombo.setDisable(!isEntree);
            if (!isEntree) {
                supplierCombo.setValue(null);
            }
        });

        Button applyBtn = new Button("Enregistrer");
        Button reverseBtn = new Button("Annuler mouvement");
        Button refreshBtn = new Button("Rafraîchir");

        TableView<StockMovement> histTable = new TableView<>();
        TableColumn<StockMovement, Integer> hId = new TableColumn<>("ID");
        hId.setCellValueFactory(new PropertyValueFactory<>("id"));
        hId.setPrefWidth(45);
        TableColumn<StockMovement, String> hDate = new TableColumn<>("Date");
        hDate.setCellValueFactory(new PropertyValueFactory<>("dateMouvement"));
        hDate.setPrefWidth(150);
        TableColumn<StockMovement, String> hRef = new TableColumn<>("Réf");
        hRef.setCellValueFactory(new PropertyValueFactory<>("productRef"));
        hRef.setPrefWidth(80);
        TableColumn<StockMovement, String> hName = new TableColumn<>("Produit");
        hName.setCellValueFactory(new PropertyValueFactory<>("productName"));
        hName.setPrefWidth(150);
        TableColumn<StockMovement, String> hType = new TableColumn<>("Type");
        hType.setCellValueFactory(new PropertyValueFactory<>("typeMouvement"));
        hType.setPrefWidth(95);
        TableColumn<StockMovement, String> hSens = new TableColumn<>("Sens");
        hSens.setCellValueFactory(new PropertyValueFactory<>("sens"));
        hSens.setPrefWidth(45);
        TableColumn<StockMovement, Integer> hQty = new TableColumn<>("Qté");
        hQty.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        hQty.setPrefWidth(55);
        TableColumn<StockMovement, String> hSupp = new TableColumn<>("Fournisseur");
        hSupp.setCellValueFactory(new PropertyValueFactory<>("fournisseurNom"));
        hSupp.setPrefWidth(130);
        TableColumn<StockMovement, String> hMotif = new TableColumn<>("Motif");
        hMotif.setCellValueFactory(new PropertyValueFactory<>("motif"));
        hMotif.setPrefWidth(180);
        TableColumn<StockMovement, Boolean> hAnnule = new TableColumn<>("Annulé");
        hAnnule.setCellValueFactory(new PropertyValueFactory<>("annule"));
        hAnnule.setPrefWidth(60);
        histTable.getColumns().addAll(hId, hDate, hRef, hName, hType, hSens, hQty, hSupp, hMotif, hAnnule);
        histTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        Runnable refreshHist = () -> {
            try {
                histTable.getItems().setAll(stockService.listRecentMovements(100));
            } catch (Exception ex) {
                showError("Erreur historique", ex.getMessage());
            }
        };
        refreshHist.run();

        applyBtn.setOnAction(e -> {
            try {
                Produit p = productCombo.getValue();
                if (p == null) {
                    showError("Validation", "Sélectionnez un produit.");
                    return;
                }
                int qty = Integer.parseInt(qtyField.getText().trim());
                boolean neg = "AJUSTEMENT".equals(typeCombo.getValue()) && negAdjust.isSelected();
                Fournisseur supp = supplierCombo.getValue();
                Integer suppId = supp == null ? null : supp.getId();
                stockService.applyMovement(p.getId(), typeCombo.getValue(), qty, motifField.getText(), neg, suppId);
                qtyField.clear();
                motifField.clear();
                supplierCombo.setValue(null);
                refreshHist.run();
                productCombo.getItems().setAll(produitService.listAll());
            } catch (NumberFormatException nfe) {
                showError("Validation", "La quantité doit être un entier.");
            } catch (Exception ex) {
                showError("Erreur mouvement", ex.getMessage());
            }
        });

        reverseBtn.setOnAction(e -> {
            StockMovement sel = histTable.getSelectionModel().getSelectedItem();
            if (sel == null) {
                showError("Sélection", "Sélectionnez un mouvement à annuler.");
                return;
            }
            javafx.scene.control.TextInputDialog dialog = new javafx.scene.control.TextInputDialog();
            dialog.setTitle("Annulation / Contre-passation");
            dialog.setHeaderText("Annuler le mouvement #" + sel.getId() + " (" + sel.getTypeMouvement() + " " + sel.getSens() + sel.getQuantite() + ")");
            dialog.setContentText("Motif d'annulation :");
            dialog.showAndWait().ifPresent(reason -> {
                try {
                    stockService.reverseMovement(sel.getId(), reason);
                    refreshHist.run();
                    productCombo.getItems().setAll(produitService.listAll());
                } catch (Exception ex) {
                    showError("Erreur annulation", ex.getMessage());
                }
            });
        });

        refreshBtn.setOnAction(e -> refreshHist.run());

        HBox form1 = new HBox(8, productCombo, typeCombo, supplierCombo, qtyField);
        form1.setAlignment(Pos.CENTER_LEFT);
        HBox form2 = new HBox(8, motifField, negAdjust, applyBtn, reverseBtn, refreshBtn);
        form2.setAlignment(Pos.CENTER_LEFT);

        VBox root = new VBox(10, title, form1, form2, histTable, createNavBar("STOCK"));
        root.setPadding(new Insets(16));

        setSceneMaximized(root, "StockMaster — Mouvements de stock");
    }

    public static class InventoryRow {
        private final int productId;
        private final String reference;
        private final String nom;
        private final int quantiteTheorique;
        private final javafx.beans.property.SimpleStringProperty quantitePhysique;
        private final javafx.beans.property.SimpleIntegerProperty ecart;
        private final javafx.beans.property.SimpleStringProperty motif;

        public InventoryRow(Produit p) {
            this.productId = p.getId();
            this.reference = p.getReference();
            this.nom = p.getNom();
            this.quantiteTheorique = p.getQuantiteStock();
            this.quantitePhysique = new javafx.beans.property.SimpleStringProperty(String.valueOf(p.getQuantiteStock()));
            this.ecart = new javafx.beans.property.SimpleIntegerProperty(0);
            this.motif = new javafx.beans.property.SimpleStringProperty("");
        }

        public int getProductId() { return productId; }
        public String getReference() { return reference; }
        public String getNom() { return nom; }
        public int getQuantiteTheorique() { return quantiteTheorique; }
        public String getQuantitePhysique() { return quantitePhysique.get(); }
        public javafx.beans.property.SimpleStringProperty quantitePhysiqueProperty() { return quantitePhysique; }
        public void setQuantitePhysique(String val) {
            this.quantitePhysique.set(val);
            try {
                int phys = Integer.parseInt(val.trim());
                this.ecart.set(phys - quantiteTheorique);
            } catch (Exception ignored) {
                this.ecart.set(0);
            }
        }
        public int getEcart() { return ecart.get(); }
        public javafx.beans.property.SimpleIntegerProperty ecartProperty() { return ecart; }
        public String getMotif() { return motif.get(); }
        public javafx.beans.property.SimpleStringProperty motifProperty() { return motif; }
        public void setMotif(String m) { this.motif.set(m == null ? "" : m); }
    }

    private void showInventoryScene() {
        Label title = new Label("Inventaire physique");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Label hint = new Label("Double-cliquez sur « Qté physique » ou « Motif » pour saisir les valeurs par produit, puis validez.");
        hint.setStyle("-fx-font-size: 12px; -fx-text-fill: #555;");

        TableView<InventoryRow> table = new TableView<>();
        table.setEditable(true);

        TableColumn<InventoryRow, String> colRef = new TableColumn<>("Réf.");
        colRef.setCellValueFactory(new PropertyValueFactory<>("reference"));
        colRef.setPrefWidth(100);

        TableColumn<InventoryRow, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colNom.setPrefWidth(220);

        TableColumn<InventoryRow, Integer> colTheorique = new TableColumn<>("Qté théorique");
        colTheorique.setCellValueFactory(new PropertyValueFactory<>("quantiteTheorique"));
        colTheorique.setPrefWidth(110);

        TableColumn<InventoryRow, String> colPhys = new TableColumn<>("Qté physique");
        colPhys.setCellValueFactory(cellData -> cellData.getValue().quantitePhysiqueProperty());
        colPhys.setCellFactory(javafx.scene.control.cell.TextFieldTableCell.forTableColumn());
        colPhys.setOnEditCommit(ev -> {
            InventoryRow row = ev.getRowValue();
            try {
                int phys = Integer.parseInt(ev.getNewValue().trim());
                if (phys < 0) {
                    showError("Validation", "La quantité physique doit être >= 0.");
                    table.refresh();
                    return;
                }
                row.setQuantitePhysique(String.valueOf(phys));
                table.refresh();
            } catch (NumberFormatException nfe) {
                showError("Validation", "La quantité physique doit être un entier.");
                table.refresh();
            }
        });
        colPhys.setPrefWidth(110);

        TableColumn<InventoryRow, Number> colEcart = new TableColumn<>("Écart");
        colEcart.setCellValueFactory(cellData -> cellData.getValue().ecartProperty());
        colEcart.setPrefWidth(80);

        TableColumn<InventoryRow, String> colMotif = new TableColumn<>("Motif");
        colMotif.setCellValueFactory(cellData -> cellData.getValue().motifProperty());
        colMotif.setCellFactory(javafx.scene.control.cell.TextFieldTableCell.forTableColumn());
        colMotif.setOnEditCommit(ev -> ev.getRowValue().setMotif(ev.getNewValue()));
        colMotif.setPrefWidth(240);

        table.getColumns().addAll(colRef, colNom, colTheorique, colPhys, colEcart, colMotif);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        Runnable loadRows = () -> {
            try {
                java.util.List<InventoryRow> rows = new java.util.ArrayList<>();
                for (Produit p : produitService.listAll()) {
                    rows.add(new InventoryRow(p));
                }
                table.getItems().setAll(rows);
            } catch (Exception ex) {
                showError("Erreur de chargement", ex.getMessage());
            }
        };

        Button validateSelectedBtn = new Button("Valider ligne sélectionnée");
        Button validateAllBtn = new Button("Valider tous les écarts");
        Button refreshBtn = new Button("Rafraîchir");

        validateSelectedBtn.setOnAction(e -> {
            InventoryRow row = table.getSelectionModel().getSelectedItem();
            if (row == null) {
                showError("Validation", "Sélectionnez une ligne.");
                return;
            }
            if (row.getEcart() == 0) {
                showError("Info", "Aucun écart pour ce produit.");
                return;
            }
            if (row.getMotif() == null || row.getMotif().isBlank()) {
                showError("Validation", "Le motif est obligatoire pour " + row.getNom() + ".");
                return;
            }
            try {
                int ecart = row.getEcart();
                stockService.applyMovement(row.getProductId(), "AJUSTEMENT", Math.abs(ecart), row.getMotif(), ecart < 0);
                loadRows.run();
            } catch (Exception ex) {
                showError("Erreur ajustement", ex.getMessage());
            }
        });

        validateAllBtn.setOnAction(e -> {
            java.util.List<InventoryRow> toApply = new java.util.ArrayList<>();
            for (InventoryRow row : table.getItems()) {
                if (row.getEcart() != 0) {
                    if (row.getMotif() == null || row.getMotif().isBlank()) {
                        showError("Validation", "Le motif est obligatoire pour le produit en écart : " + row.getNom());
                        return;
                    }
                    toApply.add(row);
                }
            }
            if (toApply.isEmpty()) {
                showError("Info", "Aucun écart détecté dans le tableau.");
                return;
            }
            try {
                for (InventoryRow row : toApply) {
                    int ecart = row.getEcart();
                    stockService.applyMovement(row.getProductId(), "AJUSTEMENT", Math.abs(ecart), row.getMotif(), ecart < 0);
                }
                loadRows.run();
            } catch (Exception ex) {
                showError("Erreur ajustement", ex.getMessage());
            }
        });

        refreshBtn.setOnAction(e -> loadRows.run());

        HBox actions = new HBox(10, validateSelectedBtn, validateAllBtn, refreshBtn);
        actions.setAlignment(Pos.CENTER_LEFT);

        VBox root = new VBox(10, title, hint, table, actions, createNavBar("INVENTAIRE"));
        root.setPadding(new Insets(16));

        loadRows.run();

        setSceneMaximized(root, "StockMaster — Inventaire");
    }

    private void showInvoicingScene() {
        Label title = new Label("Facturation");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        ComboBox<Client> clientCombo = new ComboBox<>();
        clientCombo.setPromptText("Client");
        clientCombo.setPrefWidth(240);
        javafx.util.Callback<javafx.scene.control.ListView<Client>, javafx.scene.control.ListCell<Client>> clientCellFactory = lv -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Client item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getNom());
            }
        };
        clientCombo.setCellFactory(clientCellFactory);
        clientCombo.setButtonCell(clientCellFactory.call(null));
        try {
            clientCombo.getItems().setAll(clientService.listAll());
        } catch (Exception ex) {
            showError("Erreur chargement clients", ex.getMessage());
        }

        TextField productSearchField = new TextField();
        productSearchField.setPromptText("Rechercher produit (réf/nom)");
        productSearchField.setPrefWidth(190);

        ComboBox<Produit> productCombo = new ComboBox<>();
        productCombo.setPromptText("Produit");
        productCombo.setPrefWidth(260);
        javafx.util.Callback<javafx.scene.control.ListView<Produit>, javafx.scene.control.ListCell<Produit>> productCellFactory = lv -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Produit item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getReference() + " - " + item.getNom() + " (Stock: " + item.getQuantiteStock() + ")");
            }
        };
        productCombo.setCellFactory(productCellFactory);
        productCombo.setButtonCell(productCellFactory.call(null));
        java.util.List<Produit> allProducts = new java.util.ArrayList<>();
        try {
            allProducts.addAll(produitService.listAll());
            productCombo.getItems().setAll(allProducts);
        } catch (Exception ex) {
            showError("Erreur chargement produits", ex.getMessage());
        }
        productSearchField.textProperty().addListener((obs, oldV, newV) -> {
            String q = newV == null ? "" : newV.trim().toLowerCase();
            if (q.isEmpty()) {
                productCombo.getItems().setAll(allProducts);
            } else {
                java.util.List<Produit> filtered = new java.util.ArrayList<>();
                for (Produit p : allProducts) {
                    String ref = p.getReference() == null ? "" : p.getReference().toLowerCase();
                    String nom = p.getNom() == null ? "" : p.getNom().toLowerCase();
                    if (ref.contains(q) || nom.contains(q)) {
                        filtered.add(p);
                    }
                }
                productCombo.getItems().setAll(filtered);
                if (!filtered.isEmpty()) {
                    productCombo.setValue(filtered.get(0));
                }
            }
        });

        TextField qtyField = new TextField();
        qtyField.setPromptText("Qté");
        qtyField.setPrefWidth(70);

        Button addLineBtn = new Button("Ajouter ligne");
        TableView<InvoiceLine> linesTable = new TableView<>();
        TableColumn<InvoiceLine, String> lProd = new TableColumn<>("Produit");
        lProd.setCellValueFactory(new PropertyValueFactory<>("productName"));
        lProd.setPrefWidth(240);
        TableColumn<InvoiceLine, Integer> lQty = new TableColumn<>("Qté");
        lQty.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        lQty.setPrefWidth(60);
        TableColumn<InvoiceLine, java.math.BigDecimal> lPrice = new TableColumn<>("Prix unit.");
        lPrice.setCellValueFactory(new PropertyValueFactory<>("prixUnitaire"));
        lPrice.setPrefWidth(100);
        TableColumn<InvoiceLine, java.math.BigDecimal> lAmt = new TableColumn<>("Montant");
        lAmt.setCellValueFactory(new PropertyValueFactory<>("montantLigne"));
        lAmt.setPrefWidth(100);
        linesTable.getColumns().addAll(lProd, lQty, lPrice, lAmt);
        linesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        Label totalsLbl = new Label("Total HT: 0.00 | TVA (19%): 0.00 | TTC: 0.00");

        Runnable recalcTotals = () -> {
            java.math.BigDecimal ht = java.math.BigDecimal.ZERO;
            for (InvoiceLine l : linesTable.getItems()) {
                if (l.getMontantLigne() != null) ht = ht.add(l.getMontantLigne());
            }
            java.math.BigDecimal tva = ht.multiply(new java.math.BigDecimal("0.19")).setScale(2, java.math.RoundingMode.HALF_UP);
            java.math.BigDecimal ttc = ht.add(tva).setScale(2, java.math.RoundingMode.HALF_UP);
            totalsLbl.setText("Total HT: " + ht.setScale(2, java.math.RoundingMode.HALF_UP) + " | TVA (19%): " + tva + " | TTC: " + ttc);
        };

        addLineBtn.setOnAction(e -> {
            try {
                Produit p = productCombo.getValue();
                if (p == null) {
                    showError("Validation", "Sélectionnez un produit.");
                    return;
                }
                int q = Integer.parseInt(qtyField.getText().trim());
                if (q <= 0) throw new IllegalArgumentException("Qté doit être > 0.");
                InvoiceLine line = new InvoiceLine();
                line.setProductId(p.getId());
                line.setProductName(p.getNom() + " (" + p.getReference() + ")");
                line.setQuantite(q);
                line.setPrixUnitaire(p.getPrixVente());
                line.setMontantLigne(p.getPrixVente().multiply(java.math.BigDecimal.valueOf(q)).setScale(2, java.math.RoundingMode.HALF_UP));
                linesTable.getItems().add(line);
                qtyField.clear();
                recalcTotals.run();
            } catch (NumberFormatException nfe) {
                showError("Validation", "Quantité invalide.");
            } catch (Exception ex) {
                showError("Erreur", ex.getMessage());
            }
        });

        Button removeLineBtn = new Button("Retirer ligne");
        removeLineBtn.setOnAction(e -> {
            InvoiceLine sel = linesTable.getSelectionModel().getSelectedItem();
            if (sel != null) {
                linesTable.getItems().remove(sel);
                recalcTotals.run();
            }
        });

        Button validateBtn = new Button("Valider facture");
        validateBtn.setOnAction(e -> {
            try {
                Client cl = clientCombo.getValue();
                if (cl == null) {
                    showError("Validation", "Sélectionnez un client.");
                    return;
                }
                if (linesTable.getItems().isEmpty()) {
                    showError("Validation", "Ajoutez au moins une ligne.");
                    return;
                }
                invoiceService.validateAndSave(cl.getId(), new java.util.ArrayList<>(linesTable.getItems()));
                linesTable.getItems().clear();
                recalcTotals.run();
                showError("Succès", "Facture validée et enregistrée.");
            } catch (Exception ex) {
                showError("Erreur validation facture", ex.getMessage());
            }
        });

        Button viewInvoicesBtn = new Button("Voir factures");
        viewInvoicesBtn.setOnAction(e -> showInvoicesListScene());

        HBox form = new HBox(8, clientCombo, productSearchField, productCombo, qtyField, addLineBtn, removeLineBtn);
        form.setAlignment(Pos.CENTER_LEFT);
        HBox actions = new HBox(8, validateBtn, viewInvoicesBtn);
        actions.setAlignment(Pos.CENTER_LEFT);

        VBox root = new VBox(12, title, form, linesTable, totalsLbl, actions, createNavBar("FACTURATION"));
        root.setPadding(new Insets(16));

        setSceneMaximized(root, "StockMaster — Facturation");
    }

    private void showInvoicesListScene() {
        Label title = new Label("Factures");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        TableView<Invoice> table = new TableView<>();
        TableColumn<Invoice, String> cNum = new TableColumn<>("Numéro");
        cNum.setCellValueFactory(new PropertyValueFactory<>("numeroFacture"));
        TableColumn<Invoice, String> cDate = new TableColumn<>("Date");
        cDate.setCellValueFactory(new PropertyValueFactory<>("dateFacture"));
        TableColumn<Invoice, String> cClient = new TableColumn<>("Client");
        cClient.setCellValueFactory(new PropertyValueFactory<>("clientName"));
        TableColumn<Invoice, java.math.BigDecimal> cTtc = new TableColumn<>("Total TTC");
        cTtc.setCellValueFactory(new PropertyValueFactory<>("totalTtc"));
        TableColumn<Invoice, String> cStat = new TableColumn<>("Statut");
        cStat.setCellValueFactory(new PropertyValueFactory<>("statut"));
        table.getColumns().addAll(cNum, cDate, cClient, cTtc, cStat);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        try {
            table.getItems().setAll(invoiceDAO.findAllSummaries());
        } catch (Exception ex) {
            showError("Erreur", ex.getMessage());
        }
        Button viewDetailBtn = new Button("Voir détail");
        viewDetailBtn.setOnAction(e -> {
            Invoice sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) {
                showError("Sélection", "Sélectionnez une facture.");
                return;
            }
            showInvoiceDetailScene(sel.getId());
        });
        Button backBtn = new Button("Retour facturation");
        backBtn.setOnAction(e -> showInvoicingScene());
        HBox actions = new HBox(8, viewDetailBtn, backBtn);
        VBox root = new VBox(12, title, table, actions);
        root.setPadding(new Insets(16));
        setSceneMaximized(root, "StockMaster — Factures");
    }

    private void showInvoiceDetailScene(int invoiceId) {
        try {
            Invoice inv = invoiceDAO.findByIdWithLines(invoiceId);
            if (inv == null) {
                showError("Erreur", "Facture introuvable.");
                return;
            }
            Label title = new Label("Détail facture — " + inv.getNumeroFacture());
            title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
            Label meta = new Label("Date: " + inv.getDateFacture() + " | Client: " + inv.getClientName() + " | Statut: " + inv.getStatut());
            TableView<InvoiceLine> table = new TableView<>();
            TableColumn<InvoiceLine, String> cRef = new TableColumn<>("Réf");
            cRef.setCellValueFactory(new PropertyValueFactory<>("productRef"));
            TableColumn<InvoiceLine, String> cName = new TableColumn<>("Produit");
            cName.setCellValueFactory(new PropertyValueFactory<>("productName"));
            TableColumn<InvoiceLine, Integer> cQty = new TableColumn<>("Qté");
            cQty.setCellValueFactory(new PropertyValueFactory<>("quantite"));
            TableColumn<InvoiceLine, java.math.BigDecimal> cPu = new TableColumn<>("Prix unit.");
            cPu.setCellValueFactory(new PropertyValueFactory<>("prixUnitaire"));
            TableColumn<InvoiceLine, java.math.BigDecimal> cAmt = new TableColumn<>("Montant");
            cAmt.setCellValueFactory(new PropertyValueFactory<>("montantLigne"));
            table.getColumns().addAll(cRef, cName, cQty, cPu, cAmt);
            table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
            table.getItems().setAll(inv.getLines());
            Label totals = new Label("Total HT: " + inv.getTotalHt() + " | TVA: " + inv.getMontantTva() + " | TTC: " + inv.getTotalTtc());
            Button printBtn = new Button("Imprimer");
            Button exportBtn = new Button("Exporter (.txt)");
            Button backBtn = new Button("Retour liste");
            backBtn.setOnAction(e -> showInvoicesListScene());

            printBtn.setOnAction(e -> {
                javafx.print.PrinterJob job = javafx.print.PrinterJob.createPrinterJob();
                if (job == null) {
                    showError("Impression", "Aucune imprimante disponible.");
                    return;
                }
                if (job.showPrintDialog(primaryStage)) {
                    VBox printable = new VBox(8);
                    printable.setPadding(new Insets(20));
                    Label pTitle = new Label("FACTURE " + inv.getNumeroFacture());
                    pTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
                    printable.getChildren().addAll(
                            pTitle,
                            new Label("Date : " + inv.getDateFacture()),
                            new Label("Client : " + inv.getClientName()),
                            new Label("Statut : " + inv.getStatut()),
                            new Label("------------------------------------------------------------")
                    );
                    for (InvoiceLine l : inv.getLines()) {
                        printable.getChildren().add(new Label(
                                l.getProductRef() + " | " + l.getProductName()
                                        + " | Qté: " + l.getQuantite()
                                        + " | PU: " + l.getPrixUnitaire()
                                        + " | Montant: " + l.getMontantLigne()
                        ));
                    }
                    printable.getChildren().addAll(
                            new Label("------------------------------------------------------------"),
                            new Label("Total HT : " + inv.getTotalHt()),
                            new Label("TVA : " + inv.getMontantTva()),
                            new Label("Total TTC : " + inv.getTotalTtc())
                    );
                    boolean ok = job.printPage(printable);
                    if (ok) {
                        job.endJob();
                    } else {
                        showError("Impression", "Échec de l'impression.");
                    }
                }
            });

            exportBtn.setOnAction(e -> {
                javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
                fc.setTitle("Exporter la facture");
                fc.setInitialFileName(inv.getNumeroFacture() + ".txt");
                fc.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("Fichier texte (*.txt)", "*.txt"));
                java.io.File file = fc.showSaveDialog(primaryStage);
                if (file != null) {
                    try {
                        StringBuilder sb = new StringBuilder();
                        sb.append("============================================================\n");
                        sb.append("STOCKMASTER - FACTURE ").append(inv.getNumeroFacture()).append("\n");
                        sb.append("============================================================\n");
                        sb.append("Date   : ").append(inv.getDateFacture()).append("\n");
                        sb.append("Client : ").append(inv.getClientName()).append("\n");
                        sb.append("Statut : ").append(inv.getStatut()).append("\n");
                        sb.append("------------------------------------------------------------\n");
                        sb.append(String.format("%-12s %-25s %6s %10s %10s%n", "Réf", "Produit", "Qté", "PU", "Montant"));
                        sb.append("------------------------------------------------------------\n");
                        for (InvoiceLine l : inv.getLines()) {
                            sb.append(String.format("%-12s %-25s %6d %10s %10s%n",
                                    l.getProductRef(), l.getProductName(), l.getQuantite(),
                                    l.getPrixUnitaire(), l.getMontantLigne()));
                        }
                        sb.append("------------------------------------------------------------\n");
                        sb.append("Total HT  : ").append(inv.getTotalHt()).append("\n");
                        sb.append("TVA       : ").append(inv.getMontantTva()).append("\n");
                        sb.append("Total TTC : ").append(inv.getTotalTtc()).append("\n");
                        java.nio.file.Files.writeString(file.toPath(), sb.toString(), java.nio.charset.StandardCharsets.UTF_8);
                        Alert okAlert = new Alert(Alert.AlertType.INFORMATION);
                        okAlert.setTitle("Export");
                        okAlert.setHeaderText("Facture exportée");
                        okAlert.setContentText("Fichier enregistré : " + file.getAbsolutePath());
                        okAlert.showAndWait();
                    } catch (Exception ex) {
                        showError("Erreur export", ex.getMessage());
                    }
                }
            });

            HBox actions = new HBox(8, printBtn, exportBtn, backBtn);
            VBox root = new VBox(12, title, meta, table, totals, actions);
            root.setPadding(new Insets(16));
            setSceneMaximized(root, "StockMaster — Détail facture");
        } catch (Exception ex) {
            showError("Erreur", ex.getMessage());
        }
    }

    private void showDashboardScene() {
        Label title = new Label("Tableau de bord");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label userInfo = new Label(currentUser == null ? ""
                : "Utilisateur connecté : " + currentUser.getLogin() + " (" + currentUser.getRole() + ")");
        userInfo.setStyle("-fx-font-size: 12px; -fx-text-fill: #555;");

        Label kpiProducts = new Label("Produits actifs: ...");
        Label kpiClients = new Label("Clients: ...");
        Label kpiInvoices = new Label("Factures: ...");
        kpiProducts.setStyle("-fx-font-size: 14px;");
        kpiClients.setStyle("-fx-font-size: 14px;");
        kpiInvoices.setStyle("-fx-font-size: 14px;");

        try {
            kpiProducts.setText("Produits actifs: " + new master1_isi_uvt.projet_java.dao.ProduitDAO().countActive());
            kpiClients.setText("Clients: " + clientService.listAll().size());
            kpiInvoices.setText("Factures: " + invoiceDAO.countAll());
        } catch (Exception ex) {
            showError("Erreur chargement indicateurs", ex.getMessage());
        }

        // Total sales over chosen period (4.10)
        javafx.scene.control.DatePicker fromDate = new javafx.scene.control.DatePicker(java.time.LocalDate.now().withDayOfMonth(1));
        javafx.scene.control.DatePicker toDate = new javafx.scene.control.DatePicker(java.time.LocalDate.now());
        Button calcSalesBtn = new Button("Calculer CA");
        Label kpiSalesPeriod = new Label("Chiffre d'affaires (TTC) : ...");
        kpiSalesPeriod.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        Runnable updateSales = () -> {
            java.time.LocalDate d1 = fromDate.getValue();
            java.time.LocalDate d2 = toDate.getValue();
            if (d1 == null || d2 == null || d1.isAfter(d2)) {
                showError("Période invalide", "Vérifiez les dates de début et de fin.");
                return;
            }
            try {
                java.math.BigDecimal total = invoiceDAO.sumSalesBetween(d1.atStartOfDay(), d2.atTime(23, 59, 59));
                kpiSalesPeriod.setText("Chiffre d'affaires (TTC) du " + d1 + " au " + d2 + " : " + total + " DT");
            } catch (Exception ex) {
                showError("Erreur calcul CA", ex.getMessage());
            }
        };
        calcSalesBtn.setOnAction(e -> updateSales.run());
        updateSales.run();
        HBox salesBar = new HBox(8, new Label("Du:"), fromDate, new Label("Au:"), toDate, calcSalesBtn, kpiSalesPeriod);
        salesBar.setAlignment(Pos.CENTER_LEFT);

        Label lowStockTitle = new Label("Produits en stock faible (≤ seuil):");
        lowStockTitle.setStyle("-fx-font-weight: bold;");
        TableView<Produit> lowTable = new TableView<>();
        TableColumn<Produit, String> lsRef = new TableColumn<>("Réf");
        lsRef.setCellValueFactory(new PropertyValueFactory<>("reference"));
        TableColumn<Produit, String> lsNom = new TableColumn<>("Nom");
        lsNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        TableColumn<Produit, Integer> lsQte = new TableColumn<>("Stock");
        lsQte.setCellValueFactory(new PropertyValueFactory<>("quantiteStock"));
        TableColumn<Produit, Integer> lsSeuil = new TableColumn<>("Seuil");
        lsSeuil.setCellValueFactory(new PropertyValueFactory<>("seuilAlerte"));
        lowTable.getColumns().addAll(lsRef, lsNom, lsQte, lsSeuil);
        lowTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        lowTable.setPrefHeight(160);
        try {
            lowTable.getItems().setAll(new master1_isi_uvt.projet_java.dao.ProduitDAO().findLowStock());
        } catch (Exception ex) {
            showError("Erreur stock faible", ex.getMessage());
        }

        // Compact charts: PieChart (products by category) & BarChart (movements by type)
        javafx.scene.chart.PieChart categoryChart = new javafx.scene.chart.PieChart();
        categoryChart.setTitle("Produits actifs par catégorie");
        categoryChart.setLegendVisible(true);
        categoryChart.setPrefSize(450, 230);

        javafx.scene.chart.CategoryAxis xAxis = new javafx.scene.chart.CategoryAxis();
        javafx.scene.chart.NumberAxis yAxis = new javafx.scene.chart.NumberAxis();
        javafx.scene.chart.BarChart<String, Number> movementChart = new javafx.scene.chart.BarChart<>(xAxis, yAxis);
        movementChart.setTitle("Mouvements récents (quantités par type)");
        movementChart.setLegendVisible(false);
        movementChart.setPrefSize(450, 230);

        try {
            java.util.Map<String, Integer> catCounts = new java.util.LinkedHashMap<>();
            for (Produit p : produitService.listAll()) {
                if (p.isActif()) {
                    String catName = p.getCategorieLibelle() == null ? "Sans catégorie" : p.getCategorieLibelle();
                    catCounts.merge(catName, 1, Integer::sum);
                }
            }
            for (var entry : catCounts.entrySet()) {
                categoryChart.getData().add(new javafx.scene.chart.PieChart.Data(
                        entry.getKey() + " (" + entry.getValue() + ")", entry.getValue()));
            }

            java.util.Map<String, Integer> mvtTotals = new java.util.LinkedHashMap<>();
            mvtTotals.put("ENTREE", 0);
            mvtTotals.put("SORTIE", 0);
            mvtTotals.put("AJUSTEMENT", 0);
            for (StockMovement m : stockService.listRecentMovements(100)) {
                if (!m.isAnnule() && m.getTypeMouvement() != null) {
                    mvtTotals.merge(m.getTypeMouvement(), m.getQuantite(), Integer::sum);
                }
            }
            javafx.scene.chart.XYChart.Series<String, Number> series = new javafx.scene.chart.XYChart.Series<>();
            for (var entry : mvtTotals.entrySet()) {
                series.getData().add(new javafx.scene.chart.XYChart.Data<>(entry.getKey(), entry.getValue()));
            }
            movementChart.getData().add(series);
        } catch (Exception ex) {
            showError("Erreur chargement graphiques", ex.getMessage());
        }

        HBox chartsRow = new HBox(16, categoryChart, movementChart);
        chartsRow.setAlignment(Pos.CENTER_LEFT);

        VBox root = new VBox(10, title, userInfo, kpiProducts, kpiClients, kpiInvoices, salesBar,
                chartsRow, lowStockTitle, lowTable, createNavBar("DASHBOARD"));
        root.setPadding(new Insets(16));

        setSceneMaximized(root, "StockMaster — Tableau de bord");
    }

    private void refreshProduitTableForInventory(TableView<Produit> table) {
        try {
            table.getItems().setAll(produitService.listAll());
        } catch (Exception ex) {
            showError("Erreur de chargement", ex.getMessage());
        }
    }

    private void refreshProduitTable(TableView<Produit> table) {
        try {
            table.getItems().setAll(produitService.listAll());
        } catch (Exception ex) {
            showError("Erreur de chargement", ex.getMessage());
        }
    }

    private Button createLogoutButton() {
        Button b = new Button("Déconnexion");
        b.setStyle("-fx-background-color: #c62828; -fx-text-fill: white; -fx-font-weight: bold;");
        return b;
    }

    private void confirmLogout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Déconnexion");
        alert.setHeaderText("Confirmer la déconnexion");
        alert.setContentText("Voulez-vous vraiment quitter l'application ?");
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                currentUser = null;
                showLoginScene();
            }
        });
    }

    private void setSceneMaximized(javafx.scene.Parent root, String title) {
        primaryStage.setTitle(title);
        if (primaryStage.getScene() == null) {
            primaryStage.setScene(new Scene(root, 1200, 750));
        } else {
            primaryStage.getScene().setRoot(root);
        }
        primaryStage.setResizable(true);
        primaryStage.setMaximized(true);
    }

    private HBox createNavBar(String activeSection) {
        Button dashBtn = new Button("Tableau de bord");
        Button catBtn = new Button("Catégories");
        Button prodBtn = new Button("Produits");
        Button clientsBtn = new Button("Clients & Fournisseurs");
        Button stockBtn = new Button("Mouvements stock");
        Button invBtn = new Button("Inventaire");
        Button facBtn = new Button("Facturation");
        Button logoutBtn = createLogoutButton();

        dashBtn.setOnAction(e -> showDashboardScene());
        catBtn.setOnAction(e -> showCategoriesScene());
        prodBtn.setOnAction(e -> showProductsScene());
        clientsBtn.setOnAction(e -> showClientsSuppliersScene());
        stockBtn.setOnAction(e -> showStockMovementsScene());
        invBtn.setOnAction(e -> showInventoryScene());
        facBtn.setOnAction(e -> showInvoicingScene());
        logoutBtn.setOnAction(e -> confirmLogout());

        java.util.Map<String, Button> map = java.util.Map.of(
                "DASHBOARD", dashBtn,
                "CATEGORIES", catBtn,
                "PRODUITS", prodBtn,
                "CLIENTS", clientsBtn,
                "STOCK", stockBtn,
                "INVENTAIRE", invBtn,
                "FACTURATION", facBtn
        );
        Button active = map.get(activeSection);
        if (active != null) {
            active.setDisable(true);
            active.setStyle("-fx-font-weight: bold;");
        }

        HBox nav = new HBox(8, dashBtn, catBtn, prodBtn, clientsBtn, stockBtn, invBtn, facBtn, logoutBtn);
        nav.setAlignment(Pos.CENTER_LEFT);
        return nav;
    }

    private void showError(String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("StockMaster");
        alert.setHeaderText(header);
        alert.setContentText(content == null ? "Erreur inconnue" : content);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
