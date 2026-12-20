package helpdesk.controller;

import helpdesk.exceptions.BusinessException;
import helpdesk.model.Demandeur;
import helpdesk.services.DemandeurService;
import helpdesk.utils.ServiceFactory;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class FormulaireDemandeurController {

    private final DemandeurService demandeurService = ServiceFactory.demandeurs();

    @FXML private TextField champNom;
    @FXML private TextField champEmail;
    @FXML private Label labelErreur;

    private Demandeur demandeur; // null = ajout, sinon modification

    public void initialiser(Demandeur demandeur) {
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
                demandeurService.ajouterDemandeur(champNom.getText(), champEmail.getText());
            } else {
                demandeurService.modifierDemandeur(demandeur.getId(), champNom.getText(), champEmail.getText());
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