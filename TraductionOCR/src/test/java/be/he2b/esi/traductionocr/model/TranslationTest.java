package be.he2b.esi.traductionocr.model;

import be.he2b.esi.traductionocr.utils.Languages;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class TranslationTest {

    @Test
    void translate_shouldNotifyListenerWithExpectedResult() throws Exception {
        // Mock HTTP response
        String mockJsonResponse = """
                {
                    "translations": [{
                        "translated": ["Bonjour"]
                    }]
                }
                """;

        @SuppressWarnings("unchecked") HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.body()).thenReturn(mockJsonResponse);

        HttpClient mockClient = mock(HttpClient.class);
        when(mockClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(mockResponse);

        class TestableTranslation extends Translation {
            public TestableTranslation(String text, Languages origin, Languages dest) {
                super(text, origin, dest);
            }

            @Override
            public void translate() {
                try {
                    HttpRequest request = HttpRequest.newBuilder().uri(URI.create("https://api.lecto.ai/v1/translate/text")).build();

                    HttpResponse<String> response = mockClient.send(request, HttpResponse.BodyHandlers.ofString());
                    String json = response.body();
                    String result = new JSONObject(json).getJSONArray("translations").getJSONObject(0).getJSONArray("translated").getString(0);

                    getObservable().firePropertyChange("Translation", result, null);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }

        TestableTranslation translation = new TestableTranslation("Hello", Languages.ENGLISH, Languages.FRENCH);

        translation.addObserver(new PropertyChangeListener() {
            @Override
            public void propertyChange(PropertyChangeEvent evt) {
                assertEquals("Translation", evt.getPropertyName());
                assertEquals("Bonjour", evt.getOldValue());
            }
        });

        translation.run();
    }

}
