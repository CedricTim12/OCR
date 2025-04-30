package be.he2b.esi.traductionocr.repository;

import be.he2b.esi.traductionocr.dto.UserDto;

import java.nio.file.Path;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class UserDao {
    private final Connection connection;

    public UserDao(Connection connection) {
        this.connection = Objects.requireNonNull(connection, "Connexion requise");
    }

    /**
     * Returns a list of all users
     * @return users: List<UserDto>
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
     * @param id : int
     * @return Optional<UserDto>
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
        return updatedRows; // Retourne le nombre de lignes affectées
    }

    public int save(UserDto user) {
        if (user.name() == null || user.name().trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom de l'utilisateur ne peut pas être vide.");
        }

        int result = -1;
        String sql = "SELECT COUNT(*) FROM users WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, user.id());
            ResultSet rs = stmt.executeQuery();
            boolean found = rs.next() && rs.getInt(1) > 0;
            if (found) {
                if (this.update(user) > 0) {
                    result = user.id();
                }
            } else {
                result = this.insert(user);
            }
            return result;
        } catch (SQLException e) {
            throw new RepositoryException("Recherche impossible", e);
        }
    }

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
