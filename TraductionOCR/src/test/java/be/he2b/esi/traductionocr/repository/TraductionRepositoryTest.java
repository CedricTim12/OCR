package be.he2b.esi.traductionocr.repository;

import be.he2b.esi.traductionocr.dto.LanguageDto;
import be.he2b.esi.traductionocr.dto.TranslatedFileDto;
import be.he2b.esi.traductionocr.dto.UserDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TraductionRepositoryTest {

    private UserDao userDao;
    private TranslatedFileDao translatedFileDao;

    private TraductionRepository traductionRepository;

    private UserDto user;
    private TranslatedFileDto translatedFile;

    private LanguageDao languageDao;
    private LanguageDto language;

    @BeforeEach
    void setUp() {
        user = new UserDto(1, "John Doe");
        translatedFile = new TranslatedFileDto(1, 1, "test_file", "original.png");

        userDao = mock(UserDao.class);
        translatedFileDao = mock(TranslatedFileDao.class);

        languageDao = mock(LanguageDao.class);


        when(userDao.findAll()).thenReturn(List.of(user));
        when(translatedFileDao.findAllTranslatedFiles()).thenReturn(List.of(translatedFile));

        traductionRepository = new TraductionRepository(translatedFileDao, userDao, languageDao);
    }

    @Test
    void findFileByIdExist() {
        when(translatedFileDao.findTranslatedFilesById(1)).thenReturn(Optional.of(translatedFile));

        Optional<TranslatedFileDto> result = traductionRepository.findFileById(1);
        assertTrue(result.isPresent());
        assertEquals(translatedFile, result.get());
        verify(translatedFileDao, times(0)).findTranslatedFilesById(1);
    }

    @Test
    void findFileByIdDoesNotExist() {
        when(translatedFileDao.findTranslatedFilesById(2)).thenReturn(Optional.empty());

        Optional<TranslatedFileDto> result = traductionRepository.findFileById(2);
        assertFalse(result.isPresent());
        verify(translatedFileDao, times(1)).findTranslatedFilesById(2);
    }

    @Test
    void findAllFiles() {
        List<TranslatedFileDto> result = traductionRepository.findAllFiles();
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        verify(translatedFileDao, times(1)).findAllTranslatedFiles();
    }

    @Test
    void findUserByIdExists() {
        when(userDao.findById(1)).thenReturn(Optional.of(user));

        Optional<UserDto> result = traductionRepository.findUserById(1);
        assertTrue(result.isPresent());
        assertEquals(user, result.get());
        verify(userDao, times(0)).findById(1);
    }

    @Test
    void findUserByIdDoesNotExists() {
        when(userDao.findById(2)).thenReturn(Optional.empty());

        Optional<UserDto> result = traductionRepository.findUserById(2);
        assertFalse(result.isPresent());
        verify(userDao, times(1)).findById(2);
    }

    @Test
    void findAllUsers() {
        List<UserDto> result = traductionRepository.findAllUsers();
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        verify(userDao, times(1)).findAll();
    }

    @Test
    void saveFile() {
        when(translatedFileDao.saveTranslatedFile(translatedFile)).thenReturn(translatedFile.id());

        int id = traductionRepository.saveFile(translatedFile);
        assertEquals(translatedFile.id(), id);
        verify(translatedFileDao, times(1)).saveTranslatedFile(translatedFile);
    }

    @Test
    void saveUser() {
        when(userDao.save(user)).thenReturn(user.id());

        int id = traductionRepository.saveUser(user);
        assertEquals(user.id(), id);
        verify(userDao, times(1)).save(user);
    }

    @Test
    void deleteFile() {
        traductionRepository.deleteFile(translatedFile.id());
        verify(translatedFileDao, times(1)).deleteTranslatedFile(translatedFile.id());
    }

    @Test
    void deleteUser() {
        traductionRepository.deleteUser(user.id());
        verify(userDao, times(1)).delete(user.id());
    }

    @Test
    void close() {
        traductionRepository.close();
        assertDoesNotThrow(() -> traductionRepository.close());
    }
}
