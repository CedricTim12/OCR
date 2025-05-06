package be.he2b.esi.traductionocr.repository;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * La classe {@code ConnectionManager} est responsable de la gestion d'une connexion
 * unique à la base de données. Elle utilise le pattern Singleton pour s'assurer
 * qu'une seule instance de {@link Connection} est utilisée dans toute l'application.
 * <p>
 * Les paramètres de connexion sont lus depuis un fichier de configuration
 * {@code database.properties}, situé dans le classpath.
 */
class ConnectionManager {
    private static Connection connection;

    /**
     * Constructeur privé pour empêcher l'instanciation.
     */
    private ConnectionManager() {
    }

    /**
     * Charge les propriétés de configuration de la base de données depuis
     * le fichier {@code database.properties}.
     *
     * @return un objet {@link Properties} contenant les informations de configuration.
     * @throws RepositoryException si le fichier n'est pas trouvé ou illisible.
     */
    private static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream input = ConnectionManager.class.getClassLoader()
                .getResourceAsStream("be/he2b/esi/traductionocr/database.properties")) {
            if (input == null) {
                throw new RepositoryException("Fichier database properties introuvable !", new FileNotFoundException());
            }
            properties.load(input);
        } catch (IOException e) {
            throw new RepositoryException("Propriétés illisibles", e);
        }
        return properties;
    }

    /**
     * Retourne une instance unique de {@link Connection}. Si aucune connexion
     * n'existe encore, elle est initialisée à partir des propriétés chargées.
     *
     * @return une instance unique de {@link Connection}
     * @throws RepositoryException si la connexion échoue.
     */
    static Connection getConnection() {
        if (connection == null) {
            try {
                Properties config = loadProperties();
                String url = config.getProperty("db.url");
                String user = config.getProperty("db.user");
                String password = config.getProperty("db.password");
                connection = DriverManager.getConnection(url, user, password);
            } catch (SQLException ex) {
                throw new RepositoryException("Connexion impossible", ex);
            }
        }
        return connection;
    }

    /**
     * Ferme la connexion à la base de données si elle est ouverte.
     *
     * @throws RepositoryException si la fermeture échoue.
     */
    static void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException ex) {
            throw new RepositoryException("Fermeture impossible", ex);
        }
    }
}
