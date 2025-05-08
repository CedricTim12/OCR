package be.he2b.esi.traductionocr.repository;

import be.he2b.esi.traductionocr.dto.TranslatedFileDto;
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

class TranslatedFileDaoTest {

    private TranslatedFileDao dao;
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

        dao = new TranslatedFileDao(connection);
    }

    @Test
    void shouldSaveAndFindFile() throws SQLException {
        TranslatedFileDto file = new TranslatedFileDto(2, 1, "testFile", "testImage.png");

        PreparedStatement insertStatement = mock(PreparedStatement.class);
        ResultSet generatedKeys = mock(ResultSet.class);

        when(connection.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS))).thenReturn(insertStatement);
        when(insertStatement.getGeneratedKeys()).thenReturn(generatedKeys);
        when(insertStatement.executeUpdate()).thenReturn(1);
        when(generatedKeys.next()).thenReturn(true);
        when(generatedKeys.getInt(1)).thenReturn(2);

        int generatedId = dao.saveTranslatedFile(file);
        assertEquals(2, generatedId);

        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getInt("id")).thenReturn(2);
        when(resultSet.getInt("user_id")).thenReturn(1);
        when(resultSet.getString("name")).thenReturn("testFile");
        when(resultSet.getString("originalImage")).thenReturn("testImage.png");

        Optional<TranslatedFileDto> foundFile = dao.findTranslatedFilesById(2);
        assertTrue(foundFile.isPresent());
    }

    @Test
    void shouldDeleteFile() throws SQLException {
        TranslatedFileDto file = new TranslatedFileDto(124, 1, "deleteFile", "del.png");

        PreparedStatement insertStatement = mock(PreparedStatement.class);
        ResultSet generatedKeys = mock(ResultSet.class);

        when(connection.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS))).thenReturn(insertStatement);
        when(insertStatement.getGeneratedKeys()).thenReturn(generatedKeys);
        when(insertStatement.executeUpdate()).thenReturn(1);
        when(generatedKeys.next()).thenReturn(true);
        when(generatedKeys.getInt(1)).thenReturn(124);

        dao.saveTranslatedFile(file);

        when(connection.prepareStatement(startsWith("DELETE"))).thenReturn(preparedStatement);
        when(preparedStatement.executeUpdate()).thenReturn(1);

        dao.deleteTranslatedFile(file.id());

        when(connection.prepareStatement(startsWith("SELECT"))).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);

        Optional<TranslatedFileDto> foundFile = dao.findTranslatedFilesById(124);
        assertFalse(foundFile.isPresent());
    }

    @Test
    void shouldNotSaveFile_WhenNameIsEmpty() {
        TranslatedFileDto file = new TranslatedFileDto(125, 1, "", "testImage.png");

        RepositoryException exception = assertThrows(RepositoryException.class, () -> {
            dao.saveTranslatedFile(file);
        });
        assertEquals("Le nom du fichier ne peut pas être vide.", exception.getMessage());
    }

    @Test
    void shouldNotSaveFile_WhenFileNameAlreadyExists() throws SQLException {
        TranslatedFileDto duplicateFile = new TranslatedFileDto(127, 1, "duplicateName", "image2.png");

        PreparedStatement selectStatement = mock(PreparedStatement.class);
        ResultSet selectResult = mock(ResultSet.class);

        when(connection.prepareStatement(contains("SELECT COUNT(*)"))).thenReturn(selectStatement);
        when(selectStatement.executeQuery()).thenReturn(selectResult);
        when(selectResult.next()).thenReturn(true);
        when(selectResult.getInt(1)).thenReturn(1);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            dao.saveTranslatedFile(duplicateFile);
        });
        assertEquals("Un fichier avec ce nom existe déjà.", exception.getMessage());
    }

    @Test
    void shouldNotSaveFile_WhenNameContainsIllegalCharacters() {
        TranslatedFileDto file = new TranslatedFileDto(128, 1, "bad|name", "testImage.png");

        RepositoryException exception = assertThrows(RepositoryException.class, () -> {
            dao.saveTranslatedFile(file);
        });
        assertEquals("Le nom du fichier contient des caractères interdits.", exception.getMessage());
    }
}
