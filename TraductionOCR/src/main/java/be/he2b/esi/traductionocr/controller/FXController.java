package be.he2b.esi.traductionocr.controller;

import be.he2b.esi.traductionocr.utils.Languages;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Arrays;

public class FXController implements PropertyChangeListener{
    private PropertyChangeListener observer;
    private OCRController controller = new OCRController(observer, this);

    @Override
    public void propertyChange(PropertyChangeEvent evt) {

    }

    public void initialize() {
        this.choiceLangFrom.getItems().setAll(Languages.values());
        this.choiceLangTranslate.getItems().setAll(Languages.values());

    }

    //Vue login
    @FXML
    private TextField textFieldLogin;
    @FXML
    protected void login(){
        this.controller.login(textFieldLogin.getText());
        this.listViewImagestoTranslate.getItems().setAll(this.controller.getImages());
        this.listViewTranslations.getItems().setAll(this.controller.getTranslations());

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
    protected void translate(){
        this.controller.setOrigin(this.choiceLangFrom.getValue());
        this.controller.setLangOCR(this.choiceLangFrom.getValue());
        this.controller.setDest(this.choiceLangTranslate.getValue());
        this.controller.runOCR();


    }
    @FXML
    protected void openTranslation(){

    }

    //Vue Result
//    @FXML
//    private Button buttonBack;
    @FXML
    private TextField textFieldFileName;

//    @FXML
//    protected void buttonBack(){
//
//    }
    @FXML
    protected void saveTranslation(){

    }



}