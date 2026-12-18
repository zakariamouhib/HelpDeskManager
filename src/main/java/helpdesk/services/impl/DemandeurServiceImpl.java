package helpdesk.services.impl;

import helpdesk.dao.DemandeurDao;
import helpdesk.dao.IncidentDao;
import helpdesk.exceptions.BusinessException;
import helpdesk.model.Demandeur;
import helpdesk.services.DemandeurService;
import helpdesk.utils.Validateur;

import java.sql.SQLException;
import java.util.List;

// Regles metier des demandeurs ; l'acces aux donnees est delegue aux DAO
public class DemandeurServiceImpl implements DemandeurService {

    private final DemandeurDao demandeurDao;
    private final IncidentDao incidentDao;

    public DemandeurServiceImpl(DemandeurDao demandeurDao, IncidentDao incidentDao) {
        this.demandeurDao = demandeurDao;
        this.incidentDao = incidentDao;
    }

    @Override
    public Demandeur ajouterDemandeur(String nom, String email) throws BusinessException {
        Validateur.verifierPersonne(nom, email);
        try {
            return demandeurDao.ajouter(new Demandeur(0, nom.trim(), email.trim()));
        } catch (SQLException e) {
            throw erreurDonnees(e);
        }
    }

    @Override
    public void modifierDemandeur(int id, String nom, String email) throws BusinessException {
        Validateur.verifierPersonne(nom, email);
        Demandeur demandeur = trouverDemandeur(id);
        demandeur.setNom(nom.trim());
        demandeur.setEmail(email.trim());
        try {
            demandeurDao.modifier(demandeur);
        } catch (SQLException e) {
            throw erreurDonnees(e);
        }
    }

    @Override
    public void supprimerDemandeur(int id) throws BusinessException {
        trouverDemandeur(id);
        try {
            if (incidentDao.compterParDemandeur(id) > 0) {
                throw new BusinessException("Ce demandeur a des incidents déclarés.");
            }
            demandeurDao.supprimer(id);
        } catch (SQLException e) {
            throw erreurDonnees(e);
        }
    }

    @Override
    public Demandeur trouverDemandeur(int id) throws BusinessException {
        try {
            Demandeur demandeur = demandeurDao.trouverParId(id);
            if (demandeur == null) {
                throw new BusinessException("Demandeur introuvable (id " + id + ").");
            }
            return demandeur;
        } catch (SQLException e) {
            throw erreurDonnees(e);
        }
    }

    @Override
    public List<Demandeur> getDemandeurs() throws BusinessException {
        try {
            return demandeurDao.lister();
        } catch (SQLException e) {
            throw erreurDonnees(e);
        }
    }

    @Override
    public int nombreIncidentsDeclares(int demandeurId) throws BusinessException {
        try {
            return incidentDao.compterParDemandeur(demandeurId);
        } catch (SQLException e) {
            throw erreurDonnees(e);
        }
    }

    private BusinessException erreurDonnees(SQLException e) {
        return new BusinessException("Erreur d'accès à la base de données : " + e.getMessage(), e);
    }
}