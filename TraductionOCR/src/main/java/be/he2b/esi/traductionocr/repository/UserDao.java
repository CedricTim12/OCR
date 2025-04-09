package be.he2b.esi.traductionocr.repository;

import be.he2b.esi.traductionocr.dto.UserDto;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class UserDao {
    private final Connection connection;

    public UserDao(Connection connection) {
        this.connection = Objects.requireNonNull(connection, "Connexion requise");
    }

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


    Optional <UserDto> findById(int id) {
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
                    users (id, name) 
                VALUES 
                    (?, ?)
                """;
        try (PreparedStatement stmt = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, user.id());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1); // Retourne l'ID généré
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
                    name = ?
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

    void delete(int id) {
        String sql = "DELETE FROM users WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Suppression impossible", e);
        }
    }

    Optional<Path> getTranslation(int id){
        String sql = """
                """.stripIndent();

        return Optional.empty();
    }
}
