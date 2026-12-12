package helpdesk.controller;

import helpdesk.model.Categorie;
import helpdesk.model.Incident;
import helpdesk.model.Priorite;
import helpdesk.model.Statut;
import helpdesk.model.Technicien;
import helpdesk.service.IncidentService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.util.List;

public class MainController {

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
    }

    public void setService(IncidentService service) {
        this.service = service;
        filtreTechnicien.getItems().setAll(service.getTechniciens());
        appliquerFiltres();
    }

    @FXML
    private void reinitialiserFiltres() {
        champRecherche.setText("");
        filtreStatut.setValue(null);
        filtrePriorite.setValue(null);
        filtreCategorie.setValue(null);
        filtreTechnicien.setValue(null);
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
        labelNombre.setText(parFiltres.size() + " incident(s)");
    }

    // affiche le titre du filtre quand aucune valeur n'est choisie
    private <T> void configurerFiltre(ComboBox<T> combo, String titre) {
        ListCell<T> cellule = new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? titre : item.toString());
            }
        };
        cellule.setText(titre); // texte de depart, avant tout choix
        combo.setButtonCell(cellule);
    }
}