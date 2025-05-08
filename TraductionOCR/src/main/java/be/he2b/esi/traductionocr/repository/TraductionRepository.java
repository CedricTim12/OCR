package be.he2b.esi.traductionocr.repository;

import be.he2b.esi.traductionocr.dto.LanguageDto;
import be.he2b.esi.traductionocr.dto.TranslatedFileDto;
import be.he2b.esi.traductionocr.dto.UserDto;
import be.he2b.esi.traductionocr.exception.RepositoryException;

import java.sql.Connection;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The main repository for managing translated files,
 * users and languages. It provides an abstraction layer
 * between business logic and data persistence.
 * <p>
 * Uses internal caches to limit database access
 * and improve performance.
 */
public class TraductionRepository {

    private final TranslatedFileDao translatedFileDao;
    private final Map<Integer, TranslatedFileDto> fileCache;

    private final UserDao userDao;
    private final Map<Integer, UserDto> userCache;

    private final LanguageDao languageDao;
    private final Map<Integer, LanguageDto> languageCache;

    /**
     * Default constructor. Initializes DAOs with default connection
     * and loads internal caches.
     */
    public TraductionRepository() {
        Connection connection = ConnectionManager.getConnection();
        this.translatedFileDao = new TranslatedFileDao(connection);
        this.userDao = new UserDao(connection);
        this.languageDao = new LanguageDao();
        this.fileCache = new ConcurrentHashMap<>();
        this.userCache = new ConcurrentHashMap<>();
        this.languageCache = new ConcurrentHashMap<>();
        loadFileCache();
        loadUserCache();
        loadLanguageCache();
    }

    /**
     * Alternative constructor, useful for dependency injection (unit tests).
     *
     * @param translatedFileDao DAO for translated files
     * @param userDao           DAO for users
     * @param languageDao       DAO for languages
     */
    public TraductionRepository(TranslatedFileDao translatedFileDao, UserDao userDao, LanguageDao languageDao) {
        this.translatedFileDao = Objects.requireNonNull(translatedFileDao, "translatedFileDao cannot be null");
        this.userDao = Objects.requireNonNull(userDao, "userDao cannot be null");
        this.languageDao = Objects.requireNonNull(languageDao, "languageDao cannot be null");
        this.fileCache = new ConcurrentHashMap<>();
        this.userCache = new ConcurrentHashMap<>();
        this.languageCache = new ConcurrentHashMap<>();
        loadFileCache();
        loadUserCache();
        loadLanguageCache();
    }

    /**
     * Loads translated files from database into cache.
     */
    private void loadFileCache() {
        translatedFileDao.findAllTranslatedFiles().forEach(file -> fileCache.put(file.id(), file));
    }

    /**
     * Loads users from database into cache.
     */
    private void loadUserCache() {
        userDao.findAll().forEach(user -> userCache.put(user.id(), user));
    }

    /**
     * Loads languages from database into cache.
     */
    private void loadLanguageCache() {
        languageDao.findAll().forEach(lang -> languageCache.put(lang.id(), lang));
    }

    /**
     * Finds a translated file by its ID, uses cache if possible.
     *
     * @param id the file identifier
     * @return an {@code Optional} containing the found file or empty
     */
    public Optional<TranslatedFileDto> findFileById(int id) {
        return Optional.ofNullable(fileCache.get(id)).or(() -> {
            Optional<TranslatedFileDto> file = translatedFileDao.findTranslatedFilesById(id);
            file.ifPresent(f -> fileCache.put(f.id(), f));
            return file;
        });
    }

    /**
     * Returns all translated files present in cache.
     *
     * @return the list of files
     */
    public List<TranslatedFileDto> findAllFiles() {
        return new ArrayList<>(fileCache.values());
    }

    /**
     * Finds a user by their identifier.
     *
     * @param id the user identifier
     * @return an {@code Optional} containing the found user or empty
     */
    public Optional<UserDto> findUserById(int id) {
        return Optional.ofNullable(userCache.get(id)).or(() -> userDao.findById(id));
    }

    /**
     * Finds a translated file by its name.
     *
     * @param name the file name
     * @return the corresponding file DTO
     */
    public TranslatedFileDto findTranslatedFileByName(String name) {
        return translatedFileDao.findTranslatedFileByName(name);
    }

    /**
     * Gets all translated files associated with a user.
     *
     * @param userId the user identifier
     * @return the list of translated files
     */
    public List<TranslatedFileDto> findFilesByUserId(int userId) {
        return translatedFileDao.findAllFilesByUserId(userId);
    }

    /**
     * Returns all users present in cache.
     *
     * @return the list of users
     */
    public List<UserDto> findAllUsers() {
        return new ArrayList<>(userCache.values());
    }

    /**
     * Finds a language by its name, checking the cache first, then the database if needed.
     *
     * @param name the language name (case-insensitive)
     * @return the matching {@code LanguageDto}
     * @throws RepositoryException if the language is not found
     */
    public LanguageDto findLanguageByName(String name) {
        return languageCache.values().stream()
                .filter(dto -> dto.name().equalsIgnoreCase(name))
                .findFirst()
                .or(() -> {
                    Optional<LanguageDto> optional = languageDao.findByName(name);
                    optional.ifPresent(dto -> languageCache.put(dto.id(), dto));
                    return optional;
                })
                .orElseThrow(() -> new RepositoryException("Language not found: " + name));
    }

    /**
     * Returns all cached languages.
     *
     * @return list of {@code LanguageDto}
     */
    public List<LanguageDto> findAllLanguages() {
        return new ArrayList<>(languageCache.values());
    }

    /**
     * Saves a translated file and caches it if successfully inserted.
     *
     * @param file the file to save
     * @return the generated ID
     */
    public int saveFile(TranslatedFileDto file) {
        int generatedId = translatedFileDao.saveTranslatedFile(file);
        if (generatedId != -1) {
            fileCache.put(generatedId, file);
            return generatedId;
        } else
            throw new RepositoryException("Impossible de sauvé le fichier");
    }

    /**
     * Saves a user and caches them if successfully inserted.
     *
     * @param user the user to save
     * @return the generated ID
     */
    public int saveUser(UserDto user) {
        int generatedId = userDao.save(user);
        if (generatedId != -1) {
            userCache.put(generatedId, new UserDto(generatedId, user.name()));
            return generatedId;
        } else
            throw new RepositoryException("Could not save user");
    }

    /**
     * Deletes a translated file by ID and removes it from cache.
     *
     * @param id the file identifier
     */
    public void deleteFile(int id) {
        translatedFileDao.deleteTranslatedFile(id);
        fileCache.remove(id);

    }

    /**
     * Deletes a user by ID and removes them from cache.
     *
     * @param id the user identifier
     */
    public void deleteUser(int id) {
        userDao.delete(id);
        userCache.remove(id);
    }

    /**
     * Closes the database connection via {@link ConnectionManager}.
     */
    public void close() {
        ConnectionManager.close();
    }
}