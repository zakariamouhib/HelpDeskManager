package helpdesk.controller;

import helpdesk.exceptions.BusinessException;
import helpdesk.model.Categorie;
import helpdesk.model.Demandeur;
import helpdesk.model.Incident;
import helpdesk.model.Priorite;
import helpdesk.model.Statut;
import helpdesk.services.DemandeurService;
import helpdesk.services.IncidentService;
import helpdesk.utils.ServiceFactory;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class FormulaireIncidentController {

    private final IncidentService incidentService = ServiceFactory.incidents();
    private final DemandeurService demandeurService = ServiceFactory.demandeurs();

    @FXML private TextField champTitre;
    @FXML private TextArea champDescription;
    @FXML private ComboBox<Categorie> comboCategorie;
    @FXML private ComboBox<Priorite> comboPriorite;
    @FXML private ComboBox<Statut> comboStatut;
    @FXML private ComboBox<Demandeur> comboDemandeur;
    @FXML private Label labelErreur;

    private Incident incident; // null = ajout, sinon modification

    @FXML
    public void initialize() {
        comboCategorie.getItems().setAll(Categorie.values());
        comboPriorite.getItems().setAll(Priorite.values());
        comboStatut.getItems().setAll(Statut.values());
    }

    public void initialiser(Incident incident) {
        this.incident = incident;

        try {
            comboDemandeur.getItems().setAll(demandeurService.getDemandeurs());
        } catch (BusinessException e) {
            labelErreur.setText(e.getMessage());
        }

        if (incident == null) {
            // nouvel incident : statut OUVERT par defaut, non modifiable
            comboStatut.setValue(Statut.OUVERT);
            comboStatut.setDisable(true);
        } else {
            champTitre.setText(incident.getTitre());
            champDescription.setText(incident.getDescription());
            comboCategorie.setValue(incident.getCategorie());
            comboPriorite.setValue(incident.getPriorite());
            comboStatut.setValue(incident.getStatut());
            comboDemandeur.setValue(incident.getDemandeur());
            comboDemandeur.setDisable(true); // le demandeur ne change pas

            // un incident resolu peut seulement etre rouvert en EN_COURS
            if (incident.getStatut() == Statut.RESOLU) {
                comboStatut.getItems().remove(Statut.OUVERT);
            }
        }
    }

    @FXML
    private void enregistrer() {
        try {
            if (incident == null) {
                incidentService.ajouterIncident(champTitre.getText(), champDescription.getText(),
                        comboCategorie.getValue(), comboPriorite.getValue(), comboDemandeur.getValue());
            } else {
                incidentService.modifierIncident(incident.getId(), champTitre.getText(), champDescription.getText(),
                        comboCategorie.getValue(), comboPriorite.getValue());
                incidentService.changerStatut(incident.getId(), comboStatut.getValue());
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
        Stage fenetre = (Stage) champTitre.getScene().getWindow();
        fenetre.close();
    }
}