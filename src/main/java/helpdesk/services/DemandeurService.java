package helpdesk.services;

import helpdesk.exceptions.BusinessException;
import helpdesk.model.Demandeur;

import java.util.List;

public interface DemandeurService {

    Demandeur ajouterDemandeur(String nom, String email) throws BusinessException;

    void modifierDemandeur(int id, String nom, String email) throws BusinessException;

    // refuse la suppression si le demandeur a declare des incidents
    void supprimerDemandeur(int id) throws BusinessException;

    Demandeur trouverDemandeur(int id) throws BusinessException;

    List<Demandeur> getDemandeurs() throws BusinessException;

    int nombreIncidentsDeclares(int demandeurId) throws BusinessException;
}