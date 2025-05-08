package be.he2b.esi.traductionocr.model;

import be.he2b.esi.traductionocr.dto.LanguageDto;
import be.he2b.esi.traductionocr.exception.HTTPException;
import be.he2b.esi.traductionocr.repository.LanguageDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.beans.PropertyChangeEvent;
import java.io.IOException;
import java.net.http.*;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class TranslationTest {

    private Translation translation;
    private LanguageDto french;
    private LanguageDto english;

    @BeforeEach
    void setUp() {
        translation = new Translation();
        french = new LanguageDao().findByName("français").orElseThrow();
        english = new LanguageDao().findByName("anglais").orElseThrow();
    }

    @Test
    void testTranslationSuccess() throws Exception {
        translation.setToTranslate("Bonjour");
        translation.setOrigin(french);
        translation.setDest(english);

        AtomicReference<String> result = new AtomicReference<>();
        translation.addObserver((PropertyChangeEvent evt) -> {
            if ("Translation".equals(evt.getPropertyName())) {
                result.set(evt.getNewValue().toString());
            }
        });

        String fakeJson = """
                {
                  "translations": [
                    {
                      "translated": ["Hello"]
                    }
                  ]
                }
                """;

        HttpClient mockClient = mock(HttpClient.class);
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn(fakeJson);
        when(mockClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(mockResponse);

        Translation spyTranslation = spy(translation);
        doReturn(mockClient).when(spyTranslation).createHttpClient();

        spyTranslation.translate();

        assertEquals("Hello", result.get());
    }

    @Test
    void testTranslationThrowsIOException() throws Exception {
        translation.setToTranslate("Bonjour");
        translation.setOrigin(french);
        translation.setDest(english);

        HttpClient mockClient = mock(HttpClient.class);
        when(mockClient.send(any(), any())).thenThrow(new IOException("Network error"));

        Translation spyTranslation = spy(translation);
        doReturn(mockClient).when(spyTranslation).createHttpClient();

        HTTPException exception = assertThrows(HTTPException.class, spyTranslation::translate);
        assertTrue(exception.getCause() instanceof IOException);
    }

    @Test
    void testTranslationThrowsInterruptedException() throws Exception {
        translation.setToTranslate("Bonjour");
        translation.setOrigin(french);
        translation.setDest(english);

        HttpClient mockClient = mock(HttpClient.class);
        when(mockClient.send(any(), any())).thenThrow(new InterruptedException("Interrupted"));

        Translation spyTranslation = spy(translation);
        doReturn(mockClient).when(spyTranslation).createHttpClient();

        HTTPException exception = assertThrows(HTTPException.class, spyTranslation::translate);
        assertTrue(exception.getCause() instanceof InterruptedException);
    }

    @Test
    void shouldTranslateRealText() {
        Translation translation = new Translation();
        translation.setToTranslate("Bonjour");
        translation.setOrigin(new LanguageDto(1, "French", "fra", "fr"));
        translation.setDest(new LanguageDto(2, "English", "eng", "en"));

        final String[] result = new String[1];
        translation.addObserver((evt) -> result[0] = (String) evt.getNewValue());

        translation.translate();

        assertNotNull(result[0]);
        assertFalse(result[0].isEmpty());
        System.out.println("Translated: " + result[0]);
    }

}
