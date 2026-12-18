package helpdesk.services.impl;

import helpdesk.dao.IncidentDao;
import helpdesk.dao.TechnicienDao;
import helpdesk.exceptions.BusinessException;
import helpdesk.model.Technicien;
import helpdesk.services.TechnicienService;
import helpdesk.utils.Validateur;

import java.sql.SQLException;
import java.util.List;

// Regles metier des techniciens ; l'acces aux donnees est delegue aux DAO
public class TechnicienServiceImpl implements TechnicienService {

    private final TechnicienDao technicienDao;
    private final IncidentDao incidentDao;

    public TechnicienServiceImpl(TechnicienDao technicienDao, IncidentDao incidentDao) {
        this.technicienDao = technicienDao;
        this.incidentDao = incidentDao;
    }

    @Override
    public Technicien ajouterTechnicien(String nom, String email, String specialite) throws BusinessException {
        Validateur.verifierPersonne(nom, email);
        Validateur.verifierSpecialite(specialite);
        try {
            return technicienDao.ajouter(new Technicien(0, nom.trim(), email.trim(), specialite.trim()));
        } catch (SQLException e) {
            throw erreurDonnees(e);
        }
    }

    @Override
    public void modifierTechnicien(int id, String nom, String email, String specialite) throws BusinessException {
        Validateur.verifierPersonne(nom, email);
        Validateur.verifierSpecialite(specialite);
        Technicien technicien = trouverTechnicien(id);
        technicien.setNom(nom.trim());
        technicien.setEmail(email.trim());
        technicien.setSpecialite(specialite.trim());
        try {
            technicienDao.modifier(technicien);
        } catch (SQLException e) {
            throw erreurDonnees(e);
        }
    }

    @Override
    public void supprimerTechnicien(int id) throws BusinessException {
        trouverTechnicien(id);
        try {
            if (incidentDao.compterParTechnicien(id) > 0) {
                throw new BusinessException("Ce technicien a des incidents affectés.");
            }
            technicienDao.supprimer(id);
        } catch (SQLException e) {
            throw erreurDonnees(e);
        }
    }

    @Override
    public Technicien trouverTechnicien(int id) throws BusinessException {
        try {
            Technicien technicien = technicienDao.trouverParId(id);
            if (technicien == null) {
                throw new BusinessException("Technicien introuvable (id " + id + ").");
            }
            return technicien;
        } catch (SQLException e) {
            throw erreurDonnees(e);
        }
    }

    @Override
    public List<Technicien> getTechniciens() throws BusinessException {
        try {
            return technicienDao.lister();
        } catch (SQLException e) {
            throw erreurDonnees(e);
        }
    }

    @Override
    public int nombreIncidentsAffectes(int technicienId) throws BusinessException {
        try {
            return incidentDao.compterParTechnicien(technicienId);
        } catch (SQLException e) {
            throw erreurDonnees(e);
        }
    }

    // une erreur SQL devient une exception metier avec un message lisible
    private BusinessException erreurDonnees(SQLException e) {
        return new BusinessException("Erreur d'accès à la base de données : " + e.getMessage(), e);
    }
}