package helpdesk.services.impl;

import helpdesk.dao.IncidentDao;
import helpdesk.dao.TechnicienDao;
import helpdesk.exceptions.BusinessException;
import helpdesk.model.Categorie;
import helpdesk.model.Demandeur;
import helpdesk.model.Incident;
import helpdesk.model.Priorite;
import helpdesk.model.Statut;
import helpdesk.model.Technicien;
import helpdesk.services.IncidentService;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Regles metier des incidents ; l'acces aux donnees est delegue aux DAO
public class IncidentServiceImpl implements IncidentService {

    private final IncidentDao incidentDao;
    private final TechnicienDao technicienDao;

    public IncidentServiceImpl(IncidentDao incidentDao, TechnicienDao technicienDao) {
        this.incidentDao = incidentDao;
        this.technicienDao = technicienDao;
    }

    @Override
    public Incident ajouterIncident(String titre, String description, Categorie categorie,
                                    Priorite priorite, Demandeur demandeur) throws BusinessException {
        verifierIncident(titre, description, categorie, priorite);
        try {
            // le statut OUVERT et la date du jour sont fixes par le constructeur d'Incident
            return incidentDao.ajouter(new Incident(0, titre.trim(), description.trim(),
                    categorie, priorite, demandeur));
        } catch (SQLException e) {
            throw erreurDonnees(e);
        }
    }

    @Override
    public void modifierIncident(int id, String titre, String description,
                                 Categorie categorie, Priorite priorite) throws BusinessException {
        verifierIncident(titre, description, categorie, priorite);
        Incident incident = trouverIncident(id);
        incident.setTitre(titre.trim());
        incident.setDescription(description.trim());
        incident.setCategorie(categorie);
        incident.setPriorite(priorite);
        enregistrer(incident);
    }

    @Override
    public void supprimerIncident(int id) throws BusinessException {
        trouverIncident(id);
        try {
            incidentDao.supprimer(id);
        } catch (SQLException e) {
            throw erreurDonnees(e);
        }
    }

    @Override
    public Incident trouverIncident(int id) throws BusinessException {
        try {
            Incident incident = incidentDao.trouverParId(id);
            if (incident == null) {
                throw new BusinessException("Incident introuvable (id " + id + ").");
            }
            return incident;
        } catch (SQLException e) {
            throw erreurDonnees(e);
        }
    }

    @Override
    public List<Incident> getIncidents() throws BusinessException {
        try {
            return incidentDao.lister();
        } catch (SQLException e) {
            throw erreurDonnees(e);
        }
    }

    @Override
    public List<Incident> rechercher(String motCle) throws BusinessException {
        if (motCle == null || motCle.isBlank()) {
            return getIncidents();
        }
        try {
            return incidentDao.rechercher(motCle.trim());
        } catch (SQLException e) {
            throw erreurDonnees(e);
        }
    }

    @Override
    public List<Incident> filtrer(Statut statut, Priorite priorite, Categorie categorie,
                                  Technicien technicien) throws BusinessException {
        List<Incident> resultat = new ArrayList<>();
        for (Incident inc : getIncidents()) {
            if (statut != null && inc.getStatut() != statut) {
                continue;
            }
            if (priorite != null && inc.getPriorite() != priorite) {
                continue;
            }
            if (categorie != null && inc.getCategorie() != categorie) {
                continue;
            }
            if (technicien != null && (inc.getTechnicien() == null
                    || inc.getTechnicien().getId() != technicien.getId())) {
                continue;
            }
            resultat.add(inc);
        }
        return resultat;
    }

    @Override
    public void affecter(int idIncident, Technicien technicien) throws BusinessException {
        Incident incident = trouverIncident(idIncident);
        if (technicien != null) {
            try {
                if (technicienDao.trouverParId(technicien.getId()) == null) {
                    throw new BusinessException("Ce technicien n'existe pas.");
                }
            } catch (SQLException e) {
                throw erreurDonnees(e);
            }
        }
        incident.setTechnicien(technicien); // null = incident non affecte
        enregistrer(incident);
    }

    @Override
    public void changerStatut(int idIncident, Statut nouveauStatut) throws BusinessException {
        if (nouveauStatut == null) {
            throw new BusinessException("Le statut est obligatoire.");
        }
        Incident incident = trouverIncident(idIncident);
        // un incident resolu peut seulement etre rouvert en EN_COURS
        if (incident.getStatut() == Statut.RESOLU && nouveauStatut == Statut.OUVERT) {
            throw new BusinessException("Un incident résolu ne peut être rouvert qu'en EN_COURS.");
        }
        incident.setStatut(nouveauStatut);
        enregistrer(incident);
    }

    // ---------- Statistiques (tableau de bord) ----------

    @Override
    public int compterTotal() throws BusinessException {
        return getIncidents().size();
    }

    @Override
    public int compterParStatut(Statut statut) throws BusinessException {
        int nb = 0;
        for (Incident inc : getIncidents()) {
            if (inc.getStatut() == statut) {
                nb++;
            }
        }
        return nb;
    }

    @Override
    public int compterCritiques() throws BusinessException {
        int nb = 0;
        for (Incident inc : getIncidents()) {
            if (inc.getPriorite() == Priorite.CRITIQUE) {
                nb++;
            }
        }
        return nb;
    }

    // ---------- Methodes privees ----------

    private void enregistrer(Incident incident) throws BusinessException {
        try {
            incidentDao.modifier(incident);
        } catch (SQLException e) {
            throw erreurDonnees(e);
        }
    }

    private void verifierIncident(String titre, String description,
                                  Categorie categorie, Priorite priorite) throws BusinessException {
        if (titre == null || titre.isBlank()) {
            throw new BusinessException("Le titre est obligatoire.");
        }
        if (description == null || description.isBlank()) {
            throw new BusinessException("La description est obligatoire.");
        }
        if (categorie == null) {
            throw new BusinessException("La catégorie est obligatoire.");
        }
        if (priorite == null) {
            throw new BusinessException("La priorité est obligatoire.");
        }
    }

    private BusinessException erreurDonnees(SQLException e) {
        return new BusinessException("Erreur d'accès à la base de données : " + e.getMessage(), e);
    }
}