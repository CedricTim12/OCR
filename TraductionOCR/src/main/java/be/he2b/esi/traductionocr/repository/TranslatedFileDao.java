package be.he2b.esi.traductionocr.repository;

import be.he2b.esi.traductionocr.dto.TranslatedFileDto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TranslatedFileDao {
    private final Connection connection;

    public TranslatedFileDao(Connection connection) {
        this.connection = connection;
    }

    public List<TranslatedFileDto> findAllTranslatedFiles() {
        List<TranslatedFileDto> files = new ArrayList<>();
        String sql = "SELECT * FROM TranslatedFiles";
        try (PreparedStatement stmt = connection.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                files.add(mapRowToFile(rs));
            }
        } catch (SQLException e) {
            throw new RepositoryException("findAll error", e);
        }
        return files;
    }

    public Optional<TranslatedFileDto> findTranslatedFilesById(int id) {
        String sql = "SELECT * FROM TranslatedFiles WHERE user = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToFile(rs));
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("findById error", e);
        }
        return Optional.empty();
    }

    public int saveTranslatedFile(TranslatedFileDto file) {
        try {
            if (existsById(file.id())) {
                return updateTranslatedFile(file);
            } else {
                return insertTranslatedFile(file);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur lors de la sauvegarde", e);
        }
    }

    private boolean existsById(int id) throws SQLException {
        String sql = "SELECT 1 FROM TranslatedFiles WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeQuery().next();
        }
    }

    private int insertTranslatedFile(TranslatedFileDto file) {
        String sql = """
                INSERT INTO TranslatedFiles (user, name, path, originalFileName) 
                VALUES (?, ?, ?, ?)
                """;
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, file.user());
            stmt.setString(2, file.name());
            stmt.setString(3, file.path());
            stmt.setString(4, file.originalFileName());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            throw new RepositoryException("insertTranslatedFile error", e);
        }
        return -1;
    }

    private int updateTranslatedFile(TranslatedFileDto file) {
        String sql = """
                UPDATE TranslatedFiles
                SET name = ?, path = ?, originalFileName = ?
                WHERE id = ?
                """;
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, file.name());
            stmt.setString(2, file.path());
            stmt.setString(3, file.originalFileName());
            stmt.setInt(4, file.id());
            return stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("updateTranslatedFile error", e);
        }
    }

    public void deleteTranslatedFile(int id) {
        String sql = "DELETE FROM TranslatedFiles WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("deleteTranslatedFile error", e);
        }
    }

    private TranslatedFileDto mapRowToFile(ResultSet rs) throws SQLException {
        return new TranslatedFileDto(rs.getInt("id"), rs.getInt("user"), rs.getString("name"), rs.getString("path"), rs.getString("originalFileName"));
    }
}
