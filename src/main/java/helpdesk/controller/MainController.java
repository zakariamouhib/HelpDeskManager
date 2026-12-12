package helpdesk.controller;

import helpdesk.model.Categorie;
import helpdesk.model.Incident;
import helpdesk.model.Priorite;
import helpdesk.model.Statut;
import helpdesk.model.Technicien;
import helpdesk.service.IncidentException;
import helpdesk.service.IncidentService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class MainController {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML private TextField champRecherche;
    @FXML private ComboBox<Statut> filtreStatut;
    @FXML private ComboBox<Priorite> filtrePriorite;
    @FXML private ComboBox<Categorie> filtreCategorie;
    @FXML private ComboBox<Technicien> filtreTechnicien;

    @FXML private TableView<Incident> tableIncidents;
    @FXML private TableColumn<Incident, Integer> colId;
    @FXML private TableColumn<Incident, String> colTitre;
    @FXML private TableColumn<Incident, Categorie> colCategorie;
    @FXML private TableColumn<Incident, Priorite> colPriorite;
    @FXML private TableColumn<Incident, Statut> colStatut;
    @FXML private TableColumn<Incident, String> colTechnicien;
    @FXML private TableColumn<Incident, LocalDate> colDate;

    @FXML private Label labelNombre;
    @FXML private Button boutonDetails;
    @FXML private Button boutonAjouter;
    @FXML private Button boutonModifier;
    @FXML private Button boutonSupprimer;
    @FXML private Button boutonAffecter;

    private IncidentService service;

    // appelee automatiquement apres le chargement du FXML
    @FXML
    public void initialize() {
        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()).asObject());
        colTitre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitre()));
        colCategorie.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCategorie()));
        colPriorite.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getPriorite()));
        colStatut.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getStatut()));
        colTechnicien.setCellValueFactory(c -> {
            Technicien t = c.getValue().getTechnicien();
            return new SimpleStringProperty(t == null ? "Non affecté" : t.getNom());
        });
        colDate.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDateCreation()));

        formaterDates();
        colorierPriorites();
        colorierStatuts();

        tableIncidents.setPlaceholder(new Label("Aucun incident ne correspond à la recherche."));

        filtreStatut.getItems().setAll(Statut.values());
        filtrePriorite.getItems().setAll(Priorite.values());
        filtreCategorie.getItems().setAll(Categorie.values());

        configurerFiltre(filtreStatut, "Statut");
        configurerFiltre(filtrePriorite, "Priorité");
        configurerFiltre(filtreCategorie, "Catégorie");
        configurerFiltre(filtreTechnicien, "Technicien");

        champRecherche.textProperty().addListener((obs, ancien, nouveau) -> appliquerFiltres());
        filtreStatut.valueProperty().addListener((obs, ancien, nouveau) -> appliquerFiltres());
        filtrePriorite.valueProperty().addListener((obs, ancien, nouveau) -> appliquerFiltres());
        filtreCategorie.valueProperty().addListener((obs, ancien, nouveau) -> appliquerFiltres());
        filtreTechnicien.valueProperty().addListener((obs, ancien, nouveau) -> appliquerFiltres());

        // ces boutons ne fonctionnent que si un incident est selectionne
        boutonDetails.disableProperty().bind(tableIncidents.getSelectionModel().selectedItemProperty().isNull());
        boutonModifier.disableProperty().bind(tableIncidents.getSelectionModel().selectedItemProperty().isNull());
        boutonSupprimer.disableProperty().bind(tableIncidents.getSelectionModel().selectedItemProperty().isNull());
        boutonAffecter.disableProperty().bind(tableIncidents.getSelectionModel().selectedItemProperty().isNull());

        // double-clic sur une ligne : afficher le detail
        tableIncidents.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                detailsIncident();
            }
        });

        // raccourcis clavier : Entree = detail, Suppr = supprimer
        tableIncidents.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                detailsIncident();
            } else if (event.getCode() == KeyCode.DELETE) {
                supprimerIncident();
            }
        });
    }

    public void setService(IncidentService service) {
        this.service = service;
        filtreTechnicien.getItems().setAll(service.getTechniciens());
        appliquerFiltres();
    }

    // ---------- Actions des boutons ----------

    @FXML
    private void detailsIncident() {
        Incident choisi = tableIncidents.getSelectionModel().getSelectedItem();
        if (choisi == null) {
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/DetailIncident.fxml"));
            Parent racine = loader.load();
            DetailIncidentController controller = loader.getController();
            controller.setIncident(choisi);

            Scene scene = new Scene(racine);
            scene.getStylesheets().add(getClass().getResource("/view/style.css").toExternalForm());

            Stage fenetre = new Stage();
            fenetre.initModality(Modality.APPLICATION_MODAL);
            fenetre.initOwner(tableIncidents.getScene().getWindow());
            fenetre.setTitle("Détail de l'incident #" + choisi.getId());
            fenetre.setScene(scene);
            fenetre.showAndWait();
        } catch (IOException e) {
            afficherErreur("Impossible d'ouvrir le détail de l'incident.");
        }
    }

    @FXML
    private void ajouterIncident() {
        ouvrirFormulaire(null);
    }

    @FXML
    private void modifierIncident() {
        Incident choisi = tableIncidents.getSelectionModel().getSelectedItem();
        if (choisi == null) {
            return;
        }
        ouvrirFormulaire(choisi);
    }

    @FXML
    private void supprimerIncident() {
        Incident choisi = tableIncidents.getSelectionModel().getSelectedItem();
        if (choisi == null) {
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Suppression");
        confirmation.setHeaderText("Supprimer l'incident #" + choisi.getId() + " ?");
        confirmation.setContentText("Cette action est définitive.");
        Optional<ButtonType> reponse = confirmation.showAndWait();

        if (reponse.isPresent() && reponse.get() == ButtonType.OK) {
            try {
                service.supprimerIncident(choisi.getId());
            } catch (IncidentException e) {
                afficherErreur(e.getMessage());
            }
            appliquerFiltres();
        }
    }

    @FXML
    private void affecterIncident() {
        Incident choisi = tableIncidents.getSelectionModel().getSelectedItem();
        if (choisi == null) {
            return;
        }

        List<Technicien> techniciens = service.getTechniciens();
        if (techniciens.isEmpty()) {
            afficherErreur("Aucun technicien n'est enregistré.");
            return;
        }

        ChoiceDialog<Technicien> dialogue = new ChoiceDialog<>(choisi.getTechnicien(), techniciens);
        dialogue.setTitle("Affectation");
        dialogue.setHeaderText("Affecter l'incident #" + choisi.getId());
        dialogue.setContentText("Technicien :");
        Optional<Technicien> reponse = dialogue.showAndWait();

        if (reponse.isPresent()) {
            try {
                service.affecter(choisi.getId(), reponse.get());
            } catch (IncidentException e) {
                afficherErreur(e.getMessage());
            }
            appliquerFiltres();
        }
    }

    @FXML
    private void ouvrirTableauBord() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/TableauBord.fxml"));
            Parent racine = loader.load();
            TableauBordController controller = loader.getController();
            controller.setService(service);

            Scene scene = new Scene(racine);
            scene.getStylesheets().add(getClass().getResource("/view/style.css").toExternalForm());

            Stage fenetre = new Stage();
            fenetre.initModality(Modality.APPLICATION_MODAL);
            fenetre.initOwner(tableIncidents.getScene().getWindow());
            fenetre.setTitle("Tableau de bord");
            fenetre.setScene(scene);
            fenetre.showAndWait();
        } catch (IOException e) {
            afficherErreur("Impossible d'ouvrir le tableau de bord.");
        }
    }

    @FXML
    private void ouvrirTechniciens() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/GestionTechniciens.fxml"));
            Parent racine = loader.load();
            GestionTechniciensController controller = loader.getController();
            controller.setService(service);

            Scene scene = new Scene(racine);
            scene.getStylesheets().add(getClass().getResource("/view/style.css").toExternalForm());

            Stage fenetre = new Stage();
            fenetre.initModality(Modality.APPLICATION_MODAL);
            fenetre.initOwner(tableIncidents.getScene().getWindow());
            fenetre.setTitle("Gestion des techniciens");
            fenetre.setScene(scene);
            fenetre.showAndWait();

            // les techniciens ont pu changer : on met a jour le filtre et le tableau
            filtreTechnicien.getItems().setAll(service.getTechniciens());
            appliquerFiltres();
        } catch (IOException e) {
            afficherErreur("Impossible d'ouvrir la gestion des techniciens.");
        }
    }

    @FXML
    private void ouvrirDemandeurs() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/GestionDemandeurs.fxml"));
            Parent racine = loader.load();
            GestionDemandeursController controller = loader.getController();
            controller.setService(service);

            Scene scene = new Scene(racine);
            scene.getStylesheets().add(getClass().getResource("/view/style.css").toExternalForm());

            Stage fenetre = new Stage();
            fenetre.initModality(Modality.APPLICATION_MODAL);
            fenetre.initOwner(tableIncidents.getScene().getWindow());
            fenetre.setTitle("Gestion des demandeurs");
            fenetre.setScene(scene);
            fenetre.showAndWait();
        } catch (IOException e) {
            afficherErreur("Impossible d'ouvrir la gestion des demandeurs.");
        }
    }

    @FXML
    private void reinitialiserFiltres() {
        champRecherche.setText("");
        filtreStatut.setValue(null);
        filtrePriorite.setValue(null);
        filtreCategorie.setValue(null);
        filtreTechnicien.setValue(null);
    }

    // ---------- Methodes internes ----------

    private void ouvrirFormulaire(Incident incident) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/FormulaireIncident.fxml"));
            Parent racine = loader.load();
            FormulaireIncidentController controller = loader.getController();
            controller.initialiser(service, incident);

            Scene scene = new Scene(racine);
            scene.getStylesheets().add(getClass().getResource("/view/style.css").toExternalForm());

            Stage fenetre = new Stage();
            fenetre.initModality(Modality.APPLICATION_MODAL);
            fenetre.initOwner(tableIncidents.getScene().getWindow());
            fenetre.setTitle(incident == null ? "Nouvel incident" : "Modifier l'incident #" + incident.getId());
            fenetre.setScene(scene);
            fenetre.showAndWait();

            appliquerFiltres(); // on rafraichit le tableau apres la fermeture
        } catch (IOException e) {
            afficherErreur("Impossible d'ouvrir le formulaire.");
        }
    }

    private void afficherErreur(String message) {
        Alert alerte = new Alert(Alert.AlertType.ERROR);
        alerte.setTitle("Erreur");
        alerte.setHeaderText(null);
        alerte.setContentText(message);
        alerte.showAndWait();
    }

    private void appliquerFiltres() {
        if (service == null) {
            return;
        }
        List<Incident> parRecherche = service.rechercher(champRecherche.getText());
        List<Incident> parFiltres = service.filtrer(filtreStatut.getValue(), filtrePriorite.getValue(),
                filtreCategorie.getValue(), filtreTechnicien.getValue());

        // on garde les incidents qui respectent la recherche ET les filtres
        parFiltres.retainAll(parRecherche);

        tableIncidents.setItems(FXCollections.observableArrayList(parFiltres));
        tableIncidents.refresh(); // force le tableau a relire les valeurs (technicien, priorite...)
        labelNombre.setText(parFiltres.size() + " incident(s)");
    }

    // colonne Date : affichage jj/mm/aaaa (le tri reste base sur la vraie date)
    private void formaterDates() {
        colDate.setCellFactory(colonne -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setText(empty || date == null ? null : date.format(FORMAT_DATE));
            }
        });
    }

    // colonne Priorite : une couleur selon la valeur
    private void colorierPriorites() {
        colPriorite.setCellFactory(colonne -> new TableCell<>() {
            @Override
            protected void updateItem(Priorite priorite, boolean empty) {
                super.updateItem(priorite, empty);
                getStyleClass().removeAll("priorite-critique", "priorite-haute", "priorite-faible");
                if (empty || priorite == null) {
                    setText(null);
                    return;
                }
                setText(priorite.toString());
                if (priorite == Priorite.CRITIQUE) {
                    getStyleClass().add("priorite-critique");
                } else if (priorite == Priorite.HAUTE) {
                    getStyleClass().add("priorite-haute");
                } else if (priorite == Priorite.FAIBLE) {
                    getStyleClass().add("priorite-faible");
                }
            }
        });
    }

    // colonne Statut : une couleur selon la valeur
    private void colorierStatuts() {
        colStatut.setCellFactory(colonne -> new TableCell<>() {
            @Override
            protected void updateItem(Statut statut, boolean empty) {
                super.updateItem(statut, empty);
                getStyleClass().removeAll("statut-ouvert", "statut-en-cours", "statut-resolu");
                if (empty || statut == null) {
                    setText(null);
                    return;
                }
                setText(statut.toString());
                if (statut == Statut.OUVERT) {
                    getStyleClass().add("statut-ouvert");
                } else if (statut == Statut.EN_COURS) {
                    getStyleClass().add("statut-en-cours");
                } else {
                    getStyleClass().add("statut-resolu");
                }
            }
        });
    }

    // affiche le titre du filtre quand aucune valeur n'est choisie
    private <T> void configurerFiltre(ComboBox<T> combo, String titre) {
        combo.setPromptText(titre);
        ListCell<T> cellule = new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? titre : item.toString());
            }
        };
        combo.setButtonCell(cellule);
    }
}