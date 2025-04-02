package be.he2b.esi.traductionocr.repository;

import be.he2b.esi.traductionocr.dto.TranslatedFileDto;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.sql.Connection;

public class TranslatedFileDao {
    private final Connection connection;

    public TranslatedFileDao(Connection connection) {
        this.connection = connection;
    }

    List<TranslatedFileDto> findAllTranslatedFiles() {
        List<TranslatedFileDto> files = new ArrayList<>();
        String sql = "SELECT * FROM TranslatedFiles";
        try (PreparedStatement stmt = connection.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                int user = rs.getInt("user");
                String path = rs.getString("path");

                TranslatedFileDto file = new TranslatedFileDto(id, user, path);
                files.add(file);
            }
        } catch (SQLException e) {
            throw new RepositoryException("findAll error", e);
        }
        return files;
    }

    Optional<TranslatedFileDto> findTranslatedFileById(int id) {
        String sql = """
                SELECT 
                    * 
                FROM 
                    TranslatedFiles 
                WHERE 
                    id = ?
                """.stripIndent();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int user = rs.getInt("user");
                    String path = rs.getString("path");

                    TranslatedFileDto file = new TranslatedFileDto(id, user, path);

                    return Optional.of(file);
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("findById error", e);
        }
        return Optional.empty();
    }

    private int insertTranslatedFile(TranslatedFileDto file) {
        String sql = """
                INSERT INTO 
                    TranslatedFiles (id, user, name, path, fileName) 
                VALUES 
                    (?, ?, ?)
                """;
        try (PreparedStatement stmt = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, file.id());
            stmt.setInt(2, file.user());
            stmt.setString(3, file.path());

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

    private int updateTranslatedFile(TranslatedFileDto user) {
        String sql = """
                UPDATE TranslatedFiles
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

    public int saveTranslatedFile(TranslatedFileDto user) {
        int result = -1;
        String sql = "SELECT COUNT(*) FROM TranslatedFiles WHERE id = ?";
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

    void deleteTranslatedFile(int id) {
        String sql = "DELETE FROM TranslatedFiles WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("deleteUser error", e);
        }
    }
}
