package helpdesk.services;

import helpdesk.exceptions.BusinessException;
import helpdesk.model.Technicien;

import java.util.List;

public interface TechnicienService {

    Technicien ajouterTechnicien(String nom, String email, String specialite) throws BusinessException;

    void modifierTechnicien(int id, String nom, String email, String specialite) throws BusinessException;

    // refuse la suppression si le technicien a des incidents affectes
    void supprimerTechnicien(int id) throws BusinessException;

    Technicien trouverTechnicien(int id) throws BusinessException;

    List<Technicien> getTechniciens() throws BusinessException;

    int nombreIncidentsAffectes(int technicienId) throws BusinessException;
}