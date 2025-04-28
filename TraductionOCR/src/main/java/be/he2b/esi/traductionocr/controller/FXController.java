package be.he2b.esi.traductionocr.controller;

import be.he2b.esi.traductionocr.OCRApplication;
import be.he2b.esi.traductionocr.utils.Languages;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.w3c.dom.Text;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

public class FXController implements PropertyChangeListener{
    private OCRController controller = new OCRController(this);

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        System.out.println("FXController: propertyChange L22");
        Platform.runLater(()-> {
            this.buttonTranslate.setDisable(false);
        try {
            OCRApplication.setRoot("result");
            FXController newController = (FXController) OCRApplication.getController();
            newController.labelScanned.setText(this.controller.getToTranslate());
            newController.labelTranslation.setText(evt.getNewValue().toString());
            newController.imageScanned.setImage(new Image(new FileInputStream(this.controller.getCurrentImageURL())));
        } catch (IOException e) {
            throw new RuntimeException(e);
            // todo: afficher erreur quelque part? Erreur possible??
        }
        });

            //todo: Platform.runlater?

    }

    public void initialize() {
        this.choiceLangFrom.getItems().setAll(Languages.values());
        this.choiceLangFrom.setValue(Languages.ENGLISH);
        this.choiceLangTranslate.getItems().setAll(Languages.values());
        this.choiceLangTranslate.setValue(Languages.FRENCH);
        this.listViewImagestoTranslate.getItems().setAll(this.controller.getImages());
        this.listViewTranslations.getItems().setAll(this.controller.getTranslations());
    }

    //Vue login
    @FXML
    private TextField textFieldLogin;
    @FXML
    protected void login(){
        try {
            OCRApplication.setRoot("mainMenu");
        }catch (IOException e){
            // todo: afficher erreur quelque part sur la page login?
        }
        this.controller.login(textFieldLogin.getText());
    }

    //Vue Main
    @FXML
    private ListView<String> listViewImagestoTranslate = new ListView<>();
    @FXML
    private ChoiceBox<Languages> choiceLangFrom = new ChoiceBox<>();
    @FXML
    private ChoiceBox<Languages> choiceLangTranslate = new ChoiceBox<>();
    @FXML
    private ListView<String> listViewTranslations = new ListView<>();

    @FXML
    private Button buttonTranslate;

    @FXML
    protected void scanAndTranslate(){
        this.buttonTranslate.setDisable(true);
        this.controller.setFileToScan(this.listViewImagestoTranslate.getSelectionModel().getSelectedItem());
        this.controller.setLangOCR(this.choiceLangFrom.getValue());
        this.controller.runOCR();

        this.controller.setOrigin(this.choiceLangFrom.getValue());
        this.controller.setDest(this.choiceLangTranslate.getValue());
    }
    @FXML
    protected void openTranslation(){

    }

    //Vue Result

    @FXML
    private Label labelScanned = new Label();

    @FXML
    private Label labelTranslation = new Label();

    @FXML
    private TextField textFileFileName = new TextField();

    @FXML
    private ImageView imageScanned = new ImageView();

    @FXML
    private void saveTranslation(){
        this.controller.saveTranslation(this.textFileFileName.getText(), this.controller.getCurrentImageURL(), this.labelTranslation.getText());
    }

    @FXML
    private void buttonBack(){
        try {
            OCRApplication.setRoot("mainMenu");
        } catch (IOException e) {
            throw new RuntimeException(e);
            //todo
        }
    }


}