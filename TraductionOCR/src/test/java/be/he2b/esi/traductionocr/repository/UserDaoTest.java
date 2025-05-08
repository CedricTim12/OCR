package be.he2b.esi.traductionocr.repository;

import be.he2b.esi.traductionocr.dto.UserDto;
import be.he2b.esi.traductionocr.exception.RepositoryException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserDaoTest {

    private UserDao dao;
    private Connection connection;
    private PreparedStatement preparedStatement;
    private ResultSet resultSet;

    @BeforeEach
    void setup() throws SQLException {
        connection = mock(Connection.class);
        preparedStatement = mock(PreparedStatement.class);
        resultSet = mock(ResultSet.class);

        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);

        dao = new UserDao(connection);
    }

    @Test
    void shouldSaveAndFindUser() throws SQLException {
        UserDto user = new UserDto(999, "TestUser");

        PreparedStatement insertStmt = mock(PreparedStatement.class);
        ResultSet generatedKeys = mock(ResultSet.class);

        when(connection.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS))).thenReturn(insertStmt);
        when(insertStmt.executeUpdate()).thenReturn(1);
        when(insertStmt.getGeneratedKeys()).thenReturn(generatedKeys);
        when(generatedKeys.next()).thenReturn(true);
        when(generatedKeys.getInt(1)).thenReturn(999);

        int savedId = dao.save(user);
        assertEquals(999, savedId);

        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getInt("id")).thenReturn(999);
        when(resultSet.getString("name")).thenReturn("TestUser");

        Optional<UserDto> foundUser = dao.findById(999);
        assertTrue(foundUser.isPresent());
        assertEquals("TestUser", foundUser.get().name());
    }

    @Test
    void shouldReturnEmptyOptional_WhenUserNotFound() throws SQLException {
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);

        Optional<UserDto> user = dao.findById(12345);
        assertFalse(user.isPresent());
    }

    @Test
    void shouldNotSaveUser_WhenNameIsEmpty() {
        UserDto invalidUser = new UserDto(0, "");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            dao.save(invalidUser);
        });
        assertEquals("Le nom de l'utilisateur ne peut pas être vide.", exception.getMessage());
    }

    @Test
    void shouldDeleteUserSuccessfully() throws SQLException {
        when(preparedStatement.executeUpdate()).thenReturn(1);

        assertDoesNotThrow(() -> dao.delete(998));
    }

    @Test
    void shouldThrowException_WhenDeletingNonExistentUser() throws SQLException {
        when(preparedStatement.executeUpdate()).thenReturn(0);

        RepositoryException exception = assertThrows(RepositoryException.class, () -> {
            dao.delete(9999);
        });
        assertTrue(exception.getMessage().contains("Suppression échouée"));
    }
}
