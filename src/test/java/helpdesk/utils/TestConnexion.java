package helpdesk.utils;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// Classe de test manuelle : verifie la connexion a la base (a lancer avec "Run")
public class TestConnexion {

    public static void main(String[] args) {
        try (Connection connexion = DBConnection.getConnection();
             Statement requete = connexion.createStatement()) {

            try (ResultSet rs = requete.executeQuery("SELECT DB_NAME() AS base, SUSER_SNAME() AS utilisateur")) {
                rs.next();
                System.out.println("Connexion reussie.");
                System.out.println("Base : " + rs.getString("base"));
                System.out.println("Utilisateur : " + rs.getString("utilisateur"));
            }

            for (String table : new String[] {"technicien", "demandeur", "incident"}) {
                try (ResultSet rs = requete.executeQuery("SELECT COUNT(*) FROM " + table)) {
                    rs.next();
                    System.out.println("Table " + table + " : " + rs.getInt(1) + " ligne(s)");
                }
            }

        } catch (SQLException e) {
            System.out.println("Echec de la connexion : " + e.getMessage());
        }
    }
}