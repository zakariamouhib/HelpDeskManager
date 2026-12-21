package helpdesk.controller;

import helpdesk.exceptions.BusinessException;
import helpdesk.model.Incident;
import helpdesk.model.Statut;
import helpdesk.services.IncidentService;
import helpdesk.utils.SceneManager;
import helpdesk.utils.ServiceFactory;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;

import java.util.Collections;
import java.util.List;

public class TableauBordController {

    private final IncidentService incidentService = ServiceFactory.incidents();

    @FXML private Label labelTotal;
    @FXML private Label labelOuverts;
    @FXML private Label labelEnCours;
    @FXML private Label labelResolus;
    @FXML private Label labelCritiques;

    @FXML private ProgressBar barOuverts;
    @FXML private ProgressBar barEnCours;
    @FXML private ProgressBar barResolus;
    @FXML private Label labelNbOuverts;
    @FXML private Label labelNbEnCours;
    @FXML private Label labelNbResolus;

    @FXML private ListView<Incident> listeRecents;

    @FXML
    public void initialize() {
        // les chiffres sont lus dans la base une fois la fenetre affichee
        Platform.runLater(this::remplir);
    }

    @FXML
    private void retourAccueil() {
        SceneManager.afficherAccueil();
    }

    @FXML
    private void ouvrirIncidents() {
        SceneManager.afficherIncidents();
    }

    private void remplir() {
        try {
            int total = incidentService.compterTotal();
            int ouverts = incidentService.compterParStatut(Statut.OUVERT);
            int enCours = incidentService.compterParStatut(Statut.EN_COURS);
            int resolus = incidentService.compterParStatut(Statut.RESOLU);

            // cartes
            labelTotal.setText(String.valueOf(total));
            labelOuverts.setText(String.valueOf(ouverts));
            labelEnCours.setText(String.valueOf(enCours));
            labelResolus.setText(String.valueOf(resolus));
            labelCritiques.setText(String.valueOf(incidentService.compterCritiques()));

            // repartition par statut
            barOuverts.setProgress(proportion(ouverts, total));
            barEnCours.setProgress(proportion(enCours, total));
            barResolus.setProgress(proportion(resolus, total));
            labelNbOuverts.setText(String.valueOf(ouverts));
            labelNbEnCours.setText(String.valueOf(enCours));
            labelNbResolus.setText(String.valueOf(resolus));

            // les 5 derniers incidents crees (les plus recents en premier)
            List<Incident> recents = incidentService.getIncidents();
            Collections.reverse(recents);
            if (recents.size() > 5) {
                recents = recents.subList(0, 5);
            }
            listeRecents.setItems(FXCollections.observableArrayList(recents));
        } catch (BusinessException e) {
            Alert alerte = new Alert(Alert.AlertType.ERROR);
            alerte.setTitle("Erreur");
            alerte.setHeaderText(null);
            alerte.setContentText(e.getMessage());
            alerte.showAndWait();
        }
    }

    private double proportion(int nombre, int total) {
        if (total == 0) {
            return 0;
        }
        return (double) nombre / total;
    }
}