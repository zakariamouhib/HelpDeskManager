package helpdesk.services.impl;

import helpdesk.exceptions.BusinessException;
import helpdesk.fakes.FakeIncidentDao;
import helpdesk.fakes.FakeTechnicienDao;
import helpdesk.model.Categorie;
import helpdesk.model.Demandeur;
import helpdesk.model.Incident;
import helpdesk.model.Priorite;
import helpdesk.model.Statut;
import helpdesk.model.Technicien;
import helpdesk.services.IncidentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Tests du service des incidents avec des DAO factices (sans base de donnees)
class IncidentServiceImplTest {

    private FakeTechnicienDao technicienDao;
    private IncidentService service;
    private Demandeur demandeur;

    @BeforeEach
    void preparer() {
        technicienDao = new FakeTechnicienDao();
        service = new IncidentServiceImpl(new FakeIncidentDao(), technicienDao);
        demandeur = new Demandeur(1, "Sara Benali", "sara@mail.com");
    }

    private Incident creerIncident(String titre, Priorite priorite) throws BusinessException {
        return service.ajouterIncident(titre, "Description de test", Categorie.MATERIEL, priorite, demandeur);
    }

    // ---------- Creation ----------

    @Test
    void creerIncidentValide() throws BusinessException {
        Incident incident = creerIncident("Imprimante en panne", Priorite.HAUTE);

        assertEquals(1, incident.getId());
        assertEquals(Statut.OUVERT, incident.getStatut());
        assertEquals(1, service.getIncidents().size());
    }

    @Test
    void identifiantsUniques() throws BusinessException {
        Incident premier = creerIncident("Premier", Priorite.FAIBLE);
        Incident deuxieme = creerIncident("Deuxieme", Priorite.FAIBLE);

        assertEquals(1, premier.getId());
        assertEquals(2, deuxieme.getId());
    }

    @Test
    void creerIncidentSansTitreEstRefuse() {
        BusinessException erreur = assertThrows(BusinessException.class,
                () -> creerIncident("", Priorite.FAIBLE));

        assertEquals("Le titre est obligatoire.", erreur.getMessage());
    }

    @Test
    void creerIncidentSansDescriptionEstRefuse() {
        assertThrows(BusinessException.class,
                () -> service.ajouterIncident("Titre", "  ", Categorie.RESEAU, Priorite.FAIBLE, demandeur));
    }

    @Test
    void creerIncidentSansCategorieEstRefuse() {
        assertThrows(BusinessException.class,
                () -> service.ajouterIncident("Titre", "Description", null, Priorite.FAIBLE, demandeur));
    }

    // ---------- Modification ----------

    @Test
    void modifierLaPriorite() throws BusinessException {
        Incident incident = creerIncident("Wifi instable", Priorite.FAIBLE);

        service.modifierIncident(incident.getId(), "Wifi instable", "Description de test",
                Categorie.RESEAU, Priorite.CRITIQUE);

        assertEquals(Priorite.CRITIQUE, service.trouverIncident(incident.getId()).getPriorite());
    }

    // ---------- Affectation ----------

    @Test
    void affecterUnIncident() throws BusinessException {
        Incident incident = creerIncident("Serveur lent", Priorite.HAUTE);
        Technicien technicien = technicienDao.ajouter(new Technicien(0, "Omar", "omar@mail.com", "Reseau"));

        service.affecter(incident.getId(), technicien);

        Incident lu = service.trouverIncident(incident.getId());
        assertEquals(technicien.getId(), lu.getTechnicien().getId());
    }

    @Test
    void affecterATechnicienInexistantEstRefuse() throws BusinessException {
        Incident incident = creerIncident("Serveur lent", Priorite.HAUTE);
        Technicien inconnu = new Technicien(99, "Inconnu", "inconnu@mail.com", "Reseau");

        BusinessException erreur = assertThrows(BusinessException.class,
                () -> service.affecter(incident.getId(), inconnu));

        assertEquals("Ce technicien n'existe pas.", erreur.getMessage());
    }

    @Test
    void retirerLAffectation() throws BusinessException {
        Incident incident = creerIncident("Serveur lent", Priorite.HAUTE);
        Technicien technicien = technicienDao.ajouter(new Technicien(0, "Omar", "omar@mail.com", "Reseau"));
        service.affecter(incident.getId(), technicien);

        service.affecter(incident.getId(), null);

        assertNull(service.trouverIncident(incident.getId()).getTechnicien());
    }

    // ---------- Recherche et filtrage ----------

    @Test
    void rechercherParMotCle() throws BusinessException {
        creerIncident("Imprimante en panne", Priorite.HAUTE);
        creerIncident("Serveur lent", Priorite.FAIBLE);

        List<Incident> resultat = service.rechercher("serveur");

        assertEquals(1, resultat.size());
        assertEquals("Serveur lent", resultat.get(0).getTitre());
    }

    @Test
    void rechercherParIdentifiant() throws BusinessException {
        creerIncident("Imprimante en panne", Priorite.HAUTE);
        creerIncident("Serveur lent", Priorite.FAIBLE);

        List<Incident> resultat = service.rechercher("2");

        assertEquals(1, resultat.size());
        assertEquals(2, resultat.get(0).getId());
    }

    @Test
    void rechercherSansMotCleRetourneTout() throws BusinessException {
        creerIncident("Premier", Priorite.FAIBLE);
        creerIncident("Deuxieme", Priorite.FAIBLE);

        assertEquals(2, service.rechercher("  ").size());
    }

    @Test
    void filtrerParStatut() throws BusinessException {
        creerIncident("Premier", Priorite.FAIBLE);
        Incident deuxieme = creerIncident("Deuxieme", Priorite.FAIBLE);
        service.changerStatut(deuxieme.getId(), Statut.RESOLU);

        List<Incident> resolus = service.filtrer(Statut.RESOLU, null, null, null);

        assertEquals(1, resolus.size());
        assertEquals(Statut.RESOLU, resolus.get(0).getStatut());
    }

    @Test
    void filtrerParTechnicien() throws BusinessException {
        Incident premier = creerIncident("Premier", Priorite.FAIBLE);
        creerIncident("Deuxieme", Priorite.FAIBLE);
        Technicien technicien = technicienDao.ajouter(new Technicien(0, "Omar", "omar@mail.com", "Reseau"));
        service.affecter(premier.getId(), technicien);

        List<Incident> resultat = service.filtrer(null, null, null, technicien);

        assertEquals(1, resultat.size());
        assertEquals(premier.getId(), resultat.get(0).getId());
    }

    // ---------- Suppression ----------

    @Test
    void supprimerUnIncident() throws BusinessException {
        Incident incident = creerIncident("A supprimer", Priorite.FAIBLE);

        service.supprimerIncident(incident.getId());

        assertEquals(0, service.getIncidents().size());
    }

    @Test
    void supprimerUnIncidentInexistantEstRefuse() {
        assertThrows(BusinessException.class, () -> service.supprimerIncident(42));
    }

    // ---------- Statistiques ----------

    @Test
    void compteursDuTableauDeBord() throws BusinessException {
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

    // ---------- Changement de statut ----------

    @Test
    void incidentResoluNePeutPasRedevenirOuvert() throws BusinessException {
        Incident incident = creerIncident("Panne", Priorite.HAUTE);
        service.changerStatut(incident.getId(), Statut.RESOLU);

        assertThrows(BusinessException.class,
                () -> service.changerStatut(incident.getId(), Statut.OUVERT));
    }

    @Test
    void incidentResoluPeutEtreReouvertEnCours() throws BusinessException {
        Incident incident = creerIncident("Panne", Priorite.HAUTE);
        service.changerStatut(incident.getId(), Statut.RESOLU);

        service.changerStatut(incident.getId(), Statut.EN_COURS);

        assertEquals(Statut.EN_COURS, service.trouverIncident(incident.getId()).getStatut());
    }

    @Test
    void changerStatutSansValeurEstRefuse() throws BusinessException {
        Incident incident = creerIncident("Panne", Priorite.HAUTE);

        BusinessException erreur = assertThrows(BusinessException.class,
                () -> service.changerStatut(incident.getId(), null));

        assertEquals("Le statut est obligatoire.", erreur.getMessage());
    }
}