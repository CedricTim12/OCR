package be.he2b.esi.traductionocr.repository;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

class ConnectionManager {
    private static Connection connection;

    //Private constructor to hide public implicit one
    private ConnectionManager(){}
    private static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream input = ConnectionManager.class.getClassLoader().getResourceAsStream("be/he2b/esi/traductionocr/database.properties")) {
            if (input == null) {
                throw new RepositoryException("Fichier database properties introuvable !", new FileNotFoundException(""));
            }
            properties.load(input);
        } catch (IOException e) {
            throw new RepositoryException("Propriétés illisibles", e);
        }
        return properties;
    }


    static Connection getConnection() {
        if (connection == null) {
            try {
                loadProperties();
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
