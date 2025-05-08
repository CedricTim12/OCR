package be.he2b.esi.traductionocr.model;

import be.he2b.esi.traductionocr.dto.LanguageDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.FileNotFoundException;
import java.net.URISyntaxException;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class OCRScannerTest {
    private OCRScanner scanner;

    @BeforeEach
    void setUp() throws URISyntaxException {
        scanner = new OCRScanner();
    }

    @Test
    void testOCRRealImage() throws FileNotFoundException, URISyntaxException, InterruptedException {
        OCRScanner scanner = new OCRScanner();
        scanner.setFileToScan("en_example.png");
        scanner.setLanguage(new LanguageDto(1, "English", "eng", "en"));

        AtomicReference<String> result = new AtomicReference<>();

        scanner.addObserver(new PropertyChangeListener() {
            @Override
            public void propertyChange(PropertyChangeEvent evt) {
                if ("resultOCR".equals(evt.getPropertyName())) {
                    result.set((String) evt.getNewValue());
                }
            }
        });

        scanner.start();
        scanner.join();

        assertNotNull(result.get(), "OCR result should not be null");
        assertTrue(result.get().toLowerCase().contains("what became known"),
                "OCR result should contain 'what became known'");
    }

    @Test
    void testSetFileToScan_validFile_setsPath() throws FileNotFoundException {
        scanner.setFileToScan("fr_example.png");
        String path = scanner.getImageURL();
        assertTrue(path.endsWith("fr_example.png"), "The path should end with the image name");
    }

    @Test
    void testSetFileToScan_invalidFile_throwsException() {
        assertThrows(FileNotFoundException.class, () -> scanner.setFileToScan("non_existent.png"));
    }

    @Test
    void testIsFileFound_returnsTrueForExistingFile() {
        assertTrue(scanner.isFileFound("fr_example.png"));
    }

    @Test
    void testIsFileFound_returnsFalseForMissingFile() {
        assertFalse(scanner.isFileFound("missing_image.png"));
    }

    @Test
    void testSetLanguage_setsOCRLanguage() {
        LanguageDto lang = new LanguageDto(1, "English", "eng", "en");
        assertDoesNotThrow(() -> scanner.setLanguage(lang));
    }

    @Test
    void testAddObserver_doesNotThrow() {
        assertDoesNotThrow(() ->
                scanner.addObserver(evt -> System.out.println("Change: " + evt.getPropertyName()))
        );
    }
}
