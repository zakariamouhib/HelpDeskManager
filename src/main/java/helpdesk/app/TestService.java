package helpdesk.app;

import helpdesk.model.*;
import helpdesk.service.IncidentException;
import helpdesk.service.IncidentService;

public class TestService {

    public static void main(String[] args) throws Exception {
        IncidentService service = new IncidentService();
        Demandeur d = service.ajouterDemandeur("Sara", "sara@mail.com");
        Technicien t = service.ajouterTechnicien("Omar", "omar@mail.com", "Reseau");

        service.ajouterIncident("Imprimante en panne", "Ne imprime plus",
                Categorie.MATERIEL, Priorite.HAUTE, d);
        service.ajouterIncident("Serveur down", "Plus de reponse",
                Categorie.SERVEUR, Priorite.CRITIQUE, d);
        System.out.println("Incidents : " + service.getIncidents());

        // titre vide -> refuse
        try {
            service.ajouterIncident("", "desc", Categorie.RESEAU, Priorite.FAIBLE, d);
        } catch (IncidentException e) {
            System.out.println("Refuse : " + e.getMessage());
        }

        // affectation + changement de statut
        service.affecter(1, t);
        service.changerStatut(1, Statut.EN_COURS);
        Incident i1 = service.trouverIncident(1);
        System.out.println("Incident 1 -> " + i1.getTechnicien() + ", " + i1.getStatut());

        // suppression d'un technicien qui a des incidents -> refuse
        try {
            service.supprimerTechnicien(1);
        } catch (IncidentException e) {
            System.out.println("Refuse : " + e.getMessage());
        }

        System.out.println("Recherche : " + service.rechercher("serveur"));
        System.out.println("Filtre EN_COURS : " + service.filtrer(Statut.EN_COURS, null, null, null));

        System.out.println("Total : " + service.compterTotal()
                + ", ouverts : " + service.compterParStatut(Statut.OUVERT)
                + ", en cours : " + service.compterParStatut(Statut.EN_COURS)
                + ", resolus : " + service.compterParStatut(Statut.RESOLU)
                + ", critiques : " + service.compterCritiques());
    }
}