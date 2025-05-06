package be.he2b.esi.traductionocr;

import be.he2b.esi.traductionocr.controller.FXController;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class OCRApplication extends Application {
    @FXML
    private Button buttonLogin;

    @FXML
    private Button buttonBack;

    private Scene scene;

    private FXMLLoader loader;

    private Stage stage;

    @Override
    public void start(Stage stage) {
        try {
            scene = new Scene(loadFXML("login"));
        } catch (IOException e) {
            showErrorDialog(e.getMessage());
        }

        FXController controller = loader.getController();
        controller.setApp(this);

        this.stage = stage;
        stage.setScene(scene);
        stage.setTitle("OCR Traduction");
        stage.setWidth(900);
        stage.setHeight(600);
        stage.show();

    }

    public void setRoot(String fxml) {
        try {
            this.scene.setRoot(loadFXML(fxml));
        } catch (IOException e) {
            showErrorDialog(e.getMessage());
        }
        FXController controller = loader.getController();
        controller.setApp(this);
    }

    /**
     * Load a new fxml scene
     * @param fxml the name of a fxml file minus the prefix View.fxml
     * @return T the loaded object hierarchy
     * @throws IOException thrown by FXMLLoader.load()
     */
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

    /**
     * Show an dialog of type Alert.ERROR with message in parameter and "Error" as title
     * @param message String. The message to show on the Alert dialog
     */
    public void showErrorDialog(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Show an dialog of type Alert.CONFIRMATION with message in parameter and "Error" as title
     * @param message String. The message to show on the Alert dialog
     */
    public void showConfirmDialog(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.OK);
        alert.showAndWait();
    }

    /**
     * Show an dialog of type Alert.ERROR with the trained data's language that was not found locally
     * Also offers the option to automatically download the trained data automatically
     * @param lang String. The name of the language, usually LanguageDto.name
     */
    public void showErrorDialogAndDownloadLanguage(String lang){
        Alert alert = new Alert(Alert.AlertType.ERROR, lang + " non trouvée. Télécharger automatiquement ?", ButtonType.YES, ButtonType.NO);
        alert.setTitle("Langue non trouvée localement");
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.YES) {
            FXController controller = this.loader.getController();
            Alert alertWait = new Alert(Alert.AlertType.NONE, "Téléchargement en cours");
            alertWait.initModality(Modality.APPLICATION_MODAL);
            alertWait.setResult(ButtonType.OK); //Nécessaire sinon la fenêtre ne se ferme pas (Alert à besoin d'un résultat)


            Platform.runLater(alertWait::show);

            Task<Void> downloadTask = new Task<>() {
                @Override
                protected Void call() {
                    controller.downloadLanguage();
                    return null;
                }

                @Override
                protected void succeeded() {
                    Platform.runLater(() -> {
                        alertWait.hide();
                        showConfirmDialog("Téléchargement terminé");
                    });
                }

                @Override
                protected void failed() {
                    Platform.runLater(() -> {
                        alertWait.hide();
                        showErrorDialog("Le téléchargement a échoué : " + getException().getMessage());
                    });
                }
            };

            Thread t = new Thread(downloadTask);
            t.setDaemon(true);
            t.start();
        }
    }


    public static void main(String[] args) {
        launch();
    }
}



//todo: fix User. The added lines to the translatedfiles tables don't get a user_id

//todo: ajouter bouton pour supprimer traduction (fichier et entrée dans la db)

//todo: enregistrer sous json teste original et traduction?