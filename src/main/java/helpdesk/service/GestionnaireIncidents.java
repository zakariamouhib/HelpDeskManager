package helpdesk.service;

import helpdesk.model.Categorie;
import helpdesk.model.Demandeur;
import helpdesk.model.Incident;
import helpdesk.model.Priorite;
import helpdesk.model.Statut;
import helpdesk.model.Technicien;

import java.util.List;

public interface GestionnaireIncidents {

    Incident ajouterIncident(String titre, String description, Categorie categorie,
                             Priorite priorite, Demandeur demandeur) throws IncidentException;

    void modifierIncident(int id, String titre, String description,
                          Categorie categorie, Priorite priorite) throws IncidentException;

    void supprimerIncident(int id) throws IncidentException;

    Incident trouverIncident(int id) throws IncidentException;

    List<Incident> getIncidents();

    List<Incident> rechercher(String motCle);

    // un parametre null = pas de filtre sur ce critere
    List<Incident> filtrer(Statut statut, Priorite priorite, Categorie categorie, Technicien technicien);

    void affecter(int idIncident, Technicien technicien) throws IncidentException;

    void changerStatut(int idIncident, Statut nouveauStatut) throws IncidentException;
}