package be.he2b.esi.traductionocr.repository;

import be.he2b.esi.traductionocr.dto.LanguageDto;
import be.he2b.esi.traductionocr.dto.TranslatedFileDto;
import be.he2b.esi.traductionocr.dto.UserDto;

import java.sql.Connection;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Le dépôt principal (repository) pour la gestion des fichiers traduits,
 * des utilisateurs et des langues. Il fournit une couche d'abstraction
 * entre la logique métier et la persistance des données.
 * <p>
 * Utilise des caches internes pour limiter les accès à la base de données
 * et améliorer les performances.
 */
public class TraductionRepository {

    private final TranslatedFileDao translatedFileDao;
    private final Map<Integer, TranslatedFileDto> fileCache;

    private final UserDao userDao;
    private final Map<Integer, UserDto> userCache;

    private final LanguageDao languageDao;
    private final Map<Integer, LanguageDto> languageCache;

    /**
     * Constructeur par défaut. Initialise les DAO avec la connexion par défaut
     * et charge les caches internes.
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
    }

    /**
     * Constructeur alternatif, utile pour l'injection de dépendances (tests/unitaires).
     *
     * @param translatedFileDao DAO pour les fichiers traduits
     * @param userDao           DAO pour les utilisateurs
     * @param languageDao       DAO pour les langues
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
    }

    /**
     * Charge les fichiers traduits depuis la base de données dans le cache.
     */
    private void loadFileCache() {
        translatedFileDao.findAllTranslatedFiles().forEach(file -> fileCache.put(file.id(), file));
    }

    /**
     * Charge les utilisateurs depuis la base de données dans le cache.
     */
    private void loadUserCache() {
        userDao.findAll().forEach(user -> userCache.put(user.id(), user));
    }

    /**
     * Recherche un fichier traduit par son ID, utilise le cache si possible.
     *
     * @param id l'identifiant du fichier
     * @return un {@code Optional} contenant le fichier trouvé ou vide
     */
    public Optional<TranslatedFileDto> findFileById(int id) {
        return Optional.ofNullable(fileCache.get(id)).or(() -> {
            Optional<TranslatedFileDto> file = translatedFileDao.findTranslatedFilesById(id);
            file.ifPresent(f -> fileCache.put(f.id(), f));
            return file;
        });
    }

    /**
     * Renvoie la liste de tous les fichiers traduits présents dans le cache.
     *
     * @return la liste des fichiers
     */
    public List<TranslatedFileDto> findAllFiles() {
        return new ArrayList<>(fileCache.values());
    }

    /**
     * Recherche un utilisateur par son identifiant.
     *
     * @param id l'identifiant de l'utilisateur
     * @return un {@code Optional} contenant l'utilisateur trouvé ou vide
     */
    public Optional<UserDto> findUserById(int id) {
        return Optional.ofNullable(userCache.get(id)).or(() -> userDao.findById(id));
    }

    /**
     * Recherche un fichier traduit par son nom.
     *
     * @param name le nom du fichier
     * @return le DTO du fichier correspondant
     */
    public TranslatedFileDto findTranslatedFileByName(String name) {
        return translatedFileDao.findTranslatedFileByName(name);
    }

    /**
     * Récupère tous les fichiers traduits associés à un utilisateur.
     *
     * @param userId l'identifiant de l'utilisateur
     * @return la liste des fichiers traduits
     */
    public List<TranslatedFileDto> findFilesByUserId(int userId) {
        return translatedFileDao.findAllFilesByUserId(userId);
    }

    /**
     * Renvoie tous les utilisateurs présents dans le cache.
     *
     * @return la liste des utilisateurs
     */
    public List<UserDto> findAllUsers() {
        return new ArrayList<>(userCache.values());
    }

    /**
     * Sauvegarde un fichier traduit et le met en cache s'il a été inséré avec succès.
     *
     * @param file le fichier à sauvegarder
     * @return l'ID généré
     */
    public int saveFile(TranslatedFileDto file) {
        int generatedId = translatedFileDao.saveTranslatedFile(file);
        if (generatedId != -1) {
            fileCache.put(generatedId, file);
            return generatedId;
        }
        else
            throw new RepositoryException("Could not save file");

    }

    /**
     * Sauvegarde un utilisateur et le met en cache s'il a été inséré avec succès.
     *
     * @param user l'utilisateur à sauvegarder
     * @return l'ID généré
     */
    public int saveUser(UserDto user) {
        int generatedId = userDao.save(user);
        if (generatedId != -1) {
            userCache.put(generatedId, new UserDto(generatedId, user.name()));
            return generatedId;
        }
        else
            throw new RepositoryException("Could not save user");
    }

    /**
     * Supprime un fichier traduit par ID et le retire du cache.
     *
     * @param id l'identifiant du fichier
     */
    public void deleteFile(int id) {
        translatedFileDao.deleteTranslatedFile(id);
        fileCache.remove(id);
    }

    /**
     * Supprime un utilisateur par ID et le retire du cache.
     *
     * @param id l'identifiant de l'utilisateur
     */
    public void deleteUser(int id) {
        userDao.delete(id);
        userCache.remove(id);
    }

    /**
     * Ferme la connexion à la base de données via le {@link ConnectionManager}.
     */
    public void close() {
        ConnectionManager.close();
    }
}
