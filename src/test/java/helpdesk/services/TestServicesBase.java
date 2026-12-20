package helpdesk.services;

import helpdesk.exceptions.BusinessException;
import helpdesk.model.Categorie;
import helpdesk.model.Incident;
import helpdesk.model.Priorite;
import helpdesk.model.Statut;
import helpdesk.model.Technicien;
import helpdesk.utils.ServiceFactory;

import java.util.List;

// Test d'integration manuel : les services avec les vrais DAO et la vraie base de donnees.
// Prerequis : le script donnees_demo.sql a ete execute dans SSMS.
public class TestServicesBase {

    public static void main(String[] args) {
        IncidentService incidents = ServiceFactory.incidents();
        TechnicienService techniciens = ServiceFactory.techniciens();
        DemandeurService demandeurs = ServiceFactory.demandeurs();

        Incident cree = null;
        try {
            // 1. donnees de demo
            verifier("lister : 8 incidents, 3 techniciens, 3 demandeurs",
                    incidents.getIncidents().size() == 8
                            && techniciens.getTechniciens().size() == 3
                            && demandeurs.getDemandeurs().size() == 3);

            // 2. tableau de bord
            verifier("tableau de bord : total 8, ouverts 3, en cours 3, resolus 2, critiques 2",
                    incidents.compterTotal() == 8
                            && incidents.compterParStatut(Statut.OUVERT) == 3
                            && incidents.compterParStatut(Statut.EN_COURS) == 3
                            && incidents.compterParStatut(Statut.RESOLU) == 2
                            && incidents.compterCritiques() == 2);

            // 3. recherche et filtre
            verifier("rechercher 'imprimante' : 1 resultat", incidents.rechercher("imprimante").size() == 1);
            verifier("filtrer RESOLU : 2 resultats",
                    incidents.filtrer(Statut.RESOLU, null, null, null).size() == 2);

            // 4. ajouter un incident, l'affecter et changer son statut
            cree = incidents.ajouterIncident("Incident de test", "Cree par le test d'integration",
                    Categorie.LOGICIEL, Priorite.MOYENNE, null);
            verifier("ajouter : identifiant genere et total 9", cree.getId() > 0 && incidents.compterTotal() == 9);

            Technicien aya = techniciens.getTechniciens().get(2);
            incidents.affecter(cree.getId(), aya);
            incidents.changerStatut(cree.getId(), Statut.EN_COURS);
            Incident lu = incidents.trouverIncident(cree.getId());
            verifier("affecter + changerStatut : valeurs relues dans la base",
                    lu.getTechnicien() != null && lu.getTechnicien().getId() == aya.getId()
                            && lu.getStatut() == Statut.EN_COURS);

            // 5. regles de gestion
            verifier("supprimer le technicien 1 (a des incidents) : refuse",
                    messageErreur(() -> techniciens.supprimerTechnicien(1))
                            .equals("Ce technicien a des incidents affectés."));
            verifier("supprimer le demandeur 1 (a des incidents) : refuse",
                    messageErreur(() -> demandeurs.supprimerDemandeur(1))
                            .equals("Ce demandeur a des incidents déclarés."));
            verifier("ajouter un incident sans titre : refuse",
                    messageErreur(() -> incidents.ajouterIncident("", "Description",
                            Categorie.RESEAU, Priorite.FAIBLE, null))
                            .equals("Le titre est obligatoire."));

            // 6. supprimer l'incident de test
            incidents.supprimerIncident(cree.getId());
            cree = null;
            verifier("supprimer : retour a 8 incidents", incidents.compterTotal() == 8);

        } catch (BusinessException e) {
            System.out.println("Erreur : " + e.getMessage());
        } finally {
            // nettoyage si le test s'est arrete avant la fin
            try {
                if (cree != null) {
                    incidents.supprimerIncident(cree.getId());
                }
            } catch (BusinessException e) {
                System.out.println("Nettoyage impossible : " + e.getMessage());
            }
        }
    }

    // action qui peut lever une BusinessException
    private interface Action {
        void executer() throws BusinessException;
    }

    // retourne le message de l'exception levee, ou "aucune erreur" si l'action reussit
    private static String messageErreur(Action action) {
        try {
            action.executer();
            return "aucune erreur";
        } catch (BusinessException e) {
            return e.getMessage();
        }
    }

    private static void verifier(String libelle, boolean condition) {
        System.out.println((condition ? "[OK] " : "[KO] ") + libelle);
    }
}