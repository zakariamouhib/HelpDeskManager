package helpdesk.utils;

import helpdesk.dao.DemandeurDao;
import helpdesk.dao.IncidentDao;
import helpdesk.dao.TechnicienDao;
import helpdesk.dao.impl.DemandeurDaoImpl;
import helpdesk.dao.impl.IncidentDaoImpl;
import helpdesk.dao.impl.TechnicienDaoImpl;
import helpdesk.services.DemandeurService;
import helpdesk.services.IncidentService;
import helpdesk.services.TechnicienService;
import helpdesk.services.impl.DemandeurServiceImpl;
import helpdesk.services.impl.IncidentServiceImpl;
import helpdesk.services.impl.TechnicienServiceImpl;

// Point unique ou sont assembles les DAO et les services de l'application.
// Les controleurs ne connaissent que les interfaces des services.
public final class ServiceFactory {

    private static final IncidentDao INCIDENT_DAO = new IncidentDaoImpl();
    private static final TechnicienDao TECHNICIEN_DAO = new TechnicienDaoImpl();
    private static final DemandeurDao DEMANDEUR_DAO = new DemandeurDaoImpl();

    private static final IncidentService INCIDENTS = new IncidentServiceImpl(INCIDENT_DAO, TECHNICIEN_DAO);
    private static final TechnicienService TECHNICIENS = new TechnicienServiceImpl(TECHNICIEN_DAO, INCIDENT_DAO);
    private static final DemandeurService DEMANDEURS = new DemandeurServiceImpl(DEMANDEUR_DAO, INCIDENT_DAO);

    private ServiceFactory() {
        // classe utilitaire : pas d'instance
    }

    public static IncidentService incidents() {
        return INCIDENTS;
    }

    public static TechnicienService techniciens() {
        return TECHNICIENS;
    }

    public static DemandeurService demandeurs() {
        return DEMANDEURS;
    }
}