package be.he2b.esi.traductionocr.repository;

import be.he2b.esi.traductionocr.dto.TranslatedFileDto;
import be.he2b.esi.traductionocr.dto.UserDto;

import java.nio.file.Path;
import java.nio.file.Paths;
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

    List<UserDto> findAllUsers() {
        List<UserDto> users = new ArrayList<>();
        String sql = "SELECT * FROM Users";
        try (PreparedStatement stmt = connection.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");

                UserDto user = new UserDto(id, name);
                users.add(user);
            }
        } catch (SQLException e) {
            throw new RepositoryException("findAll error", e);
        }
        return users;
    }

    Optional<UserDto> findUserById(int id) {
        String sql = """
                SELECT 
                    * 
                FROM 
                    Users 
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
            throw new RepositoryException("findById error", e);
        }
        return Optional.empty();
    }

    Optional<UserDto> findUserByName(String name) {
        String sql = """
                SELECT 
                    * 
                FROM 
                    Users 
                WHERE 
                    name = ?
                """.stripIndent();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, name);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("id");

                    UserDto user = new UserDto(id, name);

                    return Optional.of(user);
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("findById error", e);
        }
        return Optional.empty();
    }

    private int insertUser(UserDto user) {
        String sql = """
                INSERT INTO 
                    Users (name) 
                VALUES 
                    (?)
                """;
        try (PreparedStatement stmt = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, user.name());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            throw new RepositoryException("insertUser error", e);
        }
        return -1;
    }

    private int updateUser(UserDto user) {
        String sql = """
                UPDATE Users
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
            throw new RepositoryException("updateUser error", e);
        }
        return updatedRows; // Retourne le nombre de lignes affectées
    }

    public int saveUser(UserDto user) {
        int result = -1;
        String sql = "SELECT COUNT(*) FROM Users WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, user.id());
            ResultSet rs = stmt.executeQuery();
            boolean found = rs.next() && rs.getInt(1) > 0;
            if (found) {
                if (this.updateUser(user) > 0) {
                    result = user.id();
                }
            } else {
                result = this.insertUser(user);
            }
            return result;
        } catch (SQLException e) {
            throw new RepositoryException("saveUser error", e);
        }
    }

    void deleteUser(int id) {
        String sql = "DELETE FROM Users WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("deleteUser error", e);
        }
    }

    Optional<Path> getTranslation(int id) {
        String sql = """
                SELECT path
                FROM TranslatedFiles tf
                WHERE tf.id = ?
                """.stripIndent();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.first()) {
                String path = rs.getString("path");
                return Optional.of(Paths.get(path));
            }

        } catch (SQLException e) {
            throw new RepositoryException("getTranslation error", e);
        }

        return Optional.empty();
    }

    public List<Path> getAllTranslationByUserId(int id) {
        List<Path> paths = new ArrayList<>();
        String sql = "SELECT path FROM translated_files WHERE user_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id); // Correction : placement correct de setInt()
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    paths.add(Paths.get(rs.getString("path")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("getAllTranslationByUserId error", e);
        }

        return paths;
    }

}
