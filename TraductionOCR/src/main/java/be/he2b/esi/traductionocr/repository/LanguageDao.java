package be.he2b.esi.traductionocr.repository;

import be.he2b.esi.traductionocr.dto.LanguageDto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * La classe {@code LanguageDao} gère l'accès aux données de la table {@code Languages}.
 * Elle fournit des méthodes pour récupérer, insérer et rechercher des langues dans la base de données.
 */
public class LanguageDao {
    private final Connection connection;

    /**
     * Crée une instance de {@code LanguageDao} en établissant une connexion via {@link ConnectionManager}.
     */
    public LanguageDao() {
        this.connection = ConnectionManager.getConnection();
    }

    /**
     * Récupère toutes les langues stockées dans la base de données.
     *
     * @return une liste de {@link LanguageDto} représentant les langues.
     * @throws RepositoryException en cas d'erreur SQL.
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
     * Recherche une langue par son nom.
     *
     * @param name le nom de la langue recherchée.
     * @return un {@link Optional} contenant la langue si elle existe, sinon vide.
     * @throws RepositoryException en cas d'erreur SQL.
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
     * Recherche une langue par son identifiant.
     *
     * @param id l'identifiant de la langue.
     * @return un {@link Optional} contenant la langue si elle existe, sinon vide.
     * @throws RepositoryException en cas d'erreur SQL.
     */
    public Optional<LanguageDto> findById(int id) {
        String sql = "SELECT * FROM Languages WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToLanguage(rs));
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur lors de la recherche de langue par ID", e);
        }
        return Optional.empty();
    }

    /**
     * Insère une nouvelle langue dans la base de données.
     *
     * @param language l'objet {@link LanguageDto} à insérer.
     * @return l'identifiant auto-généré de la langue insérée.
     * @throws RepositoryException en cas d'erreur SQL ou d'échec de l'insertion.
     */
    public int save(LanguageDto language) {
        String sql = "INSERT INTO Languages (name, ocrName, lectoName) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, language.name());
            stmt.setString(2, language.ocrName());
            stmt.setString(3, language.lectoName());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new RepositoryException("Échec de l'insertion de la langue.", null);
            }

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                } else {
                    throw new RepositoryException("Échec de la récupération de l'ID généré après insertion.", null);
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Erreur lors de l'insertion de la langue", e);
        }
    }

    /**
     * Convertit une ligne de {@link ResultSet} en objet {@link LanguageDto}.
     *
     * @param rs le résultat de la requête SQL.
     * @return un objet {@link LanguageDto} correspondant à la ligne.
     * @throws SQLException en cas de problème d'accès aux colonnes.
     */
    private LanguageDto mapRowToLanguage(ResultSet rs) throws SQLException {
        return new LanguageDto(rs.getInt("id"), rs.getString("name"), rs.getString("ocrName"), rs.getString("lectoName"));
    }
}
