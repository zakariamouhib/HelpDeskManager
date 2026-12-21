package helpdesk.controller;

import helpdesk.exceptions.BusinessException;
import helpdesk.model.Demandeur;
import helpdesk.services.DemandeurService;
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

public class GestionDemandeursController {

    private final DemandeurService demandeurService = ServiceFactory.demandeurs();

    // nombre d'incidents declares par demandeur, calcule une fois a chaque rafraichissement
    private final Map<Integer, Integer> nbIncidents = new HashMap<>();

    @FXML private TableView<Demandeur> tableDemandeurs;
    @FXML private TableColumn<Demandeur, Integer> colId;
    @FXML private TableColumn<Demandeur, String> colNom;
    @FXML private TableColumn<Demandeur, String> colEmail;
    @FXML private TableColumn<Demandeur, Integer> colNbIncidents;

    @FXML private Button boutonModifier;
    @FXML private Button boutonSupprimer;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()).asObject());
        colNom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNom()));
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        colNbIncidents.setCellValueFactory(c ->
                new SimpleIntegerProperty(nbIncidents.getOrDefault(c.getValue().getId(), 0)).asObject());

        boutonModifier.disableProperty().bind(tableDemandeurs.getSelectionModel().selectedItemProperty().isNull());
        boutonSupprimer.disableProperty().bind(tableDemandeurs.getSelectionModel().selectedItemProperty().isNull());

        // les donnees sont lues dans la base une fois la fenetre affichee
        Platform.runLater(this::rafraichir);
    }

    @FXML
    private void ajouterDemandeur() {
        ouvrirFormulaire(null);
    }

    @FXML
    private void modifierDemandeur() {
        Demandeur choisi = tableDemandeurs.getSelectionModel().getSelectedItem();
        if (choisi == null) {
            return;
        }
        ouvrirFormulaire(choisi);
    }

    @FXML
    private void supprimerDemandeur() {
        Demandeur choisi = tableDemandeurs.getSelectionModel().getSelectedItem();
        if (choisi == null) {
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Suppression");
        confirmation.setHeaderText("Supprimer le demandeur " + choisi.getNom() + " ?");
        confirmation.setContentText("Cette action est définitive.");
        Optional<ButtonType> reponse = confirmation.showAndWait();

        if (reponse.isPresent() && reponse.get() == ButtonType.OK) {
            try {
                demandeurService.supprimerDemandeur(choisi.getId());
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

    private void ouvrirFormulaire(Demandeur demandeur) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/FormulaireDemandeur.fxml"));
            Parent racine = loader.load();
            FormulaireDemandeurController controller = loader.getController();
            controller.initialiser(demandeur);

            Scene scene = new Scene(racine);
            scene.getStylesheets().add(getClass().getResource("/view/style.css").toExternalForm());

            Stage fenetre = new Stage();
            fenetre.initModality(Modality.APPLICATION_MODAL);
            fenetre.initOwner(tableDemandeurs.getScene().getWindow());
            fenetre.setTitle(demandeur == null ? "Nouveau demandeur" : "Modifier le demandeur");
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
            List<Demandeur> demandeurs = demandeurService.getDemandeurs();
            nbIncidents.clear();
            for (Demandeur d : demandeurs) {
                nbIncidents.put(d.getId(), demandeurService.nombreIncidentsDeclares(d.getId()));
            }
            tableDemandeurs.setItems(FXCollections.observableArrayList(demandeurs));
            tableDemandeurs.refresh();
        } catch (BusinessException e) {
            afficherErreur(e.getMessage());
        }
    }
}