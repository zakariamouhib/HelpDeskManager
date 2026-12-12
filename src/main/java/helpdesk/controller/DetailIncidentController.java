package helpdesk.controller;

import helpdesk.model.Demandeur;
import helpdesk.model.Incident;
import helpdesk.model.Technicien;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;

public class DetailIncidentController {

    @FXML private Label labelId;
    @FXML private Label labelTitre;
    @FXML private Label labelCategorie;
    @FXML private Label labelPriorite;
    @FXML private Label labelStatut;
    @FXML private Label labelDate;
    @FXML private Label labelDemandeur;
    @FXML private Label labelTechnicien;
    @FXML private TextArea champDescription;

    public void setIncident(Incident incident) {
        labelId.setText("#" + incident.getId());
        labelTitre.setText(incident.getTitre());
        labelCategorie.setText(incident.getCategorie().toString());
        labelPriorite.setText(incident.getPriorite().toString());
        labelStatut.setText(incident.getStatut().toString());
        labelDate.setText(incident.getDateCreation().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));

        Demandeur demandeur = incident.getDemandeur();
        if (demandeur == null) {
            labelDemandeur.setText("Non renseigné");
        } else {
            labelDemandeur.setText(demandeur.getNom() + " (" + demandeur.getEmail() + ")");
        }

        Technicien technicien = incident.getTechnicien();
        if (technicien == null) {
            labelTechnicien.setText("Non affecté");
        } else {
            labelTechnicien.setText(technicien.getNom() + " - " + technicien.getSpecialite());
        }

        champDescription.setText(incident.getDescription());
    }

    @FXML
    private void fermer() {
        Stage fenetre = (Stage) labelId.getScene().getWindow();
        fenetre.close();
    }
}