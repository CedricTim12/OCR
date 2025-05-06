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
     * Récupère tous les utilisateurs de la base de données.
     *
     * @return une liste de {@link UserDto}
     * @throws RepositoryException si une erreur survient lors de l'accès à la base de données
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
     * Recherche un utilisateur par son ID.
     *
     * @param id l'identifiant de l'utilisateur
     * @return un {@code Optional} contenant l'utilisateur, ou vide si non trouvé
     * @throws RepositoryException si une erreur survient lors de l'accès à la base de données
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
     * Insère un nouvel utilisateur dans la base de données.
     *
     * @param user l'utilisateur à insérer
     * @return l'ID généré pour l'utilisateur inséré
     * @throws RepositoryException si une erreur survient lors de l'insertion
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
     * Met à jour un utilisateur existant dans la base de données.
     *
     * @param user l'utilisateur à mettre à jour
     * @return le nombre de lignes affectées
     * @throws RepositoryException si une erreur survient lors de la mise à jour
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
     * Sauvegarde un utilisateur dans la base de données (insertion ou mise à jour).
     * Vérifie d'abord si l'utilisateur existe déjà.
     *
     * @param user l'utilisateur à sauvegarder
     * @return l'ID de l'utilisateur sauvegardé
     * @throws IllegalArgumentException si le nom de l'utilisateur est vide
     * @throws RepositoryException      si une erreur survient lors de l'opération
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
     * Recherche un utilisateur par son nom.
     *
     * @param name le nom de l'utilisateur (non sensible à la casse)
     * @return un {@code Optional} contenant l'utilisateur, ou vide si non trouvé
     * @throws RepositoryException si une erreur survient lors de la recherche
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
     * Supprime un utilisateur de la base de données.
     *
     * @param id l'identifiant de l'utilisateur à supprimer
     * @throws RepositoryException si l'utilisateur n'est pas trouvé ou si une erreur survient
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