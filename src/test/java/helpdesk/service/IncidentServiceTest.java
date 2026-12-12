package helpdesk.service;

import helpdesk.model.Categorie;
import helpdesk.model.Demandeur;
import helpdesk.model.Incident;
import helpdesk.model.Priorite;
import helpdesk.model.Statut;
import helpdesk.model.Technicien;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IncidentServiceTest {

    private IncidentService service;
    private Demandeur demandeur;
    private Technicien technicien;

    // execute avant chaque test : un service tout neuf
    @BeforeEach
    void preparer() throws IncidentException {
        service = new IncidentService();
        demandeur = service.ajouterDemandeur("Sara Benali", "sara@mail.com");
        technicien = service.ajouterTechnicien("Omar Alaoui", "omar@mail.com", "Reseau");
    }

    private Incident creerIncident(String titre, Priorite priorite) throws IncidentException {
        return service.ajouterIncident(titre, "Description de test", Categorie.MATERIEL, priorite, demandeur);
    }

    // ---------- Creation ----------

    @Test
    void creerIncidentValide() throws IncidentException {
        Incident incident = creerIncident("Imprimante en panne", Priorite.HAUTE);

        assertEquals(1, incident.getId());
        assertEquals(Statut.OUVERT, incident.getStatut());
        assertEquals(1, service.getIncidents().size());
    }

    @Test
    void identifiantsUniques() throws IncidentException {
        Incident premier = creerIncident("Premier", Priorite.FAIBLE);
        Incident deuxieme = creerIncident("Deuxieme", Priorite.FAIBLE);

        assertEquals(1, premier.getId());
        assertEquals(2, deuxieme.getId());
    }

    @Test
    void creerIncidentSansTitreEstRefuse() {
        IncidentException erreur = assertThrows(IncidentException.class,
                () -> creerIncident("", Priorite.FAIBLE));

        assertEquals("Le titre est obligatoire.", erreur.getMessage());
        assertEquals(0, service.getIncidents().size());
    }

    @Test
    void creerIncidentSansDescriptionEstRefuse() {
        assertThrows(IncidentException.class,
                () -> service.ajouterIncident("Titre", "  ", Categorie.RESEAU, Priorite.FAIBLE, demandeur));
    }

    // ---------- Modification ----------

    @Test
    void modifierLaPriorite() throws IncidentException {
        Incident incident = creerIncident("Wifi instable", Priorite.FAIBLE);

        service.modifierIncident(incident.getId(), "Wifi instable", "Description de test",
                Categorie.RESEAU, Priorite.CRITIQUE);

        assertEquals(Priorite.CRITIQUE, service.trouverIncident(incident.getId()).getPriorite());
    }

    // ---------- Affectation ----------

    @Test
    void affecterUnIncident() throws IncidentException {
        Incident incident = creerIncident("Serveur lent", Priorite.HAUTE);

        service.affecter(incident.getId(), technicien);

        assertEquals(technicien, incident.getTechnicien());
    }

    @Test
    void affecterATechnicienInexistantEstRefuse() throws IncidentException {
        Incident incident = creerIncident("Serveur lent", Priorite.HAUTE);
        Technicien inconnu = new Technicien(99, "Inconnu", "inconnu@mail.com", "Reseau");

        assertThrows(IncidentException.class, () -> service.affecter(incident.getId(), inconnu));
    }

    // ---------- Recherche et filtrage ----------

    @Test
    void rechercherParMotCle() throws IncidentException {
        creerIncident("Imprimante en panne", Priorite.HAUTE);
        creerIncident("Serveur lent", Priorite.FAIBLE);

        List<Incident> resultat = service.rechercher("serveur");

        assertEquals(1, resultat.size());
        assertEquals("Serveur lent", resultat.get(0).getTitre());
    }

    @Test
    void rechercherParIdentifiant() throws IncidentException {
        creerIncident("Imprimante en panne", Priorite.HAUTE);
        creerIncident("Serveur lent", Priorite.FAIBLE);

        List<Incident> resultat = service.rechercher("2");

        assertEquals(1, resultat.size());
        assertEquals(2, resultat.get(0).getId());
    }

    @Test
    void filtrerParStatut() throws IncidentException {
        creerIncident("Premier", Priorite.FAIBLE);
        Incident deuxieme = creerIncident("Deuxieme", Priorite.FAIBLE);
        service.changerStatut(deuxieme.getId(), Statut.RESOLU);

        List<Incident> resolus = service.filtrer(Statut.RESOLU, null, null, null);

        assertEquals(1, resolus.size());
        assertEquals(Statut.RESOLU, resolus.get(0).getStatut());
    }

    // ---------- Suppression ----------

    @Test
    void supprimerUnIncident() throws IncidentException {
        Incident incident = creerIncident("A supprimer", Priorite.FAIBLE);

        service.supprimerIncident(incident.getId());

        assertEquals(0, service.getIncidents().size());
    }

    @Test
    void supprimerUnIncidentInexistantEstRefuse() {
        assertThrows(IncidentException.class, () -> service.supprimerIncident(42));
    }

    // ---------- Statistiques ----------

    @Test
    void compteursDuTableauDeBord() throws IncidentException {
        creerIncident("A", Priorite.CRITIQUE);
        Incident b = creerIncident("B", Priorite.FAIBLE);
        Incident c = creerIncident("C", Priorite.HAUTE);
        service.changerStatut(b.getId(), Statut.EN_COURS);
        service.changerStatut(c.getId(), Statut.RESOLU);

        assertEquals(3, service.compterTotal());
        assertEquals(1, service.compterParStatut(Statut.OUVERT));
        assertEquals(1, service.compterParStatut(Statut.EN_COURS));
        assertEquals(1, service.compterParStatut(Statut.RESOLU));
        assertEquals(1, service.compterCritiques());
    }

    // ---------- Techniciens ----------

    @Test
    void supprimerUnTechnicienAvecIncidentsEstRefuse() throws IncidentException {
        Incident incident = creerIncident("Serveur lent", Priorite.HAUTE);
        service.affecter(incident.getId(), technicien);

        IncidentException erreur = assertThrows(IncidentException.class,
                () -> service.supprimerTechnicien(technicien.getId()));

        assertEquals("Ce technicien a des incidents affectés.", erreur.getMessage());
        assertEquals(1, service.getTechniciens().size());
    }

    @Test
    void supprimerUnTechnicienSansIncident() throws IncidentException {
        service.supprimerTechnicien(technicien.getId());

        assertEquals(0, service.getTechniciens().size());
    }

    @Test
    void emailInvalideEstRefuse() {
        assertThrows(IncidentException.class,
                () -> service.ajouterTechnicien("Test", "abc", "Reseau"));
    }

    // ---------- Demandeurs ----------

    @Test
    void modifierUnDemandeur() throws IncidentException {
        service.modifierDemandeur(demandeur.getId(), "Sara B.", "sara.b@mail.com");

        assertEquals("Sara B.", service.trouverDemandeur(demandeur.getId()).getNom());
    }

    @Test
    void supprimerUnDemandeurAvecIncidentsEstRefuse() throws IncidentException {
        creerIncident("Panne", Priorite.HAUTE);

        assertThrows(IncidentException.class, () -> service.supprimerDemandeur(demandeur.getId()));

        assertEquals(1, service.getDemandeurs().size());
    }

    @Test
    void supprimerUnDemandeurSansIncident() throws IncidentException {
        service.supprimerDemandeur(demandeur.getId());

        assertEquals(0, service.getDemandeurs().size());
    }

    // ---------- Changement de statut ----------

    @Test
    void incidentResoluNePeutPasRedevenirOuvert() throws IncidentException {
        Incident incident = creerIncident("Panne", Priorite.HAUTE);
        service.changerStatut(incident.getId(), Statut.RESOLU);

        assertThrows(IncidentException.class,
                () -> service.changerStatut(incident.getId(), Statut.OUVERT));
    }

    @Test
    void incidentResoluPeutEtreReouvertEnCours() throws IncidentException {
        Incident incident = creerIncident("Panne", Priorite.HAUTE);
        service.changerStatut(incident.getId(), Statut.RESOLU);

        service.changerStatut(incident.getId(), Statut.EN_COURS);

        assertEquals(Statut.EN_COURS, incident.getStatut());
    }
}