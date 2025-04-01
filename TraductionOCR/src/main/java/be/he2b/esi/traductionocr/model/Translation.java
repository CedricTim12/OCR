package be.he2b.esi.traductionocr.model;

import java.beans.PropertyChangeSupport;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;


//lecto api key NYAA33K-SC4MEVB-NVMX8KP-08SVMXY


public class Translation extends Thread {

    private PropertyChangeSupport observable;

    public static void main(String[] args) throws InterruptedException, IOException {
        HttpClient client = HttpClient.newHttpClient();

        String jsonBody = "{\n" +
                          "  \"texts\": [\"Just try it mate.\", \"What are you waiting for?\"],\n" +
                          "  \"to\": [\"pt-BR\", \"de\"],\n" +
                          "  \"from\": \"en\"\n" +
                          "}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.lecto.ai/v1/translate/text"))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .header("X-API-Key", "NYAA33K-SC4MEVB-NVMX8KP-08SVMXY")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();
        
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        
        System.out.println(response.body());
    }

    @Override
    public void run() {
        super.run();
    }
}
