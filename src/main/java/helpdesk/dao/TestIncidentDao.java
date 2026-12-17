package helpdesk.dao;

import helpdesk.dao.impl.DemandeurDaoImpl;
import helpdesk.dao.impl.IncidentDaoImpl;
import helpdesk.dao.impl.TechnicienDaoImpl;
import helpdesk.model.Categorie;
import helpdesk.model.Demandeur;
import helpdesk.model.Incident;
import helpdesk.model.Priorite;
import helpdesk.model.Statut;
import helpdesk.model.Technicien;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

// Test manuel du DAO des incidents, sans interface graphique (a lancer avec "Run")
public class TestIncidentDao {

    public static void main(String[] args) {
        DemandeurDao demandeurDao = new DemandeurDaoImpl();
        TechnicienDao technicienDao = new TechnicienDaoImpl();
        IncidentDao incidentDao = new IncidentDaoImpl();

        Demandeur demandeur = null;
        Technicien technicien = null;
        Incident incident = null;

        try {
            // preparation : un demandeur et un technicien pour le test
            demandeur = demandeurDao.ajouter(new Demandeur(0, "Demandeur Test", "dt@mail.com"));
            technicien = technicienDao.ajouter(new Technicien(0, "Technicien Test", "tt@mail.com", "Reseau"));
            int avant = incidentDao.lister().size();

            // 1. ajouter
            Incident nouveau = new Incident(0, "Panne test", "Description du test",
                    Categorie.RESEAU, Priorite.HAUTE, demandeur);
            nouveau.setTechnicien(technicien);
            incident = incidentDao.ajouter(nouveau);
            verifier("ajouter : un identifiant est genere", incident.getId() > 0);

            // 2. trouver par id (avec demandeur et technicien)
            Incident lu = incidentDao.trouverParId(incident.getId());
            verifier("trouverParId : l'incident est retrouve", lu != null && "Panne test".equals(lu.getTitre()));
            verifier("trouverParId : statut OUVERT, priorite HAUTE, categorie RESEAU",
                    lu.getStatut() == Statut.OUVERT && lu.getPriorite() == Priorite.HAUTE
                            && lu.getCategorie() == Categorie.RESEAU);
            verifier("trouverParId : date de creation = aujourd'hui",
                    LocalDate.now().equals(lu.getDateCreation()));
            verifier("trouverParId : demandeur et technicien charges",
                    lu.getDemandeur() != null && "Demandeur Test".equals(lu.getDemandeur().getNom())
                            && lu.getTechnicien() != null && "Technicien Test".equals(lu.getTechnicien().getNom()));

            // 3. compter
            verifier("compterParTechnicien : 1 incident",
                    incidentDao.compterParTechnicien(technicien.getId()) == 1);
            verifier("compterParDemandeur : 1 incident",
                    incidentDao.compterParDemandeur(demandeur.getId()) == 1);

            // 4. rechercher
            verifier("rechercher (titre) : l'incident est trouve",
                    contientId(incidentDao.rechercher("Panne te"), incident.getId()));
            verifier("rechercher (id) : l'incident est trouve",
                    contientId(incidentDao.rechercher(String.valueOf(incident.getId())), incident.getId()));

            // 5. lister
            verifier("lister : une ligne de plus", incidentDao.lister().size() == avant + 1);

            // 6. la base refuse de supprimer un technicien qui a des incidents (cle etrangere)
            try {
                technicienDao.supprimer(technicien.getId());
                verifier("cle etrangere : suppression du technicien refusee", false);
            } catch (SQLException e) {
                verifier("cle etrangere : suppression du technicien refusee", true);
            }

            // 7. modifier (priorite, statut, technicien retire)
            lu.setPriorite(Priorite.CRITIQUE);
            lu.setStatut(Statut.EN_COURS);
            lu.setTechnicien(null);
            incidentDao.modifier(lu);
            Incident modifie = incidentDao.trouverParId(incident.getId());
            verifier("modifier : priorite et statut mis a jour",
                    modifie.getPriorite() == Priorite.CRITIQUE && modifie.getStatut() == Statut.EN_COURS);
            verifier("modifier : technicien retire", modifie.getTechnicien() == null);
            verifier("compterParTechnicien : 0 incident",
                    incidentDao.compterParTechnicien(technicien.getId()) == 0);

            // 8. supprimer
            incidentDao.supprimer(incident.getId());
            verifier("supprimer : l'incident n'existe plus", incidentDao.trouverParId(incident.getId()) == null);
            incident = null;
            verifier("lister : retour au nombre initial", incidentDao.lister().size() == avant);

        } catch (SQLException e) {
            System.out.println("Erreur SQL : " + e.getMessage());
        } finally {
            // nettoyage : l'incident d'abord (cle etrangere), puis le technicien et le demandeur
            try {
                if (incident != null) {
                    incidentDao.supprimer(incident.getId());
                }
                if (technicien != null) {
                    technicienDao.supprimer(technicien.getId());
                }
                if (demandeur != null) {
                    demandeurDao.supprimer(demandeur.getId());
                }
            } catch (SQLException e) {
                System.out.println("Nettoyage impossible : " + e.getMessage());
            }
        }
    }

    private static boolean contientId(List<Incident> liste, int id) {
        for (Incident i : liste) {
            if (i.getId() == id) {
                return true;
            }
        }
        return false;
    }

    private static void verifier(String libelle, boolean condition) {
        System.out.println((condition ? "[OK] " : "[KO] ") + libelle);
    }
}