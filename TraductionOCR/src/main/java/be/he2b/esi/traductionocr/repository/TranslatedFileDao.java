package be.he2b.esi.traductionocr.repository;

import be.he2b.esi.traductionocr.dto.TranslatedFileDto;
import be.he2b.esi.traductionocr.dto.UserDto;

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


    public TranslatedFileDto findTranslatedFileByName(String fileName) {
        String query = "SELECT * FROM TranslatedFiles WHERE name = ?";
        try( PreparedStatement stmt = connection.prepareStatement(query)){
            stmt.setString(1, fileName);
            ResultSet rs = stmt.executeQuery();
            return mapRowToFile(rs);
        } catch (SQLException e){
            throw new RepositoryException("findTranslatedFileByName error", e);
        }
    }


    public int saveTranslatedFile(TranslatedFileDto file) {
//        try {
            if (file.name() == null || file.name().trim().isEmpty()) {
                throw new IllegalArgumentException("Le nom du fichier ne peut pas être vide.");
            }

            if (file.name().matches(".*[\\\\/:*?\"<>|].*")) {
                throw new IllegalArgumentException("Le nom du fichier contient des caractères interdits.");
            }


            boolean alreadyExists = fileNameExists(file.name());

            if (alreadyExists) {
                throw new RuntimeException("Un fichier avec ce nom existe déjà.");
            }
            else
                return insertTranslatedFile(file);

//            boolean alreadyExists = existsById(file.id());
//
//            if (!alreadyExists && fileNameExists(file.name())) {
//                throw new RuntimeException("Un fichier avec ce nom existe déjà.");
//            }

//            boolean alreadyExists = fileNameExists(file.name());
//            if (alreadyExists) {
//                return updateTranslatedFile(file);
//            } else {
//                return insertTranslatedFile(file);
//            }
//        } catch (SQLException e) {
//            throw new RepositoryException("Erreur lors de la sauvegarde", e);
//        }
    }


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


    private boolean existsById(int id) throws SQLException {
        String sql = "SELECT * FROM TranslatedFiles WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeQuery().next();
        }
    }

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
        return new TranslatedFileDto(rs.getInt("id"), rs.getInt("user_id"), rs.getString("name"), rs.getString("originalImage"));
    }
}
