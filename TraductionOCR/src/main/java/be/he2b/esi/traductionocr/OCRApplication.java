package be.he2b.esi.traductionocr;

import javafx.application.Application;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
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
    BorderPane root = new BorderPane();

    @FXML
    private Button buttonLogin;

    @FXML
    private Button buttonBack;

    @FXML
    private void login(){
        this.buttonBack.setOnAction((event -> {
            try {
                root.setCenter(getMainMenuView());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }));
    }

    @FXML
    private void showMainMenu(){
        this.buttonBack.setOnAction((event -> {
            try {
                root.setCenter(getMainMenuView());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }));
    }
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoaderLogin = new FXMLLoader(OCRApplication.class.getResource("loginView.fxml"));
        Scene scene = fxmlLoaderLogin.load();
        stage.setScene(scene);
        stage.show();

    }
    //Scene Main
    Pane getMainMenuView() throws IOException {
        Pane pane = new FXMLLoader(OCRApplication.class.getResource("mainMenuView.fxml")).load();
        return pane;
    }

    //Scene Result
    Pane getResultView() throws IOException {
        Pane pane = new FXMLLoader(OCRApplication.class.getResource("resultView.fxml")).load();
        return pane;
    }

    public static void main(String[] args) {
        launch();
    }
}

//todo: fenetre alerte si fichier traduction pas présent. Dans l'alerte: proposer de télécharger
//todo: anglais par défaut pour langue d'origine, détection par la suite avec une bibliothèque
// TODO:verifier la présence des trained data et l'installer si manquant
