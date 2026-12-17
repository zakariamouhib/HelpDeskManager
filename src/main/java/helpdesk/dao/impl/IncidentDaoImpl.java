package helpdesk.dao.impl;

import helpdesk.dao.IncidentDao;
import helpdesk.model.Categorie;
import helpdesk.model.Demandeur;
import helpdesk.model.Incident;
import helpdesk.model.Priorite;
import helpdesk.model.Statut;
import helpdesk.model.Technicien;
import helpdesk.utils.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

// Implementation JDBC du DAO des incidents (aucune regle metier ici)
public class IncidentDaoImpl implements IncidentDao {

    // requete de base : l'incident avec son demandeur et son technicien (LEFT JOIN : ils peuvent etre absents)
    private static final String SQL_SELECT =
            "SELECT i.id, i.titre, i.description, i.date_creation, i.priorite, i.statut, i.categorie, "
            + "d.id AS demandeur_id, d.nom AS demandeur_nom, d.email AS demandeur_email, "
            + "t.id AS technicien_id, t.nom AS technicien_nom, t.email AS technicien_email, "
            + "t.specialite AS technicien_specialite "
            + "FROM incident i "
            + "LEFT JOIN demandeur d ON d.id = i.demandeur_id "
            + "LEFT JOIN technicien t ON t.id = i.technicien_id ";

    private static final String SQL_INSERT =
            "INSERT INTO incident (titre, description, date_creation, priorite, statut, categorie, "
            + "demandeur_id, technicien_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE incident SET titre = ?, description = ?, priorite = ?, statut = ?, categorie = ?, "
            + "technicien_id = ? WHERE id = ?";
    private static final String SQL_DELETE =
            "DELETE FROM incident WHERE id = ?";
    private static final String SQL_SELECT_ID =
            SQL_SELECT + "WHERE i.id = ?";
    private static final String SQL_SELECT_ALL =
            SQL_SELECT + "ORDER BY i.id";
    private static final String SQL_SEARCH =
            SQL_SELECT + "WHERE CAST(i.id AS VARCHAR(20)) = ? OR i.titre LIKE ? OR i.description LIKE ? "
            + "ORDER BY i.id";
    private static final String SQL_COUNT_TECHNICIEN =
            "SELECT COUNT(*) FROM incident WHERE technicien_id = ?";
    private static final String SQL_COUNT_DEMANDEUR =
            "SELECT COUNT(*) FROM incident WHERE demandeur_id = ?";

    @Override
    public Incident ajouter(Incident incident) throws SQLException {
        try (Connection connexion = DBConnection.getConnection();
             PreparedStatement requete = connexion.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            requete.setString(1, incident.getTitre());
            requete.setString(2, incident.getDescription());
            requete.setDate(3, Date.valueOf(incident.getDateCreation()));
            requete.setString(4, incident.getPriorite().name());
            requete.setString(5, incident.getStatut().name());
            requete.setString(6, incident.getCategorie().name());
            definirEntier(requete, 7, incident.getDemandeur() == null ? null : incident.getDemandeur().getId());
            definirEntier(requete, 8, incident.getTechnicien() == null ? null : incident.getTechnicien().getId());
            requete.executeUpdate();

            try (ResultSet cles = requete.getGeneratedKeys()) {
                if (cles.next()) {
                    return new Incident(cles.getInt(1), incident.getTitre(), incident.getDescription(),
                            incident.getDateCreation(), incident.getPriorite(), incident.getStatut(),
                            incident.getCategorie(), incident.getDemandeur(), incident.getTechnicien());
                }
            }
            throw new SQLException("Aucun identifiant genere pour l'incident.");
        }
    }

    @Override
    public void modifier(Incident incident) throws SQLException {
        try (Connection connexion = DBConnection.getConnection();
             PreparedStatement requete = connexion.prepareStatement(SQL_UPDATE)) {

            requete.setString(1, incident.getTitre());
            requete.setString(2, incident.getDescription());
            requete.setString(3, incident.getPriorite().name());
            requete.setString(4, incident.getStatut().name());
            requete.setString(5, incident.getCategorie().name());
            definirEntier(requete, 6, incident.getTechnicien() == null ? null : incident.getTechnicien().getId());
            requete.setInt(7, incident.getId());
            requete.executeUpdate();
        }
    }

    @Override
    public void supprimer(int id) throws SQLException {
        try (Connection connexion = DBConnection.getConnection();
             PreparedStatement requete = connexion.prepareStatement(SQL_DELETE)) {

            requete.setInt(1, id);
            requete.executeUpdate();
        }
    }

    @Override
    public Incident trouverParId(int id) throws SQLException {
        try (Connection connexion = DBConnection.getConnection();
             PreparedStatement requete = connexion.prepareStatement(SQL_SELECT_ID)) {

            requete.setInt(1, id);
            try (ResultSet resultat = requete.executeQuery()) {
                if (resultat.next()) {
                    return depuisLigne(resultat);
                }
                return null;
            }
        }
    }

    @Override
    public List<Incident> lister() throws SQLException {
        List<Incident> incidents = new ArrayList<>();
        try (Connection connexion = DBConnection.getConnection();
             PreparedStatement requete = connexion.prepareStatement(SQL_SELECT_ALL);
             ResultSet resultat = requete.executeQuery()) {

            while (resultat.next()) {
                incidents.add(depuisLigne(resultat));
            }
        }
        return incidents;
    }

    @Override
    public List<Incident> rechercher(String motCle) throws SQLException {
        List<Incident> incidents = new ArrayList<>();
        String motif = "%" + motCle + "%";
        try (Connection connexion = DBConnection.getConnection();
             PreparedStatement requete = connexion.prepareStatement(SQL_SEARCH)) {

            requete.setString(1, motCle);   // recherche exacte par identifiant
            requete.setString(2, motif);    // titre contenant le mot-cle
            requete.setString(3, motif);    // description contenant le mot-cle
            try (ResultSet resultat = requete.executeQuery()) {
                while (resultat.next()) {
                    incidents.add(depuisLigne(resultat));
                }
            }
        }
        return incidents;
    }

    @Override
    public int compterParTechnicien(int technicienId) throws SQLException {
        return compter(SQL_COUNT_TECHNICIEN, technicienId);
    }

    @Override
    public int compterParDemandeur(int demandeurId) throws SQLException {
        return compter(SQL_COUNT_DEMANDEUR, demandeurId);
    }

    private int compter(String sql, int id) throws SQLException {
        try (Connection connexion = DBConnection.getConnection();
             PreparedStatement requete = connexion.prepareStatement(sql)) {

            requete.setInt(1, id);
            try (ResultSet resultat = requete.executeQuery()) {
                resultat.next();
                return resultat.getInt(1);
            }
        }
    }

    // une cle etrangere peut etre NULL : on utilise setNull dans ce cas
    private void definirEntier(PreparedStatement requete, int position, Integer valeur) throws SQLException {
        if (valeur == null) {
            requete.setNull(position, Types.INTEGER);
        } else {
            requete.setInt(position, valeur);
        }
    }

    // transforme une ligne du ResultSet (incident + demandeur + technicien) en objet Incident
    private Incident depuisLigne(ResultSet resultat) throws SQLException {
        Demandeur demandeur = null;
        int idDemandeur = resultat.getInt("demandeur_id");
        if (!resultat.wasNull()) {
            demandeur = new Demandeur(idDemandeur,
                    resultat.getString("demandeur_nom"),
                    resultat.getString("demandeur_email"));
        }

        Technicien technicien = null;
        int idTechnicien = resultat.getInt("technicien_id");
        if (!resultat.wasNull()) {
            technicien = new Technicien(idTechnicien,
                    resultat.getString("technicien_nom"),
                    resultat.getString("technicien_email"),
                    resultat.getString("technicien_specialite"));
        }

        return new Incident(
                resultat.getInt("id"),
                resultat.getString("titre"),
                resultat.getString("description"),
                resultat.getDate("date_creation").toLocalDate(),
                Priorite.valueOf(resultat.getString("priorite")),
                Statut.valueOf(resultat.getString("statut")),
                Categorie.valueOf(resultat.getString("categorie")),
                demandeur,
                technicien);
    }
}