package be.he2b.esi.traductionocr;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class OCRApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(OCRApplication.class.getResource("hello-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 320, 240);
        stage.setTitle("Hello!");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}

//todo: fenetre alerte si fichier traduction pas présent. Dans l'alerte: proposer de télécharger
//todo: anglais par défaut pour langue d'origine, détection par la suite avec une bibliothèque
// TODO:verifier la présence des trained data et l'installer si manquant
