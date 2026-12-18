package helpdesk.services.impl;

import helpdesk.exceptions.BusinessException;
import helpdesk.fakes.FakeDemandeurDao;
import helpdesk.fakes.FakeIncidentDao;
import helpdesk.model.Categorie;
import helpdesk.model.Demandeur;
import helpdesk.model.Incident;
import helpdesk.model.Priorite;
import helpdesk.services.DemandeurService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Tests du service des demandeurs avec des DAO factices (sans base de donnees)
class DemandeurServiceTest {

    private FakeIncidentDao incidentDao;
    private DemandeurService service;

    @BeforeEach
    void preparer() {
        incidentDao = new FakeIncidentDao();
        service = new DemandeurServiceImpl(new FakeDemandeurDao(), incidentDao);
    }

    @Test
    void ajouterUnDemandeurValide() throws BusinessException {
        Demandeur demandeur = service.ajouterDemandeur("Sara Benali", "sara@mail.com");

        assertTrue(demandeur.getId() > 0);
        assertEquals(1, service.getDemandeurs().size());
    }

    @Test
    void ajouterAvecEmailInvalideEstRefuse() {
        BusinessException erreur = assertThrows(BusinessException.class,
                () -> service.ajouterDemandeur("Sara", "abc"));

        assertEquals("L'email n'est pas valide.", erreur.getMessage());
    }

    @Test
    void modifierUnDemandeur() throws BusinessException {
        Demandeur demandeur = service.ajouterDemandeur("Sara", "sara@mail.com");

        service.modifierDemandeur(demandeur.getId(), "Sara Benali", "sara.b@mail.com");

        assertEquals("Sara Benali", service.trouverDemandeur(demandeur.getId()).getNom());
    }

    @Test
    void supprimerUnDemandeurSansIncident() throws BusinessException {
        Demandeur demandeur = service.ajouterDemandeur("Sara", "sara@mail.com");

        service.supprimerDemandeur(demandeur.getId());

        assertEquals(0, service.getDemandeurs().size());
    }

    @Test
    void supprimerUnDemandeurAvecIncidentsEstRefuse() throws BusinessException {
        Demandeur demandeur = service.ajouterDemandeur("Sara", "sara@mail.com");
        incidentDao.ajouter(new Incident(0, "Panne", "Description", Categorie.RESEAU, Priorite.HAUTE, demandeur));

        BusinessException erreur = assertThrows(BusinessException.class,
                () -> service.supprimerDemandeur(demandeur.getId()));

        assertEquals("Ce demandeur a des incidents déclarés.", erreur.getMessage());
        assertEquals(1, service.getDemandeurs().size());
        assertEquals(1, service.nombreIncidentsDeclares(demandeur.getId()));
    }
}