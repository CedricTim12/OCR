package be.he2b.esi.traductionocr.repository;

import be.he2b.esi.traductionocr.dto.TranslatedFileDto;
import be.he2b.esi.traductionocr.dto.UserDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TraductionRepositoryTest {

    private UserDao userDao;
    private TranslatedFileDao translatedFileDao;

    private TraductionRepository traductionRepository = new TraductionRepository();

    private UserDto user;
    private TranslatedFileDto translatedFile;

    @BeforeEach
    void setUp() {
        user = new UserDto(1, "John Doe");
        translatedFile = new TranslatedFileDto(1, 1, "Test", "Hello");

        userDao = mock(UserDao.class);
        translatedFileDao = mock(TranslatedFileDao.class);

        when(userDao.findAll()).thenReturn(List.of(user));
        when(translatedFileDao.findAllTranslatedFiles()).thenReturn(List.of(translatedFile));

        traductionRepository = new TraductionRepository(translatedFileDao, userDao);
    }

    @Test
    void findFileByIdExist() {
        System.out.println("test findFileByIdExist");

        when(translatedFileDao.findTranslatedFilesById(1)).thenReturn(Optional.of(translatedFile));

        Optional<TranslatedFileDto> result = traductionRepository.findFileById(1);
        assertTrue(result.isPresent());
        assertEquals(translatedFile, result.get());
        verify(translatedFileDao, times(0)).findTranslatedFilesById(1);
    }

    @Test
    void findFileByIdDoesNotExist() {
        System.out.println("test findFileByIdDoesNotExist");

        when(translatedFileDao.findTranslatedFilesById(2)).thenReturn(Optional.empty());

        Optional<TranslatedFileDto> result = traductionRepository.findFileById(2);
        assertFalse(result.isPresent());
        verify(translatedFileDao, times(1)).findTranslatedFilesById(2);
    }

    @Test
    void findAllFiles() {
        System.out.println("test findAllFiles");
        when(translatedFileDao.findAllTranslatedFiles()).thenReturn(Optional.of(List.of(translatedFile)));

        List<TranslatedFileDto> result = traductionRepository.findAllFiles();
        assertFalse(result.isEmpty());
        verify(translatedFileDao, times(1)).findAllTranslatedFiles();
    }

    @Test
    void findUserByIdExists() {
        System.out.println("test findFileByIdExist");

        when(userDao.findById(1)).thenReturn(Optional.of(user));

        Optional<UserDto> result = traductionRepository.findUserById(1);
        assertTrue(result.isPresent());
        assertEquals(user, result.get());
        verify(userDao, times(0)).findById(1);
    }

    @Test
    void findUserByIdDoesNotExists() {
        System.out.println("test findUserByIdDoesNotExists");

        when(userDao.findById(2)).thenReturn(Optional.empty());

        Optional<UserDto> result = traductionRepository.findUserById(2);
        assertFalse(result.isPresent());
        verify(userDao, times(1)).findById(2);
    }

    @Test
    void findAllUsers() {
        System.out.println("test findAllUsers");
        when(userDao.findAll()).thenReturn(Optional.of(List.of(user)));

        List<UserDto> result = traductionRepository.findAllUsers();
        assertFalse(result.isEmpty());
        verify(userDao, times(1)).findAll();
    }

    @Test
    void saveFile() {
    }

    @Test
    void saveUser() {
    }

    @Test
    void deleteFile() {
    }

    @Test
    void deleteUser() {
    }

    @Test
    void close() {
    }
}