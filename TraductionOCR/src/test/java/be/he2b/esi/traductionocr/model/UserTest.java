package be.he2b.esi.traductionocr.model;

import be.he2b.esi.traductionocr.dto.TranslatedFileDto;
import be.he2b.esi.traductionocr.dto.UserDto;
import be.he2b.esi.traductionocr.repository.TraductionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserTest {

    private User user;

    private TraductionRepository repository;

    @BeforeEach
    void setUp() {
        repository = mock(TraductionRepository.class);
        user = new User(repository);
    }

    @Test
    void loginWithExistingUser_ShouldSetUserId() {
        String existingUserName = "Jean";
        UserDto existingUser = new UserDto(1, existingUserName);

        when(repository.findAllUsers()).thenReturn(List.of(existingUser));

        user.login(existingUserName);

        assertEquals(1, user.getId());
        verify(repository, never()).saveUser(any());
    }


    @Test
    void loginWithNewUser_ShouldCreateUser() {
        String newUserName = "Toto";

        when(repository.findAllUsers()).thenReturn(List.of());
        when(repository.saveUser(any(UserDto.class))).thenReturn(2);

        user.login(newUserName);

        assertEquals(2, user.getId());

        verify(repository).saveUser(argThat(u -> u != null && newUserName.equals(u.name())));
    }

    @Test
    void shouldNotCreateUser_WhenNameIsEmpty() {
        String emptyUserName = "";

        when(repository.findAllUsers()).thenReturn(List.of());

        assertThrows(IllegalArgumentException.class, () -> user.login(emptyUserName));
    }

    @Test
    void shouldNotCreateUser_WhenNameIsNull() {
        String nullUserName = null;

        when(repository.findAllUsers()).thenReturn(List.of());

        assertThrows(IllegalArgumentException.class, () -> user.login(nullUserName));
    }

    @Test
    void saveTranslation_shouldSaveFileWithCorrectData() {
        int userId = 3;
        String name = "monFichier";
        String path = "/fake/path/monFichier.txt";

        user.saveTranslation(name, path, userId);

        verify(repository).saveFile(argThat(f ->
                f.user() == userId &&
                        f.name().equals(userId + "_" + name) &&
                        f.originalImage().equals(path)
        ));
    }


    @Test
    void getTranslations_shouldReturnDisplayNamesWithoutUserIdPrefix() {
        int userId = 5;
        when(repository.findFilesByUserId(userId)).thenReturn(List.of(
                new TranslatedFileDto(1, userId, "5_doc1", "/path/doc1.txt"),
                new TranslatedFileDto(2, userId, "5_doc2", "/path/doc2.txt")
        ));

        List<String> translations = user.getTranslations(userId);

        assertEquals(List.of("doc1", "doc2"), translations);
    }


}