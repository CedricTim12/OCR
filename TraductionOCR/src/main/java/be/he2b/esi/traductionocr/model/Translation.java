package be.he2b.esi.traductionocr.model;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import be.he2b.esi.traductionocr.utils.Languages;
import org.json.JSONObject;

//lecto api key NYAA33K-SC4MEVB-NVMX8KP-08SVMXY

public class Translation extends Thread {

    private PropertyChangeSupport observable;
    private String toTranslate;
    private Languages origin;
    private Languages dest;


    public Translation(String text, Languages origin, Languages dest) {
        this.observable = new PropertyChangeSupport(this);
        this.toTranslate = text;
        this.origin = origin;
        this.dest = dest;
    }
    public void addObserver(PropertyChangeListener observer){
        observable.addPropertyChangeListener(observer);
    }
    public void translate() {
        String jsonBody = "{\n" +
                          "  \"texts\": [\"" + this.toTranslate +  "\"],\n" +
                          "  \"to\": [\""+ this.dest+"\"],\n" +
                          "  \"from\": \""+ this.origin + "\"\n" +
                          "}";

        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.lecto.ai/v1/translate/text"))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .header("X-API-Key", "NYAA33K-SC4MEVB-NVMX8KP-08SVMXY")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = null;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            throw new HTTPException("Error translation API", e);
        }
        JSONObject jo = new JSONObject(response.body());
        String translation = jo.getJSONArray("translations").getJSONObject(0).getJSONArray("translated").get(0).toString();
        observable.firePropertyChange("Translation", translation, null);
    }

    public PropertyChangeSupport getObservable() {
        return observable;
    }

    public void setObservable(PropertyChangeSupport observable) {
        this.observable = observable;
    }

    @Override
    public void run() {
        this.translate();
    }
}
