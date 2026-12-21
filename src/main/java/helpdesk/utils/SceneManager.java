package helpdesk.utils;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

// Gestionnaire central des scenes : charge un fichier FXML et l'affiche
// dans la fenetre principale, sans ouvrir de nouvelle fenetre
public final class SceneManager {

    private static Stage fenetre;

    private SceneManager() {
        // classe utilitaire : pas d'instance
    }

    // a appeler une seule fois, au demarrage, avec la fenetre principale
    public static void init(Stage fenetrePrincipale) {
        fenetre = fenetrePrincipale;
    }

    public static void afficher(String vue, String titre) {
        try {
            Parent racine = FXMLLoader.load(SceneManager.class.getResource("/view/" + vue + ".fxml"));

            if (fenetre.getScene() == null) {
                Scene scene = new Scene(racine);
                scene.getStylesheets().add(SceneManager.class.getResource("/view/style.css").toExternalForm());
                fenetre.setScene(scene);
            } else {
                fenetre.getScene().setRoot(racine);
            }
            fenetre.setTitle("HelpDesk Manager - " + titre);
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de charger la vue " + vue, e);
        }
    }

    public static void afficherAccueil() {
        afficher("Accueil", "Accueil");
    }

    public static void afficherIncidents() {
        afficher("MainView", "Gestion des incidents");
    }

    public static void afficherTableauBord() {
        afficher("TableauBord", "Tableau de bord");
    }

    public static void afficherTechniciens() {
        afficher("GestionTechniciens", "Gestion des techniciens");
    }

    public static void afficherDemandeurs() {
        afficher("GestionDemandeurs", "Gestion des demandeurs");
    }
}