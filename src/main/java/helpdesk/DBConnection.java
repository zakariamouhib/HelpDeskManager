package helpdesk.utils;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// Classe unique de connexion JDBC, utilisee par toute l'application
public class DBConnection {

    private static final String FICHIER_CONFIG = "/db.properties";

    private static final String URL;
    private static final String UTILISATEUR;
    private static final String MOT_DE_PASSE;

    // le fichier est lu une seule fois, au chargement de la classe
    static {
        Properties config = new Properties();
        try (InputStream flux = DBConnection.class.getResourceAsStream(FICHIER_CONFIG)) {
            if (flux == null) {
                throw new IllegalStateException("Fichier de configuration introuvable : " + FICHIER_CONFIG);
            }
            config.load(flux);
        } catch (IOException e) {
            throw new IllegalStateException("Lecture impossible du fichier " + FICHIER_CONFIG, e);
        }
        URL = config.getProperty("db.url");
        UTILISATEUR = config.getProperty("db.user");
        MOT_DE_PASSE = config.getProperty("db.password");
    }

    private DBConnection() {
        // classe utilitaire : pas d'instance
    }

    // ouvre une nouvelle connexion ; l'appelant la ferme (try-with-resources)
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, UTILISATEUR, MOT_DE_PASSE);
    }
}