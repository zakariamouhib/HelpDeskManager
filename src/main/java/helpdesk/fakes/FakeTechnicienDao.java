package helpdesk.fakes;

import helpdesk.dao.TechnicienDao;
import helpdesk.model.Technicien;

import java.util.ArrayList;
import java.util.List;

// DAO factice : garde les techniciens en memoire (pour les tests, sans base de donnees)
public class FakeTechnicienDao implements TechnicienDao {

    private final List<Technicien> techniciens = new ArrayList<>();
    private int prochainId = 1;

    @Override
    public Technicien ajouter(Technicien technicien) {
        Technicien cree = new Technicien(prochainId++, technicien.getNom(),
                technicien.getEmail(), technicien.getSpecialite());
        techniciens.add(cree);
        return cree;
    }

    @Override
    public void modifier(Technicien technicien) {
        for (int i = 0; i < techniciens.size(); i++) {
            if (techniciens.get(i).getId() == technicien.getId()) {
                techniciens.set(i, technicien);
                return;
            }
        }
    }

    @Override
    public void supprimer(int id) {
        techniciens.removeIf(t -> t.getId() == id);
    }

    @Override
    public Technicien trouverParId(int id) {
        for (Technicien t : techniciens) {
            if (t.getId() == id) {
                return t;
            }
        }
        return null;
    }

    @Override
    public List<Technicien> lister() {
        return new ArrayList<>(techniciens);
    }

    @Override
    public List<Technicien> rechercher(String motCle) {
        String mot = motCle.toLowerCase();
        List<Technicien> resultat = new ArrayList<>();
        for (Technicien t : techniciens) {
            if (t.getNom().toLowerCase().contains(mot)
                    || t.getEmail().toLowerCase().contains(mot)
                    || t.getSpecialite().toLowerCase().contains(mot)) {
                resultat.add(t);
            }
        }
        return resultat;
    }
}