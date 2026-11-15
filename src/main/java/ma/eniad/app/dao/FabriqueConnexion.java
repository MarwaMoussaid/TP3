package ma.eniad.app.dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class FabriqueConnexion {

    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input = FabriqueConnexion.class.getClassLoader()
                .getResourceAsStream("db.properties")) {

            if (input == null) {
                throw new DonneesException("Fichier db.properties introuvable");
            }

            PROPERTIES.load(input);

        } catch (IOException e) {
            throw new DonneesException("Erreur de lecture du fichier db.properties", e);
        }
    }

    public static Connection obtenirConnexion() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            return DriverManager.getConnection(
                    PROPERTIES.getProperty("db.url"),
                    PROPERTIES.getProperty("db.user"),
                    PROPERTIES.getProperty("db.password")
            );
        } catch (ClassNotFoundException | SQLException e) {
            throw new DonneesException("Impossible de se connecter à la base de données", e);
        }
    }
}