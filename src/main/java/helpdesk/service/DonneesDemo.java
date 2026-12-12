package helpdesk.service;

import helpdesk.model.Categorie;
import helpdesk.model.Demandeur;
import helpdesk.model.Incident;
import helpdesk.model.Priorite;
import helpdesk.model.Statut;
import helpdesk.model.Technicien;

public class DonneesDemo {

    public static void charger(IncidentService service) {
        try {
            Demandeur sara = service.ajouterDemandeur("Sara Benali", "sara.benali@mail.com");
            Demandeur youssef = service.ajouterDemandeur("Youssef Amrani", "youssef.amrani@mail.com");
            Demandeur salma = service.ajouterDemandeur("Salma Idrissi", "salma.idrissi@mail.com");

            Technicien zakaria = service.ajouterTechnicien("Zakaria Mouhib", "zakaria.mouhib@mail.com", "Réseau");
            Technicien soukaina = service.ajouterTechnicien("Soukaina Traihy", "soukaina.traihy@mail.com", "Logiciel");
            Technicien aya = service.ajouterTechnicien("Aya Elmottaky", "aya.elmottaky@mail.com", "Matériel");

            Incident i1 = service.ajouterIncident("Imprimante en panne",
                    "L'imprimante du bureau 12 n'imprime plus.", Categorie.MATERIEL, Priorite.HAUTE, sara);
            service.affecter(i1.getId(), aya);
            service.changerStatut(i1.getId(), Statut.EN_COURS);

            Incident i2 = service.ajouterIncident("Serveur de fichiers inaccessible",
                    "Impossible d'ouvrir les dossiers partagés.", Categorie.SERVEUR, Priorite.CRITIQUE, youssef);
            service.affecter(i2.getId(), zakaria);
            service.changerStatut(i2.getId(), Statut.EN_COURS);

            Incident i3 = service.ajouterIncident("Wifi instable en salle 3",
                    "La connexion coupe toutes les dix minutes.", Categorie.RESEAU, Priorite.MOYENNE, salma);
            service.affecter(i3.getId(), zakaria);

            Incident i4 = service.ajouterIncident("Word se ferme tout seul",
                    "Le logiciel plante à l'ouverture d'un document.", Categorie.LOGICIEL, Priorite.FAIBLE, sara);
            service.affecter(i4.getId(), soukaina);
            service.changerStatut(i4.getId(), Statut.RESOLU);

            service.ajouterIncident("Écran qui clignote",
                    "L'écran du poste 7 clignote par moments.", Categorie.MATERIEL, Priorite.MOYENNE, youssef);

            Incident i6 = service.ajouterIncident("Accès VPN refusé",
                    "Le mot de passe est refusé depuis hier.", Categorie.RESEAU, Priorite.HAUTE, salma);
            service.affecter(i6.getId(), zakaria);
            service.changerStatut(i6.getId(), Statut.EN_COURS);

            Incident i7 = service.ajouterIncident("Mise à jour de l'antivirus",
                    "La mise à jour échoue sur plusieurs postes.", Categorie.LOGICIEL, Priorite.MOYENNE, youssef);
            service.affecter(i7.getId(), soukaina);
            service.changerStatut(i7.getId(), Statut.RESOLU);

            service.ajouterIncident("Base de données très lente",
                    "Les requêtes mettent plus de trente secondes.", Categorie.SERVEUR, Priorite.CRITIQUE, sara);

        } catch (IncidentException e) {
            System.out.println("Erreur lors du chargement des données de démo : " + e.getMessage());
        }
    }
}