package helpdesk.controller;

import helpdesk.exceptions.BusinessException;
import helpdesk.model.Technicien;
import helpdesk.services.TechnicienService;
import helpdesk.utils.SceneManager;
import helpdesk.utils.ServiceFactory;
import javafx.application.Platform;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class GestionTechniciensController {

    private final TechnicienService technicienService = ServiceFactory.techniciens();

    // nombre d'incidents affectes par technicien, calcule une fois a chaque rafraichissement
    private final Map<Integer, Integer> nbIncidents = new HashMap<>();

    @FXML private TableView<Technicien> tableTechniciens;
    @FXML private TableColumn<Technicien, Integer> colId;
    @FXML private TableColumn<Technicien, String> colNom;
    @FXML private TableColumn<Technicien, String> colEmail;
    @FXML private TableColumn<Technicien, String> colSpecialite;
    @FXML private TableColumn<Technicien, Integer> colNbIncidents;

    @FXML private Button boutonModifier;
    @FXML private Button boutonSupprimer;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()).asObject());
        colNom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNom()));
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        colSpecialite.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSpecialite()));
        colNbIncidents.setCellValueFactory(c ->
                new SimpleIntegerProperty(nbIncidents.getOrDefault(c.getValue().getId(), 0)).asObject());

        boutonModifier.disableProperty().bind(tableTechniciens.getSelectionModel().selectedItemProperty().isNull());
        boutonSupprimer.disableProperty().bind(tableTechniciens.getSelectionModel().selectedItemProperty().isNull());

        // les donnees sont lues dans la base une fois la fenetre affichee
        Platform.runLater(this::rafraichir);
    }

    @FXML
    private void ajouterTechnicien() {
        ouvrirFormulaire(null);
    }

    @FXML
    private void modifierTechnicien() {
        Technicien choisi = tableTechniciens.getSelectionModel().getSelectedItem();
        if (choisi == null) {
            return;
        }
        ouvrirFormulaire(choisi);
    }

    @FXML
    private void supprimerTechnicien() {
        Technicien choisi = tableTechniciens.getSelectionModel().getSelectedItem();
        if (choisi == null) {
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Suppression");
        confirmation.setHeaderText("Supprimer le technicien " + choisi.getNom() + " ?");
        confirmation.setContentText("Cette action est définitive.");
        Optional<ButtonType> reponse = confirmation.showAndWait();

        if (reponse.isPresent() && reponse.get() == ButtonType.OK) {
            try {
                technicienService.supprimerTechnicien(choisi.getId());
            } catch (BusinessException e) {
                afficherErreur(e.getMessage());
            }
            rafraichir();
        }
    }

    @FXML
    private void retourAccueil() {
        SceneManager.afficherAccueil();
    }

    @FXML
    private void ouvrirIncidents() {
        SceneManager.afficherIncidents();
    }

    private void ouvrirFormulaire(Technicien technicien) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/FormulaireTechnicien.fxml"));
            Parent racine = loader.load();
            FormulaireTechnicienController controller = loader.getController();
            controller.initialiser(technicien);

            Scene scene = new Scene(racine);
            scene.getStylesheets().add(getClass().getResource("/view/style.css").toExternalForm());

            Stage fenetre = new Stage();
            fenetre.initModality(Modality.APPLICATION_MODAL);
            fenetre.initOwner(tableTechniciens.getScene().getWindow());
            fenetre.setTitle(technicien == null ? "Nouveau technicien" : "Modifier le technicien");
            fenetre.setScene(scene);
            fenetre.showAndWait();

            rafraichir();
        } catch (IOException e) {
            afficherErreur("Impossible d'ouvrir le formulaire.");
        }
    }

    private void afficherErreur(String message) {
        Alert alerte = new Alert(Alert.AlertType.ERROR);
        alerte.setTitle("Erreur");
        alerte.setHeaderText(null);
        alerte.setContentText(message);
        alerte.showAndWait();
    }

    private void rafraichir() {
        try {
            List<Technicien> techniciens = technicienService.getTechniciens();
            nbIncidents.clear();
            for (Technicien t : techniciens) {
                nbIncidents.put(t.getId(), technicienService.nombreIncidentsAffectes(t.getId()));
            }
            tableTechniciens.setItems(FXCollections.observableArrayList(techniciens));
            tableTechniciens.refresh();
        } catch (BusinessException e) {
            afficherErreur(e.getMessage());
        }
    }
}