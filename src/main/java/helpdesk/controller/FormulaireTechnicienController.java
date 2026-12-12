package helpdesk.controller;

import helpdesk.model.Technicien;
import helpdesk.service.IncidentException;
import helpdesk.service.IncidentService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class FormulaireTechnicienController {

    @FXML private TextField champNom;
    @FXML private TextField champEmail;
    @FXML private TextField champSpecialite;
    @FXML private Label labelErreur;

    private IncidentService service;
    private Technicien technicien; // null = ajout, sinon modification

    public void initialiser(IncidentService service, Technicien technicien) {
        this.service = service;
        this.technicien = technicien;

        if (technicien != null) {
            champNom.setText(technicien.getNom());
            champEmail.setText(technicien.getEmail());
            champSpecialite.setText(technicien.getSpecialite());
        }
    }

    @FXML
    private void enregistrer() {
        try {
            if (technicien == null) {
                service.ajouterTechnicien(champNom.getText(), champEmail.getText(), champSpecialite.getText());
            } else {
                service.modifierTechnicien(technicien.getId(), champNom.getText(),
                        champEmail.getText(), champSpecialite.getText());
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