package helpdesk.controller;

import helpdesk.utils.SceneManager;
import javafx.fxml.FXML;

// Ecran d'accueil : navigation vers les ecrans de l'application
public class AccueilController {

    @FXML
    private void ouvrirIncidents() {
        SceneManager.afficherIncidents();
    }

    @FXML
    private void ouvrirTableauBord() {
        SceneManager.afficherTableauBord();
    }

    @FXML
    private void ouvrirTechniciens() {
        SceneManager.afficherTechniciens();
    }

    @FXML
    private void ouvrirDemandeurs() {
        SceneManager.afficherDemandeurs();
    }
}