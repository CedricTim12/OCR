package be.he2b.esi.traductionocr.model;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import be.he2b.esi.traductionocr.exception.HTTPException;
import com.google.gson.Gson;


import be.he2b.esi.traductionocr.dto.LanguageDto;
import org.json.JSONObject;

//lecto api key NYAA33K-SC4MEVB-NVMX8KP-08SVMXY


public class Translation extends Thread {

    private final PropertyChangeSupport observable;
    private String toTranslate;
    private LanguageDto origin;
    private LanguageDto dest;




    public Translation() {
        this.observable = new PropertyChangeSupport(this);

    }

    public void addObserver(PropertyChangeListener observer) {
        observable.addPropertyChangeListener(observer);
    }

    /**
     * Translates the scanned texts and returns the translation to the observer through FirePropertyChange
     * under propertyName : "Translation"
     */
    public void translate() {
        Gson gson = new Gson();
        String escapedText = gson.toJson(this.toTranslate);
        String escapedFrom = gson.toJson(this.origin.lectoName());
        String escapedTo = gson.toJson(this.dest.lectoName());

        String jsonBody = "{\n" +
                "  \"texts\": [" + escapedText + "],\n" +
                "  \"to\": [" + escapedTo + "],\n" +
                "  \"from\": " + escapedFrom + "\n" +
                "}";

        HttpClient client = createHttpClient();

        HttpRequest request = HttpRequest.newBuilder().uri(URI.create("https://api.lecto.ai/v1/translate/text"))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .header("X-API-Key", "NYAA33K-SC4MEVB-NVMX8KP-08SVMXY")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody)).build();

        HttpResponse<String> response = null;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new HTTPException("Error translation API", e);
        }
        JSONObject jo = new JSONObject(response.body());
        String translation = jo.getJSONArray("translations").getJSONObject(0).getJSONArray("translated").get(0).toString();
        observable.firePropertyChange("Translation", null, translation);
    }

    public void setToTranslate(String toTranslate) {
        this.toTranslate = toTranslate;
    }

    public void setOrigin(LanguageDto origin) {
        this.origin = origin;
    }

    public void setDest(LanguageDto dest) {
        this.dest = dest;
    }

    public String getToTranslate() {
        return toTranslate;
    }

    protected HttpClient createHttpClient() {
        return HttpClient.newHttpClient();
    }


    @Override
    public void run() {
        this.translate();
    }
}
