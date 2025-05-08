package be.he2b.esi.traductionocr.repository;

import be.he2b.esi.traductionocr.dto.LanguageDto;
import be.he2b.esi.traductionocr.exception.RepositoryException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The {@code LanguageDao} class manages data access to the table.
 * It provides methods to retrieve, insert and search for languages in the database.
 */
public class LanguageDao {
    private final Connection connection;

    /**
     * Creates an instance of {@code LanguageDao} by establishing a connection via {@link ConnectionManager}.
     */
    public LanguageDao() {
        this.connection = ConnectionManager.getConnection();
    }

    /**
     * Retrieves all languages stored in the database.
     *
     * @return a list of {@link LanguageDto} representing the languages.
     * @throws RepositoryException in case of SQL error.
     */
    public List<LanguageDto> findAll() {
        List<LanguageDto> languages = new ArrayList<>();
        String sql = "SELECT * FROM Languages";
        try (PreparedStatement stmt = connection.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                languages.add(mapRowToLanguage(rs));
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur lors de la récupération des langues", e);
        }
        return languages;
    }

    /**
     * Searches for a language by its name.
     *
     * @param name the name of the language to search for.
     * @return an {@link Optional} containing the language if it exists, empty otherwise.
     * @throws RepositoryException in case of SQL error.
     */
    public Optional<LanguageDto> findByName(String name) {
        String sql = "SELECT * FROM Languages WHERE name = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, name);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToLanguage(rs));
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur lors de la recherche de langue par nom", e);
        }
        return Optional.empty();
    }


    /**
     * Converts a {@link ResultSet} row into a {@link LanguageDto} object.
     *
     * @param rs the SQL query result.
     * @return a {@link LanguageDto} object corresponding to the row.
     * @throws SQLException in case of column access issues.
     */
    private LanguageDto mapRowToLanguage(ResultSet rs) throws SQLException {
        return new LanguageDto(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("ocrName"),
                rs.getString("lectoName")
        );
    }
}
