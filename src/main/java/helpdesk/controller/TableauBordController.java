package helpdesk.controller;

import helpdesk.model.Incident;
import helpdesk.model.Statut;
import helpdesk.service.IncidentService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.stage.Stage;

import java.util.Collections;
import java.util.List;

public class TableauBordController {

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

    private IncidentService service;

    public void setService(IncidentService service) {
        this.service = service;
        remplir();
    }

    @FXML
    private void fermer() {
        Stage fenetre = (Stage) labelTotal.getScene().getWindow();
        fenetre.close();
    }

    private void remplir() {
        int total = service.compterTotal();
        int ouverts = service.compterParStatut(Statut.OUVERT);
        int enCours = service.compterParStatut(Statut.EN_COURS);
        int resolus = service.compterParStatut(Statut.RESOLU);

        // cartes
        labelTotal.setText(String.valueOf(total));
        labelOuverts.setText(String.valueOf(ouverts));
        labelEnCours.setText(String.valueOf(enCours));
        labelResolus.setText(String.valueOf(resolus));
        labelCritiques.setText(String.valueOf(service.compterCritiques()));

        // repartition par statut
        barOuverts.setProgress(proportion(ouverts, total));
        barEnCours.setProgress(proportion(enCours, total));
        barResolus.setProgress(proportion(resolus, total));
        labelNbOuverts.setText(String.valueOf(ouverts));
        labelNbEnCours.setText(String.valueOf(enCours));
        labelNbResolus.setText(String.valueOf(resolus));

        // les 5 derniers incidents crees (les plus recents en premier)
        List<Incident> recents = service.getIncidents();
        Collections.reverse(recents);
        if (recents.size() > 5) {
            recents = recents.subList(0, 5);
        }
        listeRecents.setItems(FXCollections.observableArrayList(recents));
    }

    private double proportion(int nombre, int total) {
        if (total == 0) {
            return 0;
        }
        return (double) nombre / total;
    }
}