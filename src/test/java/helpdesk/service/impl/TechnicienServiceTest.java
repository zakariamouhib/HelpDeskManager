package helpdesk.services.impl;

import helpdesk.exceptions.BusinessException;
import helpdesk.fakes.FakeIncidentDao;
import helpdesk.fakes.FakeTechnicienDao;
import helpdesk.model.Categorie;
import helpdesk.model.Incident;
import helpdesk.model.Priorite;
import helpdesk.model.Technicien;
import helpdesk.services.TechnicienService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Tests du service des techniciens avec des DAO factices (sans base de donnees)
class TechnicienServiceTest {

    private FakeIncidentDao incidentDao;
    private TechnicienService service;

    @BeforeEach
    void preparer() {
        incidentDao = new FakeIncidentDao();
        service = new TechnicienServiceImpl(new FakeTechnicienDao(), incidentDao);
    }

    @Test
    void ajouterUnTechnicienValide() throws BusinessException {
        Technicien technicien = service.ajouterTechnicien("Omar Alaoui", "omar@mail.com", "Reseau");

        assertTrue(technicien.getId() > 0);
        assertEquals(1, service.getTechniciens().size());
    }

    @Test
    void ajouterSansNomEstRefuse() {
        BusinessException erreur = assertThrows(BusinessException.class,
                () -> service.ajouterTechnicien("", "omar@mail.com", "Reseau"));

        assertEquals("Le nom est obligatoire.", erreur.getMessage());
    }

    @Test
    void ajouterAvecEmailInvalideEstRefuse() {
        BusinessException erreur = assertThrows(BusinessException.class,
                () -> service.ajouterTechnicien("Omar", "abc", "Reseau"));

        assertEquals("L'email n'est pas valide.", erreur.getMessage());
    }

    @Test
    void ajouterSansSpecialiteEstRefuse() {
        assertThrows(BusinessException.class,
                () -> service.ajouterTechnicien("Omar", "omar@mail.com", "  "));
    }

    @Test
    void modifierUnTechnicien() throws BusinessException {
        Technicien technicien = service.ajouterTechnicien("Omar", "omar@mail.com", "Reseau");

        service.modifierTechnicien(technicien.getId(), "Omar Alaoui", "omar@mail.com", "Logiciel");

        Technicien lu = service.trouverTechnicien(technicien.getId());
        assertEquals("Omar Alaoui", lu.getNom());
        assertEquals("Logiciel", lu.getSpecialite());
    }

    @Test
    void trouverUnTechnicienInexistantEstRefuse() {
        assertThrows(BusinessException.class, () -> service.trouverTechnicien(99));
    }

    @Test
    void supprimerUnTechnicienSansIncident() throws BusinessException {
        Technicien technicien = service.ajouterTechnicien("Omar", "omar@mail.com", "Reseau");

        service.supprimerTechnicien(technicien.getId());

        assertEquals(0, service.getTechniciens().size());
    }

    @Test
    void supprimerUnTechnicienAvecIncidentsEstRefuse() throws BusinessException {
        Technicien technicien = service.ajouterTechnicien("Omar", "omar@mail.com", "Reseau");
        Incident incident = new Incident(0, "Panne", "Description", Categorie.RESEAU, Priorite.HAUTE, null);
        incident.setTechnicien(technicien);
        incidentDao.ajouter(incident);

        BusinessException erreur = assertThrows(BusinessException.class,
                () -> service.supprimerTechnicien(technicien.getId()));

        assertEquals("Ce technicien a des incidents affectés.", erreur.getMessage());
        assertEquals(1, service.getTechniciens().size());
        assertEquals(1, service.nombreIncidentsAffectes(technicien.getId()));
    }
}