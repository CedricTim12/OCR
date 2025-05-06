package be.he2b.esi.traductionocr.repository;

import be.he2b.esi.traductionocr.dto.UserDto;

import java.nio.file.Path;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * DAO (Data Access Object) pour les opérations liées à la table {@code Users}.
 * Fournit des méthodes pour récupérer, insérer, mettre à jour et supprimer des utilisateurs.
 */
public class UserDao {
    private final Connection connection;

    /**
     * Crée une nouvelle instance de {@code UserDao} avec une connexion à la base de données.
     *
     * @param connection la connexion à utiliser pour les opérations SQL (ne peut pas être null)
     * @throws NullPointerException si la connexion est null
     */
    public UserDao(Connection connection) {
        this.connection = Objects.requireNonNull(connection, "Connexion requise");
    }

    /**
     * Returns a list of all users
     * @return List<UserDto> {@link UserDto}
     * @throws RepositoryException if an error occurs during db access
     */
    List<UserDto> findAll() {
        List<UserDto> users = new ArrayList<>();
        String sql = "SELECT * FROM users";
        try (PreparedStatement stmt = connection.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");

                UserDto user = new UserDto(id, name);
                users.add(user);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Selection impossible", e);
        }
        return users;
    }

    /**
     * Return the user found with given id
     * @param id : int. The user's id
     * @return Optional<UserDto> {@code Optional}
     * @throws RepositoryException if an error occurs during db access
     */
    Optional<UserDto> findById(int id) {
        String sql = """
                SELECT
                    *
                FROM
                    users
                WHERE
                    id = ?
                """.stripIndent();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String name = rs.getString("name");

                    UserDto user = new UserDto(id, name);

                    return Optional.of(user);
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Selection impossible", e);
        }
        return Optional.empty();
    }

    /**
     * Insert a new user in the database
     * @param user the user to insert
     * @return int. The user's id
     * @throws RepositoryException if an error occurs during database insertion
     */
    private int insert(UserDto user) {
        String sql = """
                INSERT INTO 
                    users (name) 
                VALUES 
                    (UPPER(?))
                """;

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, user.name());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Insertion impossible", e);
        }
        return -1;
    }

    /**
     * Updates the existing user in the database
     * @param user {@link UserDto} the user to insert
     * @return int the amount of lines affected
     * @throws RepositoryException if an error occurs during update
     */
    private int update(UserDto user) {
        String sql = """
                UPDATE users
                SET
                    name = UPPER(?)
                WHERE id = ?
                """;
        int updatedRows = 0;
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, user.name());
            stmt.setInt(2, user.id());
            updatedRows = stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RepositoryException("Sauvegarde impossible", e);
        }
        return updatedRows;
    }

    /**
     * Saves the user in the database (or updates)
     * @param user the user {@link UserDto} to save
     * @return int the id of the user
     * @throws IllegalArgumentException if given user is empty
     * @throws RepositoryException      if an error occurs during database access
     */
    public int save(UserDto user) {
        if (user.name() == null || user.name().trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de l'utilisateur ne peut pas être vide.");
        }

        Optional<UserDto> existing = findByName(user.name());
        if (existing.isPresent()) {
            return existing.get().id();
        }

        if (user.id() > 0 && findById(user.id()).isPresent()) {
            if (update(user) > 0) {
                return user.id();
            }
        }

        return insert(user);
    }

    /**
     * search a user by name
     *
     * @param name the user's name (case-insensitive)
     * @return UserDto {@code Optional}
     * @throws RepositoryException if an error occurs during database access
     */
    public Optional<UserDto> findByName(String name) {
        String sql = "SELECT * FROM users WHERE name = UPPER(?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, name);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return Optional.of(new UserDto(rs.getInt("id"), rs.getString("name")));
            }
        } catch (SQLException e) {
            throw new RepositoryException("Recherche par nom impossible", e);
        }
        return Optional.empty();
    }

    /**
     * Deletes the user in the database
     * @param id the id of the user to delete
     * @throws RepositoryException if the user was not found or an error occurred
     */
    public void delete(int id) {
        String sql = "DELETE FROM Users WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new RepositoryException("Suppression échouée, utilisateur non trouvé", null);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur lors de la suppression de l'utilisateur", e);
        }
    }
}