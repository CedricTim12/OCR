package be.he2b.esi.traductionocr.repository;

import be.he2b.esi.traductionocr.exception.RepositoryException;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * The {@code ConnectionManager} class is responsible for managing a single
 * database connection. It uses the Singleton pattern to ensure that only one
 * instance of {@link Connection} is used throughout the application.
 * <p>
 * Connection parameters are read from a configuration file {@code database.properties}
 * located in the classpath.
 */
class ConnectionManager {
    private static Connection connection;

    /**
     * Private constructor to prevent instantiation.
     */
    private ConnectionManager() {
    }

    /**
     * Loads database configuration properties from
     * the {@code database.properties} file.
     *
     * @return a {@link Properties} object containing configuration information.
     * @throws RepositoryException if the file is not found or unreadable.
     */
    private static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream input = ConnectionManager.class.getClassLoader().getResourceAsStream("be/he2b/esi/traductionocr/database.properties")) {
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
     * Returns a single instance of {@link Connection}. If no connection
     * exists yet, it is initialized from the loaded properties.
     *
     * @return a single instance of {@link Connection}
     * @throws RepositoryException if the connection fails.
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
     * Closes the database connection if it is open.
     *
     * @throws RepositoryException if closing fails.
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
