package be.he2b.esi.traductionocr.controller;

import be.he2b.esi.traductionocr.OCRApplication;
import be.he2b.esi.traductionocr.utils.Languages;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.util.Arrays;

public class FXController implements PropertyChangeListener{
    private OCRController controller = new OCRController(this);

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        System.out.println("FXController: propertyChange L22");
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
    protected void scanAndTranslate(){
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
    private TextField textFieldFileName;

    @FXML
    protected void saveTranslation(){

    }



}