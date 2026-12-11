package helpdesk.app;

import helpdesk.model.*;

public class TestModel {

    public static void main(String[] args) {
        Demandeur d = new Demandeur(1, "Sara", "sara@mail.com");
        Technicien t = new Technicien(1, "Omar", "omar@mail.com", "Reseau");

        Incident inc = new Incident(1, "Imprimante en panne", "Ne imprime plus",
                Categorie.MATERIEL, Priorite.HAUTE, d);

        System.out.println(inc);
        inc.setTechnicien(t);
        inc.setStatut(Statut.EN_COURS);
        System.out.println(inc + " -> technicien : " + inc.getTechnicien());
    }
}