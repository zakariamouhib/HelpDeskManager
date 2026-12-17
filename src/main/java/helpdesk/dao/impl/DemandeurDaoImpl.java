package helpdesk.dao.impl;

import helpdesk.dao.DemandeurDao;
import helpdesk.model.Demandeur;
import helpdesk.utils.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// Implementation JDBC du DAO des demandeurs (aucune regle metier ici)
public class DemandeurDaoImpl implements DemandeurDao {

    private static final String SQL_INSERT =
            "INSERT INTO demandeur (nom, email) VALUES (?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE demandeur SET nom = ?, email = ? WHERE id = ?";
    private static final String SQL_DELETE =
            "DELETE FROM demandeur WHERE id = ?";
    private static final String SQL_SELECT_ID =
            "SELECT id, nom, email FROM demandeur WHERE id = ?";
    private static final String SQL_SELECT_ALL =
            "SELECT id, nom, email FROM demandeur ORDER BY id";
    private static final String SQL_SEARCH =
            "SELECT id, nom, email FROM demandeur WHERE nom LIKE ? OR email LIKE ? ORDER BY id";

    @Override
    public Demandeur ajouter(Demandeur demandeur) throws SQLException {
        try (Connection connexion = DBConnection.getConnection();
             PreparedStatement requete = connexion.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            requete.setString(1, demandeur.getNom());
            requete.setString(2, demandeur.getEmail());
            requete.executeUpdate();

            try (ResultSet cles = requete.getGeneratedKeys()) {
                if (cles.next()) {
                    return new Demandeur(cles.getInt(1), demandeur.getNom(), demandeur.getEmail());
                }
            }
            throw new SQLException("Aucun identifiant genere pour le demandeur.");
        }
    }

    @Override
    public void modifier(Demandeur demandeur) throws SQLException {
        try (Connection connexion = DBConnection.getConnection();
             PreparedStatement requete = connexion.prepareStatement(SQL_UPDATE)) {

            requete.setString(1, demandeur.getNom());
            requete.setString(2, demandeur.getEmail());
            requete.setInt(3, demandeur.getId());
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
    public Demandeur trouverParId(int id) throws SQLException {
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
    public List<Demandeur> lister() throws SQLException {
        List<Demandeur> demandeurs = new ArrayList<>();
        try (Connection connexion = DBConnection.getConnection();
             PreparedStatement requete = connexion.prepareStatement(SQL_SELECT_ALL);
             ResultSet resultat = requete.executeQuery()) {

            while (resultat.next()) {
                demandeurs.add(depuisLigne(resultat));
            }
        }
        return demandeurs;
    }

    @Override
    public List<Demandeur> rechercher(String motCle) throws SQLException {
        List<Demandeur> demandeurs = new ArrayList<>();
        String motif = "%" + motCle + "%";
        try (Connection connexion = DBConnection.getConnection();
             PreparedStatement requete = connexion.prepareStatement(SQL_SEARCH)) {

            requete.setString(1, motif);
            requete.setString(2, motif);
            try (ResultSet resultat = requete.executeQuery()) {
                while (resultat.next()) {
                    demandeurs.add(depuisLigne(resultat));
                }
            }
        }
        return demandeurs;
    }

    // transforme une ligne du ResultSet en objet Demandeur
    private Demandeur depuisLigne(ResultSet resultat) throws SQLException {
        return new Demandeur(
                resultat.getInt("id"),
                resultat.getString("nom"),
                resultat.getString("email"));
    }
}