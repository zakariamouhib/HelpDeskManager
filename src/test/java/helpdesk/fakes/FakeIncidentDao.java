package helpdesk.fakes;

import helpdesk.dao.IncidentDao;
import helpdesk.model.Incident;

import java.util.ArrayList;
import java.util.List;

// DAO factice : garde les incidents en memoire (pour les tests, sans base de donnees)
public class FakeIncidentDao implements IncidentDao {

    private final List<Incident> incidents = new ArrayList<>();
    private int prochainId = 1;

    @Override
    public Incident ajouter(Incident incident) {
        Incident cree = new Incident(prochainId++, incident.getTitre(), incident.getDescription(),
                incident.getDateCreation(), incident.getPriorite(), incident.getStatut(),
                incident.getCategorie(), incident.getDemandeur(), incident.getTechnicien());
        incidents.add(cree);
        return cree;
    }

    @Override
    public void modifier(Incident incident) {
        for (int i = 0; i < incidents.size(); i++) {
            if (incidents.get(i).getId() == incident.getId()) {
                incidents.set(i, incident);
                return;
            }
        }
    }

    @Override
    public void supprimer(int id) {
        incidents.removeIf(i -> i.getId() == id);
    }

    @Override
    public Incident trouverParId(int id) {
        for (Incident i : incidents) {
            if (i.getId() == id) {
                return i;
            }
        }
        return null;
    }

    @Override
    public List<Incident> lister() {
        return new ArrayList<>(incidents);
    }

    @Override
    public List<Incident> rechercher(String motCle) {
        String mot = motCle.toLowerCase();
        List<Incident> resultat = new ArrayList<>();
        for (Incident i : incidents) {
            if (String.valueOf(i.getId()).equals(mot)
                    || i.getTitre().toLowerCase().contains(mot)
                    || i.getDescription().toLowerCase().contains(mot)) {
                resultat.add(i);
            }
        }
        return resultat;
    }

    @Override
    public int compterParTechnicien(int technicienId) {
        int nb = 0;
        for (Incident i : incidents) {
            if (i.getTechnicien() != null && i.getTechnicien().getId() == technicienId) {
                nb++;
            }
        }
        return nb;
    }

    @Override
    public int compterParDemandeur(int demandeurId) {
        int nb = 0;
        for (Incident i : incidents) {
            if (i.getDemandeur() != null && i.getDemandeur().getId() == demandeurId) {
                nb++;
            }
        }
        return nb;
    }
}