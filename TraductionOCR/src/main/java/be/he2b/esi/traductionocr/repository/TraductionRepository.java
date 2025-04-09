package be.he2b.esi.traductionocr.repository;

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

    public TraductionRepository() {
        Connection connection = ConnectionManager.getConnection();
        this.translatedFileDao = new TranslatedFileDao(connection);
        this.userDao = new UserDao(connection);
        this.fileCache = new ConcurrentHashMap<>();
        this.userCache = new ConcurrentHashMap<>();
        loadFileCache();
        loadUserCache();
    }

    public TraductionRepository(TranslatedFileDao translatedFileDao, UserDao userDao) {
        this.translatedFileDao = Objects.requireNonNull(translatedFileDao, "translatedFileDao cannot be null");
        this.userDao = Objects.requireNonNull(userDao, "userDao cannot be null");
        this.fileCache = new ConcurrentHashMap<>();
        this.userCache = new ConcurrentHashMap<>();
        loadFileCache();
        loadUserCache();
    }

    private void loadFileCache() {
        translatedFileDao.findAllTranslatedFiles().forEach(file -> fileCache.put(file.id(), file));
    }

    private void loadUserCache() {
        userDao.findAllUsers().forEach(user -> userCache.put(user.id(), user));
    }

    public Optional<TranslatedFileDto> findFileById(int id) {
        return Optional.ofNullable(fileCache.get(id))
                .or(() -> {
                    Optional<TranslatedFileDto> file = translatedFileDao.findTranslatedFileById(id);
                    file.ifPresent(f -> fileCache.put(f.id(), f)); // Mise à jour du cache
                    return file;
                });
    }

    public Optional<UserDto> findByName(String name) {
        return userCache.values().stream()
                .filter(u -> u.name().equals(name))
                .findFirst()
                .or(() -> userDao.findUserByName(name));
    }


    public List<TranslatedFileDto> findAllFiles() {
        return new ArrayList<>(fileCache.values());
    }

    public Optional<UserDto> findUserById(int id) {
        return Optional.ofNullable(userCache.get(id))
                .or(() -> userDao.findUserById(id));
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
        int generatedId = userDao.saveUser(user);
        if (generatedId != -1) {
            userCache.put(generatedId, user);
        }
        return generatedId;
    }

    public void deleteFile(int id) {
        translatedFileDao.deleteTranslatedFile(id);
        fileCache.remove(id);
    }

    public void deleteUser(int id) {
        userDao.deleteUser(id);
        userCache.remove(id);
    }

    public void close() {
        ConnectionManager.close();
    }
}
