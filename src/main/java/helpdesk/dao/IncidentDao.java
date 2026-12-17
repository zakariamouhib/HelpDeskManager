package helpdesk.dao;

import helpdesk.model.Incident;

import java.sql.SQLException;

public interface IncidentDao extends IDao<Incident> {

    // nombre d'incidents affectes a un technicien (utile pour les regles de suppression)
    int compterParTechnicien(int technicienId) throws SQLException;

    // nombre d'incidents declares par un demandeur
    int compterParDemandeur(int demandeurId) throws SQLException;
}