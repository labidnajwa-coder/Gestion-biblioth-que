package com.example.gestionbibliotheque.controller;

import com.example.gestionbibliotheque.model.Adherent;
import com.example.gestionbibliotheque.model.Utilisateur;
import com.example.gestionbibliotheque.service.AdherentService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Modality;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AdherentController {

    // Tableau des adhérents
    @FXML private TableView<Adherent> tableAdherents;
    @FXML private TableColumn<Adherent, String> colNumero;
    @FXML private TableColumn<Adherent, String> colNom;
    @FXML private TableColumn<Adherent, String> colPrenom;
    @FXML private TableColumn<Adherent, String> colEmail;
    @FXML private TableColumn<Adherent, String> colTelephone;
   // @FXML private TableColumn<Adherent, String> colAdresse;
    @FXML private TableColumn<Adherent, LocalDate> colDateInscription;
    @FXML private TableColumn<Adherent, LocalDate> colDateExpiration;
    @FXML private TableColumn<Adherent, String> colStatut;

    // Champs de recherche
    @FXML private TextField txtRecherche;
    @FXML private ComboBox<String> comboCritere;

    // Boutons d'actions
    @FXML private Button btnAjouter;
    @FXML private Button btnModifier;
    @FXML private Button btnSupprimer;
    @FXML private Button btnConsulter;
    @FXML private Button btnRechercher;
    @FXML private Button btnActualiser;
    @FXML private Button btnRenouvelerAdhesion;
    @FXML private Button btnImprimerCarte;

    // Formulaire
    @FXML private TextField txtNom;
    @FXML private TextField txtPrenom;
    @FXML private TextField txtEmail;
    @FXML private TextField txtTelephone;
    @FXML private TextArea txtAdresse;
    @FXML private DatePicker dateNaissance;
    @FXML private Button btnEnregistrer;
    @FXML private Button btnAnnuler;
    @FXML private Label lblTitreFormulaire;

    // Panneau formulaire
    @FXML private VBox paneFormulaire;

    private AdherentService adherentService;
    private ObservableList<Adherent> adherentsList;
    private Utilisateur utilisateurConnecte;
    private Adherent adherentSelectionne;
    private boolean modeModification = false;

    public void setUtilisateurConnecte(Utilisateur utilisateur) {
        this.utilisateurConnecte = utilisateur;
    }

    @FXML
    public void initialize() {
        adherentService = new AdherentService();
        adherentsList = FXCollections.observableArrayList();

        // Configuration du tableau
        setupTable();

        // Configuration des combos
        comboCritere.setItems(FXCollections.observableArrayList(
                "Tous", "Numéro", "Nom", "Prénom", "Email", "Téléphone"
        ));
        comboCritere.getSelectionModel().selectFirst();

        // Charger les données
        loadAdherents();

        // Écouteurs pour les boutons
        setupButtonHandlers(); // NOUVELLE MÉTHODE

        // Écouteurs
        tableAdherents.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    adherentSelectionne = newSelection;
                    updateButtonsState();
                    if (newSelection != null) {
                        loadAdherentDetails(newSelection);
                    }
                }
        );

        // Écouteur recherche
        txtRecherche.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.isEmpty()) {
                loadAdherents();
            }
        });

        // Initialiser état
        updateButtonsState();
        cacherFormulaire();
    }

    // AJOUTER CETTE MÉTHODE
    private void setupButtonHandlers() {
        // Recherche
        btnRechercher.setOnAction(e -> handleRechercher());

        // Actions principales
        btnAjouter.setOnAction(e -> handleAjouter());
        btnModifier.setOnAction(e -> handleModifier());
        btnSupprimer.setOnAction(e -> handleSupprimer());
        btnConsulter.setOnAction(e -> handleConsulter());
        btnRenouvelerAdhesion.setOnAction(e -> handleRenouvelerAdhesion());
        btnImprimerCarte.setOnAction(e -> handleImprimerCarte());
        btnActualiser.setOnAction(e -> handleActualiser());

        // Formulaire
        btnEnregistrer.setOnAction(e -> handleEnregistrer());
        btnAnnuler.setOnAction(e -> handleAnnuler());
    }


    private void setupTable() {
        colNumero.setCellValueFactory(new PropertyValueFactory<>("numeroAdherent"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        //colAdresse.setCellValueFactory(new PropertyValueFactory<>("adresse"));
        colDateInscription.setCellValueFactory(new PropertyValueFactory<>("dateInscription"));
        colDateExpiration.setCellValueFactory(new PropertyValueFactory<>("dateExpiration"));

        // Formatage des dates
        colDateInscription.setCellFactory(column -> new TableCell<Adherent, LocalDate>() {
            private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            @Override
            protected void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (empty || date == null) {
                    setText(null);
                } else {
                    setText(formatter.format(date));
                }
            }
        });

        colDateExpiration.setCellFactory(column -> new TableCell<Adherent, LocalDate>() {
            private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            @Override
            protected void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (empty || date == null) {
                    setText(null);
                } else {
                    setText(formatter.format(date));
                    if (date.isBefore(LocalDate.now())) {
                        setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                    } else if (date.isBefore(LocalDate.now().plusDays(30))) {
                        setStyle("-fx-text-fill: orange; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: green;");
                    }
                }
            }
        });

        // Colonne statut calculée
        colStatut.setCellFactory(column -> new TableCell<Adherent, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow().getItem() == null) {
                    setText(null);
                    setStyle("");
                } else {
                    Adherent adherent = (Adherent) getTableRow().getItem();
                    if (!adherent.isActif()) {
                        setText("INACTIF");
                        setStyle("-fx-text-fill: gray; -fx-font-weight: bold;");
                    } else if (adherent.getDateExpiration().isBefore(LocalDate.now())) {
                        setText("EXPIRÉ");
                        setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                    } else if (adherent.getDateExpiration().isBefore(LocalDate.now().plusDays(30))) {
                        setText("À RENOUVELER");
                        setStyle("-fx-text-fill: orange; -fx-font-weight: bold;");
                    } else if (adherent.getPenalitesImpayees() > 0) {
                        setText("PÉNALITÉS");
                        setStyle("-fx-text-fill: #ff6b6b; -fx-font-weight: bold;");
                    } else {
                        setText("ACTIF");
                        setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                    }
                }
            }
        });

        tableAdherents.setItems(adherentsList);
    }

    private void loadAdherents() {
        try {
            List<Adherent> adherents = adherentService.getAllAdherents();
            adherentsList.setAll(adherents);
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors du chargement des adhérents: " + e.getMessage());
        }
    }

    @FXML
    private void handleRechercher() {
        String critere = comboCritere.getValue();
        String valeur = txtRecherche.getText().trim();

        if (valeur.isEmpty() || critere.equals("Tous")) {
            loadAdherents();
            return;
        }

        try {
            List<Adherent> resultats = adherentService.rechercherAdherents(critere, valeur);
            adherentsList.setAll(resultats);

            if (resultats.isEmpty()) {
                showAlert(Alert.AlertType.INFORMATION, "Recherche", "Aucun adhérent trouvé");
            }
        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de la recherche: " + e.getMessage());
        }
    }

    @FXML
    private void handleAjouter() {
        modeModification = false;
        adherentSelectionne = null;
        clearForm();
        lblTitreFormulaire.setText("Nouvel Adhérent");
        afficherFormulaire();
        txtNom.requestFocus();
    }

    @FXML
    private void handleModifier() {
        if (adherentSelectionne != null) {
            modeModification = true;
            lblTitreFormulaire.setText("Modifier Adhérent");
            loadAdherentDetails(adherentSelectionne); // Charger les données
            afficherFormulaire();
            txtNom.requestFocus();
        }
    }

    @FXML
    private void handleSupprimer() {
        if (adherentSelectionne != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation de suppression");
            alert.setHeaderText("Supprimer l'adhérent");
            alert.setContentText("Êtes-vous sûr de vouloir supprimer " +
                    adherentSelectionne.getNomComplet() + " ?\n" +
                    "Cette action est irréversible.");

            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        boolean success = adherentService.supprimerAdherent(adherentSelectionne.getId());
                        if (success) {
                            showAlert(Alert.AlertType.INFORMATION, "Succès", "Adhérent supprimé avec succès");
                            loadAdherents();
                            clearForm();
                            cacherFormulaire();
                        } else {
                            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de supprimer l'adhérent");
                        }
                    } catch (Exception e) {
                        showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur: " + e.getMessage());
                    }
                }
            });
        }
    }

    @FXML
    private void handleConsulter() {
        if (adherentSelectionne != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/gestionbibliotheque/views/fiche_adherent.fxml"));
                Parent root = loader.load();

                FicheAdherentController controller = loader.getController();
                controller.setAdherent(adherentSelectionne);

                Stage stage = new Stage();
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.setScene(new Scene(root, 600, 700));
                stage.setTitle("Fiche Adhérent - " + adherentSelectionne.getNomComplet());
                stage.show();

            } catch (IOException e) {
                showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible d'ouvrir la fiche adhérent");
            }
        }
    }

    @FXML
    private void handleRenouvelerAdhesion() {
        if (adherentSelectionne != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Renouvellement d'adhésion");
            alert.setHeaderText("Renouveler l'adhésion de " + adherentSelectionne.getNomComplet());
            alert.setContentText("L'adhésion sera prolongée d'un an à partir d'aujourd'hui.");

            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        boolean success = adherentService.renouvelerAdhesion(adherentSelectionne.getId());
                        if (success) {
                            showAlert(Alert.AlertType.INFORMATION, "Succès", "Adhésion renouvelée avec succès");
                            loadAdherents();
                        } else {
                            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors du renouvellement");
                        }
                    } catch (Exception e) {
                        showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur: " + e.getMessage());
                    }
                }
            });
        }
    }

    @FXML
    private void handleImprimerCarte() {
        if (adherentSelectionne != null) {
            // Simuler impression
            showAlert(Alert.AlertType.INFORMATION, "Impression",
                    "Carte d'adhésion de " + adherentSelectionne.getNomComplet() + " envoyée à l'impression");
        }
    }

    @FXML
    private void handleEnregistrer() {
        if (!validerFormulaire()) {
            return;
        }

        try {
            if (!modeModification) {
                // Création d'un nouvel adhérent
                Adherent nouvelAdherent = new Adherent(
                        txtNom.getText(),
                        txtPrenom.getText(),
                        txtEmail.getText(),
                        txtTelephone.getText(),
                        txtAdresse.getText()
                );

                // Vérifier si l'email est unique
                Adherent existing = adherentService.getAdherentByEmail(txtEmail.getText());
                if (existing != null) {
                    showAlert(Alert.AlertType.ERROR, "Erreur",
                            "Cet email est déjà utilisé par un autre adhérent: " + existing.getNomComplet());
                    return;
                }

                // Appeler le service pour sauvegarder
                boolean success = adherentService.ajouterAdherent(nouvelAdherent);

                if (success) {
                    showAlert(Alert.AlertType.INFORMATION, "Succès",
                            "Adhérent créé avec succès\nNuméro: " + nouvelAdherent.getNumeroAdherent());
                    loadAdherents(); // Recharger la liste
                    clearForm();
                    cacherFormulaire();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de créer l'adhérent. L'email existe peut-être déjà.");
                }

            } else {
                // Modification d'un adhérent existant
                if (adherentSelectionne != null) {
                    adherentSelectionne.setNom(txtNom.getText());
                    adherentSelectionne.setPrenom(txtPrenom.getText());
                    adherentSelectionne.setEmail(txtEmail.getText());
                    adherentSelectionne.setTelephone(txtTelephone.getText());
                    adherentSelectionne.setAdresse(txtAdresse.getText());

                    boolean success = adherentService.modifierAdherent(adherentSelectionne);

                    if (success) {
                        showAlert(Alert.AlertType.INFORMATION, "Succès", "Adhérent modifié avec succès");
                        loadAdherents(); // Recharger la liste
                        cacherFormulaire();
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur lors de la modification");
                    }
                }
            }

        } catch (Exception e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur: " + e.getMessage());
            e.printStackTrace(); // Pour le débogage
        }
    }

    @FXML
    private void handleAnnuler() {
        cacherFormulaire();
        clearForm();
    }

    @FXML
    private void handleActualiser() {
        loadAdherents();
        showAlert(Alert.AlertType.INFORMATION, "Actualisation", "Liste actualisée");
    }

    private boolean validerFormulaire() {
        StringBuilder errors = new StringBuilder();

        if (txtNom.getText().isEmpty()) {
            errors.append("• Le nom est obligatoire\n");
        }
        if (txtPrenom.getText().isEmpty()) {
            errors.append("• Le prénom est obligatoire\n");
        }
        if (txtEmail.getText().isEmpty()) {
            errors.append("• L'email est obligatoire\n");
        } else if (!txtEmail.getText().matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
            errors.append("• Format d'email invalide\n");
        }
        if (txtTelephone.getText().isEmpty()) {
            errors.append("• Le téléphone est obligatoire\n");
        } else if (!txtTelephone.getText().matches("^[0-9+\\s\\-\\(\\)]{10,}$")) {
            errors.append("• Format de téléphone invalide\n");
        }

        if (errors.length() > 0) {
            showAlert(Alert.AlertType.ERROR, "Erreurs de validation", errors.toString());
            return false;
        }

        return true;
    }

    private void loadAdherentDetails(Adherent adherent) {
        txtNom.setText(adherent.getNom());
        txtPrenom.setText(adherent.getPrenom());
        txtEmail.setText(adherent.getEmail());
        txtTelephone.setText(adherent.getTelephone());
        txtAdresse.setText(adherent.getAdresse());
    }

    private void clearForm() {
        txtNom.clear();
        txtPrenom.clear();
        txtEmail.clear();
        txtTelephone.clear();
        txtAdresse.clear();
        dateNaissance.setValue(null);
    }

    private void afficherFormulaire() {
        paneFormulaire.setVisible(true);
        btnAjouter.setDisable(true);
        btnModifier.setDisable(true);
        btnSupprimer.setDisable(true);
        btnConsulter.setDisable(true);
    }

    private void cacherFormulaire() {
        paneFormulaire.setVisible(false);
        updateButtonsState();
    }

    private void updateButtonsState() {
        boolean hasSelection = adherentSelectionne != null;
        btnModifier.setDisable(!hasSelection);
        btnSupprimer.setDisable(!hasSelection);
        btnConsulter.setDisable(!hasSelection);
        btnRenouvelerAdhesion.setDisable(!hasSelection);
        btnImprimerCarte.setDisable(!hasSelection);
        btnAjouter.setDisable(false);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }

    private void showFicheAdherent(Adherent adherent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/gestionbibliotheque/views/fiche_adherent.fxml"));
            Parent root = loader.load();

            FicheAdherentController controller = loader.getController();
            controller.setAdherent(adherent);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root, 900, 700));
            stage.setTitle("Fiche Adhérent - " + adherent.getNumeroAdherent());
            stage.show();

        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible d'ouvrir la fiche adhérent");
        }
    }
}