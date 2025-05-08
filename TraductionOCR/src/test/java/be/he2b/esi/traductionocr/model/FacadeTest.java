package be.he2b.esi.traductionocr.model;

import be.he2b.esi.traductionocr.dto.LanguageDto;
import be.he2b.esi.traductionocr.dto.TranslatedFileDto;
import be.he2b.esi.traductionocr.exception.FileException;
import be.he2b.esi.traductionocr.exception.RepositoryException;
import be.he2b.esi.traductionocr.repository.TraductionRepository;
import be.he2b.esi.traductionocr.utils.FileUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.NotDirectoryException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FacadeTest {

    private OCRScanner mockScanner;
    private Translation mockTranslation;
    private User mockUser;
    private TraductionRepository mockRepo;
    private Facade facade;

    private final LanguageDto english = new LanguageDto(1, "anglais", "eng", "en");
    private final LanguageDto french = new LanguageDto(2, "français", "fra", "fr");

    @BeforeEach
    void setUp() {
        mockScanner = mock(OCRScanner.class);
        mockTranslation = mock(Translation.class);
        mockUser = mock(User.class);
        mockRepo = mock(TraductionRepository.class);

        facade = new Facade(mockScanner, mockTranslation, mockUser, mockRepo);
    }

    @Test
    void testLoginAndGetUserId() {
        when(mockUser.getId()).thenReturn(42);
        facade.login("Alice");
        int id = facade.getUserId();
        verify(mockUser).login("Alice");
        assertEquals(42, id);
    }

    @Test
    void testGetTranslations() {
        when(mockUser.getTranslations(1)).thenReturn(List.of("file1", "file2"));
        List<String> result = facade.getTranslations(1);
        assertEquals(2, result.size());
        verify(mockUser).getTranslations(1);
    }

    @Test
    void testGetImagesToScan() throws IOException {
        when(mockUser.getImagesToScan()).thenReturn(List.of("img1.png", "img2.png"));
        List<String> result = facade.getImagesToScan();
        assertEquals(2, result.size());
        verify(mockUser).getImagesToScan();
    }

    @Test
    void testSetAndGetToTranslate() {
        when(mockTranslation.getToTranslate()).thenReturn("Bonjour");
        facade.setToTranslate("Bonjour");
        verify(mockTranslation).setToTranslate("Bonjour");
        assertEquals("Bonjour", facade.getToTranslate());
    }

    @Test
    void testSetOriginAndDest() {
        facade.setOrigin(english);
        verify(mockTranslation).setOrigin(english);

        facade.setDest(french);
        verify(mockTranslation).setDest(french);
    }

    @Test
    void testRunTranslation() {
        facade.translate();
        verify(mockTranslation).translate();
    }

    @Test
    void testGetTranslationByName() {
        TranslatedFileDto dto = new TranslatedFileDto(1, 1, "file", "content");
        when(mockRepo.findTranslatedFileByName("file")).thenReturn(dto);
        assertEquals(dto, facade.getTranslationByName("file"));
        verify(mockRepo).findTranslatedFileByName("file");
    }

    @Test
    void testDeleteTranslationByName() {
        TranslatedFileDto dto = new TranslatedFileDto(3, 1, "file", "content");
        when(mockRepo.findTranslatedFileByName("file")).thenReturn(dto);
        doNothing().when(mockRepo).deleteFile(3);
        facade.deleteTranslationByName("file");
        verify(mockRepo).deleteFile(3);
    }

    @Test
    void testSetFileToScanAndRunOCR() throws Exception {
        doNothing().when(mockScanner).setFileToScan("img1.png");
        facade.setFileToScan("img1.png");
        verify(mockScanner).setFileToScan("img1.png");

        facade.runOCR();
        verify(mockScanner).start();
    }

    @Test
    void testSetLangOCR() {
        facade.setLangOCR(english);
        verify(mockScanner).setLanguage(english);
    }

    @Test
    void testGetCurrentImageURL() {
        when(mockScanner.getImageURL()).thenReturn("url/to/image");
        assertEquals("url/to/image", facade.getCurrentImageURL());
    }

    @Test
    void testGetLanguageNames() {
        List<String> names = facade.getLanguageNames(List.of(english, french));
        assertEquals(List.of("anglais", "français"), names);
    }

    @Test
    void testRemoveMissingTranslationsFromDb() {
        TranslatedFileDto f1 = new TranslatedFileDto(1, 1, "bob_file1", "content");
        TranslatedFileDto f2 = new TranslatedFileDto(2, 1, "bob_file2", "content");
        when(mockRepo.findFilesByUserId(1)).thenReturn(List.of(f1, f2));

        try (MockedStatic<FileUtils> mockedFileUtils = mockStatic(FileUtils.class)) {
            mockedFileUtils.when(FileUtils::getTranslationsFolderContent).thenReturn(List.of("file1.txt"));
            facade.removeMissingTranslationsFromDb(1);
            verify(mockRepo).deleteFile(2);
        }
    }

    @Test
    void testGetImage() {
        Path mockPath = Path.of("some/path/image.png");

        try (MockedStatic<FileUtils> mockedFileUtils = mockStatic(FileUtils.class)) {
            mockedFileUtils.when(() -> FileUtils.getImage("image.png")).thenReturn(mockPath);

            String result = facade.getImage("image.png");
            assertEquals(mockPath.toAbsolutePath().toString(), result);
        }
    }

    @Test
    void testGetTranslationsWithException() {
        when(mockUser.getTranslations(1)).thenThrow(new RuntimeException("Database error"));
        try {
            facade.getTranslations(1);
            fail("Exception should have been thrown");
        } catch (Exception e) {
            assertEquals("Database error", e.getMessage());
        }
    }

    //From here the tests have been made with usage of chatGPT by 58091

    @Test
    void testSetLangOCRWithNull() {
        facade.setLangOCR(null);
        verify(mockScanner).setLanguage(null);
    }

    @Test
    void testGetTranslationByNameNotFound() {
        when(mockRepo.findTranslatedFileByName("unknownFile")).thenReturn(null);
        assertNull(facade.getTranslationByName("unknownFile"));
        verify(mockRepo).findTranslatedFileByName("unknownFile");
    }


    @Test
    void testSetFileToScanWithNull() throws Exception {
        doNothing().when(mockScanner).setFileToScan(null);
        facade.setFileToScan(null);
        verify(mockScanner).setFileToScan(null);
    }

    @Test
    void testSetDestWithNull() {
        facade.setDest(null);
        verify(mockTranslation).setDest(null);
    }

    @Test
    void testSaveTranslation() {
        try (MockedStatic<FileUtils> mockedFileUtils = mockStatic(FileUtils.class)) {
            doNothing().when(mockUser).saveTranslation("fileName", "path/to/file", 42);

            mockedFileUtils
                    .when(() -> FileUtils.writeTo("translated content", "42_fileName"))
                    .thenAnswer(invocation -> null);

            facade.saveTranslation("fileName", "path/to/file", "translated content", 42);

            verify(mockUser).saveTranslation("fileName", "path/to/file", 42);
            mockedFileUtils.verify(() -> FileUtils.writeTo("translated content", "42_fileName"));
        }
    }

    @Test
    void testSaveTranslationThrowsRepositoryException() {
        try (MockedStatic<FileUtils> mockedFileUtils = mockStatic(FileUtils.class)) {
            doNothing().when(mockUser).saveTranslation("fileName", "somePath", 1);
            mockedFileUtils.when(() -> FileUtils.writeTo("text", "1_fileName"))
                    .thenThrow(new IOException("IO failed"));

            assertThrows(RepositoryException.class, () ->
                    facade.saveTranslation("fileName", "somePath", "text", 1)
            );
        }
    }


    @Test
    void testUpdateImagesFolderThrowsException() {
        try (MockedStatic<FileUtils> mocked = mockStatic(FileUtils.class)) {
            mocked.when(() -> FileUtils.setImagesFolder("bad_path/"))
                    .thenThrow(new NotDirectoryException("bad_path"));

            assertThrows(FileException.class, () -> facade.updateImagesFolder("bad_path"));
        }
    }

    @Test
    void testReadTranslationFile() {
        try (MockedStatic<FileUtils> mocked = mockStatic(FileUtils.class)) {
            mocked.when(() -> FileUtils.readTranslationFile("file.txt"))
                    .thenReturn("translated content");

            String content = facade.readTranslationFile("file.txt");
            assertEquals("translated content", content);
        }
    }

    @Test
    void testDeleteFile() {
        try (MockedStatic<FileUtils> mocked = mockStatic(FileUtils.class)) {
            mocked.when(() -> FileUtils.deleteFile("file.txt"))
                    .thenAnswer(inv -> null);

            facade.deleteFile("file.txt");

            mocked.verify(() -> FileUtils.deleteFile("file.txt"));
        }
    }

    @Test
    void testGetLanguageByName() {
        when(mockRepo.findLanguageByName("anglais")).thenReturn(english);
        assertEquals(english, facade.getLanguageByName("anglais"));
        verify(mockRepo).findLanguageByName("anglais");
    }

    @Test
    void testGetAllLanguages() {
        when(mockRepo.findAllLanguages()).thenReturn(List.of(english, french));
        List<LanguageDto> result = facade.getAllLanguages();
        assertEquals(2, result.size());
        verify(mockRepo).findAllLanguages();
    }

    @Test
    void testSaveTranslation_shouldThrowRepositoryExceptionOnWriteError() {
        try (MockedStatic<FileUtils> mocked = mockStatic(FileUtils.class)) {
            doNothing().when(mockUser).saveTranslation("fileName", "path", 1);

            mocked.when(() -> FileUtils.writeTo("texte", "1_fileName"))
                    .thenThrow(new IOException("disk full"));

            assertThrows(RepositoryException.class, () ->
                    facade.saveTranslation("fileName", "path", "texte", 1)
            );
        }
    }


    @Test
    void testDownloadLanguage_shouldThrowFileExceptionOnURISyntax() {
        try (MockedStatic<FileUtils> mocked = mockStatic(FileUtils.class)) {
            mocked.when(() -> FileUtils.downloadOCRLanguage("eng"))
                    .thenThrow(new URISyntaxException("fail", "bad uri"));

            FileException ex = assertThrows(FileException.class, () -> {
                facade.downloadLanguage("eng");
            });

            assertTrue(ex.getMessage().contains(".traineddata"));
        }
    }

    @Test
    void testIsTrainedDataFound_shouldThrowFileException() {
        try (MockedStatic<FileUtils> mocked = mockStatic(FileUtils.class)) {
            mocked.when(() -> FileUtils.isTrainedDataFound("fra"))
                    .thenThrow(new URISyntaxException("fail", "error"));

            FileException ex = assertThrows(FileException.class, () -> {
                facade.isTrainedDataFound("fra");
            });

            assertTrue(ex.getMessage().contains("Erreur lors de l'ouverture"));
        }
    }

    @Test
    void testReadTranslationFile_shouldThrowFileException() {
        try (MockedStatic<FileUtils> mocked = mockStatic(FileUtils.class)) {
            mocked.when(() -> FileUtils.readTranslationFile("f.txt"))
                    .thenThrow(new IOException("not found"));

            FileException ex = assertThrows(FileException.class, () -> {
                facade.readTranslationFile("f.txt");
            });

            assertTrue(ex.getMessage().contains("Erreur lors de la lecture"));
        }
    }

    @Test
    void testCreateFolder_success() {
        try (MockedStatic<FileUtils> mocked = mockStatic(FileUtils.class)) {
            mocked.when(() -> FileUtils.createFolder(Path.of("newFolder"))).thenAnswer(inv -> null);

            assertDoesNotThrow(() -> facade.createFolder("newFolder"));

            mocked.verify(() -> FileUtils.createFolder(Path.of("newFolder")));
        }
    }

    @Test
    void testCreateFolder_shouldThrowFileException() {
        try (MockedStatic<FileUtils> mocked = mockStatic(FileUtils.class)) {
            mocked.when(() -> FileUtils.createFolder(Path.of("bad/folder")))
                    .thenThrow(new IOException("fail"));

            assertThrows(FileException.class, () -> facade.createFolder("bad/folder"));
        }
    }

    @Test
    void testIsFolderFound() {
        try (MockedStatic<FileUtils> mocked = mockStatic(FileUtils.class)) {
            mocked.when(() -> FileUtils.isFolderFound("some/folder")).thenReturn(true);

            assertTrue(facade.isFolderFound("some/folder"));
            mocked.verify(() -> FileUtils.isFolderFound("some/folder"));
        }
    }

}
