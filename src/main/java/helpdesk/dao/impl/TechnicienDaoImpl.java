package helpdesk.dao.impl;

import helpdesk.dao.TechnicienDao;
import helpdesk.model.Technicien;
import helpdesk.utils.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// Implementation JDBC du DAO des techniciens (aucune regle metier ici)
public class TechnicienDaoImpl implements TechnicienDao {

    private static final String SQL_INSERT =
            "INSERT INTO technicien (nom, email, specialite) VALUES (?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE technicien SET nom = ?, email = ?, specialite = ? WHERE id = ?";
    private static final String SQL_DELETE =
            "DELETE FROM technicien WHERE id = ?";
    private static final String SQL_SELECT_ID =
            "SELECT id, nom, email, specialite FROM technicien WHERE id = ?";
    private static final String SQL_SELECT_ALL =
            "SELECT id, nom, email, specialite FROM technicien ORDER BY id";
    private static final String SQL_SEARCH =
            "SELECT id, nom, email, specialite FROM technicien "
            + "WHERE nom LIKE ? OR email LIKE ? OR specialite LIKE ? ORDER BY id";

    @Override
    public Technicien ajouter(Technicien technicien) throws SQLException {
        try (Connection connexion = DBConnection.getConnection();
             PreparedStatement requete = connexion.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            requete.setString(1, technicien.getNom());
            requete.setString(2, technicien.getEmail());
            requete.setString(3, technicien.getSpecialite());
            requete.executeUpdate();

            try (ResultSet cles = requete.getGeneratedKeys()) {
                if (cles.next()) {
                    return new Technicien(cles.getInt(1), technicien.getNom(),
                            technicien.getEmail(), technicien.getSpecialite());
                }
            }
            throw new SQLException("Aucun identifiant genere pour le technicien.");
        }
    }

    @Override
    public void modifier(Technicien technicien) throws SQLException {
        try (Connection connexion = DBConnection.getConnection();
             PreparedStatement requete = connexion.prepareStatement(SQL_UPDATE)) {

            requete.setString(1, technicien.getNom());
            requete.setString(2, technicien.getEmail());
            requete.setString(3, technicien.getSpecialite());
            requete.setInt(4, technicien.getId());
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
    public Technicien trouverParId(int id) throws SQLException {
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
    public List<Technicien> lister() throws SQLException {
        List<Technicien> techniciens = new ArrayList<>();
        try (Connection connexion = DBConnection.getConnection();
             PreparedStatement requete = connexion.prepareStatement(SQL_SELECT_ALL);
             ResultSet resultat = requete.executeQuery()) {

            while (resultat.next()) {
                techniciens.add(depuisLigne(resultat));
            }
        }
        return techniciens;
    }

    @Override
    public List<Technicien> rechercher(String motCle) throws SQLException {
        List<Technicien> techniciens = new ArrayList<>();
        String motif = "%" + motCle + "%";
        try (Connection connexion = DBConnection.getConnection();
             PreparedStatement requete = connexion.prepareStatement(SQL_SEARCH)) {

            requete.setString(1, motif);
            requete.setString(2, motif);
            requete.setString(3, motif);
            try (ResultSet resultat = requete.executeQuery()) {
                while (resultat.next()) {
                    techniciens.add(depuisLigne(resultat));
                }
            }
        }
        return techniciens;
    }

    // transforme une ligne du ResultSet en objet Technicien
    private Technicien depuisLigne(ResultSet resultat) throws SQLException {
        return new Technicien(
                resultat.getInt("id"),
                resultat.getString("nom"),
                resultat.getString("email"),
                resultat.getString("specialite"));
    }
}