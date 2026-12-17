package helpdesk.dao;

import helpdesk.dao.impl.DemandeurDaoImpl;
import helpdesk.model.Demandeur;

import java.sql.SQLException;
import java.util.List;

// Test manuel du DAO des demandeurs, sans interface graphique (a lancer avec "Run")
public class TestDemandeurDao {

    public static void main(String[] args) {
        DemandeurDao dao = new DemandeurDaoImpl();

        try {
            int avant = dao.lister().size();

            // 1. ajouter
            Demandeur cree = dao.ajouter(new Demandeur(0, "Test Demandeur", "demandeur@mail.com"));
            verifier("ajouter : un identifiant est genere", cree.getId() > 0);

            // 2. trouver par id
            Demandeur lu = dao.trouverParId(cree.getId());
            verifier("trouverParId : le demandeur est retrouve", lu != null && "Test Demandeur".equals(lu.getNom()));

            // 3. modifier
            lu.setEmail("nouveau@mail.com");
            dao.modifier(lu);
            Demandeur modifie = dao.trouverParId(cree.getId());
            verifier("modifier : l'email est mis a jour", "nouveau@mail.com".equals(modifie.getEmail()));

            // 4. rechercher
            List<Demandeur> trouves = dao.rechercher("Test Dem");
            verifier("rechercher : le demandeur est dans les resultats", contientId(trouves, cree.getId()));

            // 5. lister
            verifier("lister : une ligne de plus", dao.lister().size() == avant + 1);

            // 6. supprimer
            dao.supprimer(cree.getId());
            verifier("supprimer : le demandeur n'existe plus", dao.trouverParId(cree.getId()) == null);
            verifier("lister : retour au nombre initial", dao.lister().size() == avant);

        } catch (SQLException e) {
            System.out.println("Erreur SQL : " + e.getMessage());
        }
    }

    private static boolean contientId(List<Demandeur> liste, int id) {
        for (Demandeur d : liste) {
            if (d.getId() == id) {
                return true;
            }
        }
        return false;
    }

    private static void verifier(String libelle, boolean condition) {
        System.out.println((condition ? "[OK] " : "[KO] ") + libelle);
    }
}