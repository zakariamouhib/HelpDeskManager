package helpdesk.controller;

import helpdesk.exceptions.BusinessException;
import helpdesk.model.Technicien;
import helpdesk.services.TechnicienService;
import helpdesk.utils.ServiceFactory;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class FormulaireTechnicienController {

    private final TechnicienService technicienService = ServiceFactory.techniciens();

    @FXML private TextField champNom;
    @FXML private TextField champEmail;
    @FXML private TextField champSpecialite;
    @FXML private Label labelErreur;

    private Technicien technicien; // null = ajout, sinon modification

    public void initialiser(Technicien technicien) {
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
                technicienService.ajouterTechnicien(champNom.getText(), champEmail.getText(),
                        champSpecialite.getText());
            } else {
                technicienService.modifierTechnicien(technicien.getId(), champNom.getText(),
                        champEmail.getText(), champSpecialite.getText());
            }
            fermer();
        } catch (BusinessException e) {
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