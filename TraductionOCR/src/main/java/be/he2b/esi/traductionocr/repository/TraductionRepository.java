package be.he2b.esi.traductionocr.repository;

import be.he2b.esi.traductionocr.dto.LanguageDto;
import be.he2b.esi.traductionocr.dto.TranslatedFileDto;
import be.he2b.esi.traductionocr.dto.UserDto;


import java.sql.Connection;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class TraductionRepository {
    private final TranslatedFileDao translatedFileDao;
    private final Map<Integer, TranslatedFileDto> fileCache;

    private final UserDao userDao;
    private final Map<Integer, UserDto> userCache;

    private final LanguageDao languageDao;
    private final Map<Integer, LanguageDto> languageCache;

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

    private void loadFileCache() {
        translatedFileDao.findAllTranslatedFiles().forEach(file -> fileCache.put(file.id(), file));
    }

    private void loadUserCache() {
        userDao.findAll().forEach(user -> userCache.put(user.id(), user));
    }

    public Optional<TranslatedFileDto> findFileById(int id) {
        return Optional.ofNullable(fileCache.get(id))
                .or(() -> {
                    Optional<TranslatedFileDto> file = translatedFileDao.findTranslatedFilesById(id);
                    file.ifPresent(f -> fileCache.put(f.id(), f)); // Mise à jour du cache
                    return file;
                });
    }

    public List<TranslatedFileDto> findAllFiles() {
        return new ArrayList<>(fileCache.values());
    }

    public Optional<UserDto> findUserById(int id) {
        return Optional.ofNullable(userCache.get(id))
                .or(() -> userDao.findById(id));
    }

    public TranslatedFileDto findTranslatedFileByName(String name) {
        return translatedFileDao.findTranslatedFileByName(name);
    }

    public List<TranslatedFileDto> findFilesByUserId(int userId) {
        return translatedFileDao.findAllFilesByUserId(userId);
    }


    public List<UserDto> findAllUsers() {
        return new ArrayList<>(userCache.values());
    }

    public int saveFile(TranslatedFileDto file) {
        int generatedId = translatedFileDao.saveTranslatedFile(file);
        if (generatedId != -1) {
            fileCache.put(generatedId, file);
        }
        return generatedId;
    }

    public int saveUser(UserDto user) {
        int generatedId = userDao.save(user);
        if (generatedId != -1) {
            userCache.put(generatedId, new UserDto(generatedId, user.name()));
        }
        return generatedId;
    }

    public void deleteFile(int id) {
        translatedFileDao.deleteTranslatedFile(id);
        fileCache.remove(id);
    }

    public void deleteUser(int id) {
        userDao.delete(id);
        userCache.remove(id);
    }

    public void close() {
        ConnectionManager.close();
    }

}
