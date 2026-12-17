package helpdesk.services;

import helpdesk.exceptions.BusinessException;
import helpdesk.model.Categorie;
import helpdesk.model.Demandeur;
import helpdesk.model.Incident;
import helpdesk.model.Priorite;
import helpdesk.model.Statut;
import helpdesk.model.Technicien;

import java.util.List;

public interface IncidentService {

    Incident ajouterIncident(String titre, String description, Categorie categorie,
                             Priorite priorite, Demandeur demandeur) throws BusinessException;

    void modifierIncident(int id, String titre, String description,
                          Categorie categorie, Priorite priorite) throws BusinessException;

    void supprimerIncident(int id) throws BusinessException;

    Incident trouverIncident(int id) throws BusinessException;

    List<Incident> getIncidents() throws BusinessException;

    List<Incident> rechercher(String motCle) throws BusinessException;

    // un parametre null = pas de filtre sur ce critere
    List<Incident> filtrer(Statut statut, Priorite priorite, Categorie categorie,
                           Technicien technicien) throws BusinessException;

    // technicien null = incident non affecte
    void affecter(int idIncident, Technicien technicien) throws BusinessException;

    // un incident RESOLU peut seulement etre rouvert en EN_COURS
    void changerStatut(int idIncident, Statut nouveauStatut) throws BusinessException;

    // statistiques du tableau de bord
    int compterTotal() throws BusinessException;

    int compterParStatut(Statut statut) throws BusinessException;

    int compterCritiques() throws BusinessException;
}