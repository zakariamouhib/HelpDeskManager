package helpdesk.dao;

import helpdesk.dao.impl.TechnicienDaoImpl;
import helpdesk.model.Technicien;

import java.sql.SQLException;
import java.util.List;

// Test manuel du DAO des techniciens, sans interface graphique (a lancer avec "Run")
public class TestTechnicienDao {

    public static void main(String[] args) {
        TechnicienDao dao = new TechnicienDaoImpl();

        try {
            int avant = dao.lister().size();

            // 1. ajouter
            Technicien cree = dao.ajouter(new Technicien(0, "Test Technicien", "test@mail.com", "Reseau"));
            verifier("ajouter : un identifiant est genere", cree.getId() > 0);

            // 2. trouver par id
            Technicien lu = dao.trouverParId(cree.getId());
            verifier("trouverParId : le technicien est retrouve", lu != null && "Test Technicien".equals(lu.getNom()));

            // 3. modifier
            lu.setSpecialite("Logiciel");
            dao.modifier(lu);
            Technicien modifie = dao.trouverParId(cree.getId());
            verifier("modifier : la specialite est mise a jour", "Logiciel".equals(modifie.getSpecialite()));

            // 4. rechercher
            List<Technicien> trouves = dao.rechercher("Test Tech");
            verifier("rechercher : le technicien est dans les resultats", contientId(trouves, cree.getId()));

            // 5. lister
            verifier("lister : une ligne de plus", dao.lister().size() == avant + 1);

            // 6. supprimer
            dao.supprimer(cree.getId());
            verifier("supprimer : le technicien n'existe plus", dao.trouverParId(cree.getId()) == null);
            verifier("lister : retour au nombre initial", dao.lister().size() == avant);

        } catch (SQLException e) {
            System.out.println("Erreur SQL : " + e.getMessage());
        }
    }

    private static boolean contientId(List<Technicien> liste, int id) {
        for (Technicien t : liste) {
            if (t.getId() == id) {
                return true;
            }
        }
        return false;
    }

    private static void verifier(String libelle, boolean condition) {
        System.out.println((condition ? "[OK] " : "[KO] ") + libelle);
    }
}