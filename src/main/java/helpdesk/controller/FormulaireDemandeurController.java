package helpdesk.controller;

import helpdesk.model.Demandeur;
import helpdesk.service.IncidentException;
import helpdesk.service.IncidentService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class FormulaireDemandeurController {

    @FXML private TextField champNom;
    @FXML private TextField champEmail;
    @FXML private Label labelErreur;

    private IncidentService service;
    private Demandeur demandeur; // null = ajout, sinon modification

    public void initialiser(IncidentService service, Demandeur demandeur) {
        this.service = service;
        this.demandeur = demandeur;

        if (demandeur != null) {
            champNom.setText(demandeur.getNom());
            champEmail.setText(demandeur.getEmail());
        }
    }

    @FXML
    private void enregistrer() {
        try {
            if (demandeur == null) {
                service.ajouterDemandeur(champNom.getText(), champEmail.getText());
            } else {
                service.modifierDemandeur(demandeur.getId(), champNom.getText(), champEmail.getText());
            }
            fermer();
        } catch (IncidentException e) {
            labelErreur.setText(e.getMessage());
        }
    }

    @FXML
    private void annuler() {
        fermer();
    }

    private void fermer() {
        Stage fenetre = (Stage) champNom.getScene().getWindow();
        fenetre.close();
    }
}