package be.he2b.esi.traductionocr.model;

import be.he2b.esi.traductionocr.dto.LanguageDto;
import be.he2b.esi.traductionocr.dto.TranslatedFileDto;
import be.he2b.esi.traductionocr.repository.TraductionRepository;
import be.he2b.esi.traductionocr.utils.FileUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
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
    void testSaveTranslation() {
        doNothing().when(mockUser).saveTranslation(anyString(), anyString(), anyInt());
        facade.saveTranslation("test", "some/path", "content", 1);

        verify(mockUser).saveTranslation("test", "some/path", 1);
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
        facade.runTranslation();
        verify(mockTranslation).start();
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
        mockStatic(FileUtils.class).when(FileUtils::getTranslationsFolderContent).thenReturn(List.of("file1.txt"));
        facade.removeMissingTranslationsFromDb(1);
        verify(mockRepo).deleteFile(2);
    }
}
