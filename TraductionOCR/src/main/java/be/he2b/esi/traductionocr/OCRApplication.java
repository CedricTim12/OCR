package be.he2b.esi.traductionocr;

import be.he2b.esi.traductionocr.controller.FXController;
import javafx.application.Application;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;

public class OCRApplication extends Application {
    @FXML
    private Button buttonLogin;

    @FXML
    private Button buttonBack;

    private Scene scene;

    private FXMLLoader loader;

    private Stage stage;

    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(loadFXML("login"));

        FXController controller = loader.getController();
        controller.setApp(this);

        this.stage = stage;
        stage.setScene(scene);
        stage.setTitle("OCR Traduction");
        stage.setWidth(900);
        stage.setHeight(600);
        stage.show();

    }

    public void setRoot(String fxml) throws IOException {
        this.scene.setRoot(loadFXML(fxml));
        FXController controller = loader.getController();
        controller.setApp(this);
    }

    private Parent loadFXML(String fxml) throws IOException {
        loader = new FXMLLoader(OCRApplication.class.getResource(fxml + "View.fxml"));
        return loader.load();
    }

    public Object getController() {
        return loader.getController();
    }

    public Stage getStage() {
        return this.stage;
    }


    public static void main(String[] args) {
        launch();
    }
}

//todo: fenetre alerte si fichier traduction pas présent. Dans l'alerte: proposer de télécharger
//todo: anglais par défaut pour langue d'origine, détection par la suite avec une bibliothèque
// TODO:verifier la présence des trained data et l'installer si manquant

//todo: preview de l'image dans main?
//todo: set custom images and translation folder?

//todo: fix User. The added lines to the translatedfiles tables don't get a user_id

//todo: lors du chargement d'une traduction, vérifier que le fichier existe.
//todo: ajouter bouton pour supprimer traduction (fichier et entrée dans la db)
//todo: afficher nom de la traduction et pas le chemin complet

//todo: enregistrer sous json teste original et traduction