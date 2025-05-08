package be.he2b.esi.traductionocr.repository;

import be.he2b.esi.traductionocr.dto.TranslatedFileDto;
import be.he2b.esi.traductionocr.exception.RepositoryException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO (Data Access Object) for operations related to the {@code TranslatedFiles} table.
 * Provides methods to retrieve, insert, update, and delete translated files.
 */
public class TranslatedFileDao {
    private final Connection connection;

    /**
     * Creates a new instance of {@code TranslatedFileDao} with a database connection.
     *
     * @param connection the connection to use for SQL operations
     */
    public TranslatedFileDao(Connection connection) {
        this.connection = connection;
    }

    /**
     * Retrieves all translated files from the database.
     *
     * @return a list of {@link TranslatedFileDto}
     */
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

    /**
     * Searches for a translated file by its user ID.
     *
     * @param id the user ID
     * @return an {@code Optional} containing the file, or empty if not found
     */
    public Optional<TranslatedFileDto> findTranslatedFilesById(int id) {
        String sql = "SELECT * FROM TranslatedFiles WHERE user_id = ?";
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

    /**
     * Retrieves all files associated with a given user.
     *
     * @param userId the user's ID
     * @return a list of translated files
     */
    public List<TranslatedFileDto> findAllFilesByUserId(int userId) {
        String query = "SELECT * FROM TranslatedFiles WHERE user_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            List<TranslatedFileDto> files = new ArrayList<>();
            while (rs.next()) {
                files.add(mapRowToFile(rs));
            }
            return files;
        } catch (SQLException e) {
            throw new RepositoryException("Erreur lors de la récupération des fichiers de l'utilisateur", e);
        }
    }

    /**
     * Searches for a translated file by its name.
     *
     * @param fileName the file name
     * @return the found file
     * @throws RepositoryException if an error occurs or the file does not exist
     */
    public TranslatedFileDto findTranslatedFileByName(String fileName) {
        String query = "SELECT * FROM TranslatedFiles WHERE name = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, fileName);
            ResultSet rs = stmt.executeQuery();
            return mapRowToFile(rs);
        } catch (SQLException e) {
            throw new RepositoryException("findTranslatedFileByName error", e);
        }
    }

    /**
     * Saves a new translated file to the database after validation.
     *
     * @param file the file to save
     * @return the generated ID for the inserted file
     */
    public int saveTranslatedFile(TranslatedFileDto file) {
        if (file.name() == null || file.name().trim().isEmpty()) {
            throw new RepositoryException("Le nom du fichier ne peut pas être vide.");
        }

        if (file.name().matches(".*[\\\\/:*?\"<>|].*")) {
            throw new RepositoryException("Le nom du fichier contient des caractères interdits.");
        }

        boolean alreadyExists = fileNameExists(file.name());
        if (alreadyExists) {
            throw new RepositoryException("Un fichier avec ce nom existe déjà.");
        } else {
            return insertTranslatedFile(file);
        }
    }

    /**
     * Deletes a translated file from the database.
     *
     * @param id the ID of the file to delete
     */
    public void deleteTranslatedFile(int id) {
        String sql = "DELETE FROM TranslatedFiles WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("deleteTranslatedFile error", e);
        }
    }

    // Méthodes utilitaires privées

    /**
     * Checks if a file name already exists in the database.
     *
     * @param name the file name
     * @return true if the name exists, false otherwise
     */
    private boolean fileNameExists(String name) {
        try (var stmt = connection.prepareStatement("SELECT COUNT(*) FROM TranslatedFiles WHERE name = ?")) {
            stmt.setString(1, name);
            var rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur lors de la vérification du fichier existant.", e);
        }
        return false;
    }

    /**
     * Inserts a new translated file into the database.
     *
     * @param file the file to insert
     * @return the generated ID
     */
    private int insertTranslatedFile(TranslatedFileDto file) {
        String sql = """
                INSERT INTO TranslatedFiles (user_id, name, originalImage) 
                VALUES (?, ?, ?)
                """;
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, file.user());
            stmt.setString(2, file.name());
            stmt.setString(3, file.originalImage());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            } else {
                throw new RepositoryException("No rows were affected by the insert.", null);
            }
        } catch (SQLException e) {
            throw new RepositoryException("insertTranslatedFile error", e);
        }
        return -1;
    }

    /**
     * Updates an existing translated file in the database.
     *
     * @param file the file to update
     * @return the number of affected rows
     */
    private int updateTranslatedFile(TranslatedFileDto file) {
        String sql = """
                UPDATE TranslatedFiles
                SET name = ?, originalImage = ?
                WHERE id = ?
                """;
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, file.name());
            stmt.setString(2, file.originalImage());
            stmt.setInt(3, file.id());
            return stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("updateTranslatedFile error", e);
        }
    }

    /**
     * Converts a {@link ResultSet} row into a {@link TranslatedFileDto}.
     *
     * @param rs the result set positioned on a valid row
     * @return the corresponding DTO
     * @throws SQLException if a data access error occurs
     */
    private TranslatedFileDto mapRowToFile(ResultSet rs) throws SQLException {
        return new TranslatedFileDto(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getString("name"),
                rs.getString("originalImage")
        );
    }
}
