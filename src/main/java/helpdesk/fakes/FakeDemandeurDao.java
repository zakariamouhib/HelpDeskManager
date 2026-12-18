package helpdesk.fakes;

import helpdesk.dao.DemandeurDao;
import helpdesk.model.Demandeur;

import java.util.ArrayList;
import java.util.List;

// DAO factice : garde les demandeurs en memoire (pour les tests, sans base de donnees)
public class FakeDemandeurDao implements DemandeurDao {

    private final List<Demandeur> demandeurs = new ArrayList<>();
    private int prochainId = 1;

    @Override
    public Demandeur ajouter(Demandeur demandeur) {
        Demandeur cree = new Demandeur(prochainId++, demandeur.getNom(), demandeur.getEmail());
        demandeurs.add(cree);
        return cree;
    }

    @Override
    public void modifier(Demandeur demandeur) {
        for (int i = 0; i < demandeurs.size(); i++) {
            if (demandeurs.get(i).getId() == demandeur.getId()) {
                demandeurs.set(i, demandeur);
                return;
            }
        }
    }

    @Override
    public void supprimer(int id) {
        demandeurs.removeIf(d -> d.getId() == id);
    }

    @Override
    public Demandeur trouverParId(int id) {
        for (Demandeur d : demandeurs) {
            if (d.getId() == id) {
                return d;
            }
        }
        return null;
    }

    @Override
    public List<Demandeur> lister() {
        return new ArrayList<>(demandeurs);
    }

    @Override
    public List<Demandeur> rechercher(String motCle) {
        String mot = motCle.toLowerCase();
        List<Demandeur> resultat = new ArrayList<>();
        for (Demandeur d : demandeurs) {
            if (d.getNom().toLowerCase().contains(mot) || d.getEmail().toLowerCase().contains(mot)) {
                resultat.add(d);
            }
        }
        return resultat;
    }
}