package helpdesk.service;

import helpdesk.model.Categorie;
import helpdesk.model.Demandeur;
import helpdesk.model.Incident;
import helpdesk.model.Priorite;
import helpdesk.model.Statut;
import helpdesk.model.Technicien;

import java.util.ArrayList;
import java.util.List;

public class IncidentService implements GestionnaireIncidents {

    private List<Incident> incidents = new ArrayList<>();
    private List<Technicien> techniciens = new ArrayList<>();
    private List<Demandeur> demandeurs = new ArrayList<>();

    private int prochainIdIncident = 1;
    private int prochainIdTechnicien = 1;
    private int prochainIdDemandeur = 1;

    // ---------- Incidents ----------

    @Override
    public Incident ajouterIncident(String titre, String description, Categorie categorie,
                                    Priorite priorite, Demandeur demandeur) throws IncidentException {
        verifierIncident(titre, description, categorie, priorite);
        Incident incident = new Incident(prochainIdIncident, titre.trim(), description.trim(),
                categorie, priorite, demandeur);
        prochainIdIncident++;
        incidents.add(incident);
        return incident;
    }

    @Override
    public void modifierIncident(int id, String titre, String description,
                                 Categorie categorie, Priorite priorite) throws IncidentException {
        verifierIncident(titre, description, categorie, priorite);
        Incident incident = trouverIncident(id);
        incident.setTitre(titre.trim());
        incident.setDescription(description.trim());
        incident.setCategorie(categorie);
        incident.setPriorite(priorite);
    }

    @Override
    public void supprimerIncident(int id) throws IncidentException {
        Incident incident = trouverIncident(id);
        incidents.remove(incident);
    }

    @Override
    public Incident trouverIncident(int id) throws IncidentException {
        for (Incident inc : incidents) {
            if (inc.getId() == id) {
                return inc;
            }
        }
        throw new IncidentException("Incident introuvable (id " + id + ").");
    }

    @Override
    public List<Incident> getIncidents() {
        return new ArrayList<>(incidents);
    }

    @Override
    public List<Incident> rechercher(String motCle) {
        if (motCle == null || motCle.isBlank()) {
            return getIncidents();
        }
        String mot = motCle.trim().toLowerCase();
        List<Incident> resultat = new ArrayList<>();
        for (Incident inc : incidents) {
            boolean memeId = String.valueOf(inc.getId()).equals(mot);
            boolean dansTitre = inc.getTitre().toLowerCase().contains(mot);
            boolean dansDescription = inc.getDescription().toLowerCase().contains(mot);
            if (memeId || dansTitre || dansDescription) {
                resultat.add(inc);
            }
        }
        return resultat;
    }

    @Override
    public List<Incident> filtrer(Statut statut, Priorite priorite,
                                  Categorie categorie, Technicien technicien) {
        List<Incident> resultat = new ArrayList<>();
        for (Incident inc : incidents) {
            if (statut != null && inc.getStatut() != statut) {
                continue;
            }
            if (priorite != null && inc.getPriorite() != priorite) {
                continue;
            }
            if (categorie != null && inc.getCategorie() != categorie) {
                continue;
            }
            if (technicien != null && !estAffecteA(inc, technicien)) {
                continue;
            }
            resultat.add(inc);
        }
        return resultat;
    }

    @Override
    public void affecter(int idIncident, Technicien technicien) throws IncidentException {
        Incident incident = trouverIncident(idIncident);
        if (technicien != null && !techniciens.contains(technicien)) {
            throw new IncidentException("Ce technicien n'existe pas.");
        }
        incident.setTechnicien(technicien); // null = incident non affecte
    }

    @Override
    public void changerStatut(int idIncident, Statut nouveauStatut) throws IncidentException {
        if (nouveauStatut == null) {
            throw new IncidentException("Le statut est obligatoire.");
        }
        Incident incident = trouverIncident(idIncident);
        // un incident resolu peut seulement etre rouvert en EN_COURS
        if (incident.getStatut() == Statut.RESOLU && nouveauStatut == Statut.OUVERT) {
            throw new IncidentException("Un incident résolu ne peut être rouvert qu'en EN_COURS.");
        }
        incident.setStatut(nouveauStatut);
    }

    // ---------- Techniciens ----------

    public Technicien ajouterTechnicien(String nom, String email, String specialite) throws IncidentException {
        verifierPersonne(nom, email);
        verifierSpecialite(specialite);
        Technicien technicien = new Technicien(prochainIdTechnicien, nom.trim(), email.trim(), specialite.trim());
        prochainIdTechnicien++;
        techniciens.add(technicien);
        return technicien;
    }

    public void modifierTechnicien(int id, String nom, String email, String specialite) throws IncidentException {
        verifierPersonne(nom, email);
        verifierSpecialite(specialite);
        Technicien technicien = trouverTechnicien(id);
        technicien.setNom(nom.trim());
        technicien.setEmail(email.trim());
        technicien.setSpecialite(specialite.trim());
    }

    public void supprimerTechnicien(int id) throws IncidentException {
        Technicien technicien = trouverTechnicien(id);
        if (nombreIncidentsAffectes(technicien) > 0) {
            throw new IncidentException("Ce technicien a des incidents affectés.");
        }
        techniciens.remove(technicien);
    }

    public Technicien trouverTechnicien(int id) throws IncidentException {
        for (Technicien t : techniciens) {
            if (t.getId() == id) {
                return t;
            }
        }
        throw new IncidentException("Technicien introuvable (id " + id + ").");
    }

    public List<Technicien> getTechniciens() {
        return new ArrayList<>(techniciens);
    }

    public int nombreIncidentsAffectes(Technicien technicien) {
        int nb = 0;
        for (Incident inc : incidents) {
            if (estAffecteA(inc, technicien)) {
                nb++;
            }
        }
        return nb;
    }

    // ---------- Demandeurs ----------

    public Demandeur ajouterDemandeur(String nom, String email) throws IncidentException {
        verifierPersonne(nom, email);
        Demandeur demandeur = new Demandeur(prochainIdDemandeur, nom.trim(), email.trim());
        prochainIdDemandeur++;
        demandeurs.add(demandeur);
        return demandeur;
    }

    public void modifierDemandeur(int id, String nom, String email) throws IncidentException {
        verifierPersonne(nom, email);
        Demandeur demandeur = trouverDemandeur(id);
        demandeur.setNom(nom.trim());
        demandeur.setEmail(email.trim());
    }

    public void supprimerDemandeur(int id) throws IncidentException {
        Demandeur demandeur = trouverDemandeur(id);
        if (nombreIncidentsDeclares(demandeur) > 0) {
            throw new IncidentException("Ce demandeur a des incidents déclarés.");
        }
        demandeurs.remove(demandeur);
    }

    public Demandeur trouverDemandeur(int id) throws IncidentException {
        for (Demandeur d : demandeurs) {
            if (d.getId() == id) {
                return d;
            }
        }
        throw new IncidentException("Demandeur introuvable (id " + id + ").");
    }

    public List<Demandeur> getDemandeurs() {
        return new ArrayList<>(demandeurs);
    }

    public int nombreIncidentsDeclares(Demandeur demandeur) {
        int nb = 0;
        for (Incident inc : incidents) {
            if (inc.getDemandeur() != null && inc.getDemandeur().getId() == demandeur.getId()) {
                nb++;
            }
        }
        return nb;
    }

    // ---------- Statistiques (tableau de bord) ----------

    public int compterTotal() {
        return incidents.size();
    }

    public int compterParStatut(Statut statut) {
        int nb = 0;
        for (Incident inc : incidents) {
            if (inc.getStatut() == statut) {
                nb++;
            }
        }
        return nb;
    }

    public int compterCritiques() {
        int nb = 0;
        for (Incident inc : incidents) {
            if (inc.getPriorite() == Priorite.CRITIQUE) {
                nb++;
            }
        }
        return nb;
    }

    // ---------- Methodes privees de validation ----------

    private boolean estAffecteA(Incident incident, Technicien technicien) {
        return incident.getTechnicien() != null
                && incident.getTechnicien().getId() == technicien.getId();
    }

    private void verifierIncident(String titre, String description,
                                  Categorie categorie, Priorite priorite) throws IncidentException {
        if (titre == null || titre.isBlank()) {
            throw new IncidentException("Le titre est obligatoire.");
        }
        if (description == null || description.isBlank()) {
            throw new IncidentException("La description est obligatoire.");
        }
        if (categorie == null) {
            throw new IncidentException("La catégorie est obligatoire.");
        }
        if (priorite == null) {
            throw new IncidentException("La priorité est obligatoire.");
        }
    }

    private void verifierPersonne(String nom, String email) throws IncidentException {
        if (nom == null || nom.isBlank()) {
            throw new IncidentException("Le nom est obligatoire.");
        }
        if (email == null || email.isBlank()) {
            throw new IncidentException("L'email est obligatoire.");
        }
        if (!email.contains("@") || !email.contains(".")) {
            throw new IncidentException("L'email n'est pas valide.");
        }
    }

    private void verifierSpecialite(String specialite) throws IncidentException {
        if (specialite == null || specialite.isBlank()) {
            throw new IncidentException("La spécialité est obligatoire.");
        }
    }
}