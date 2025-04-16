package be.he2b.esi.traductionocr.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

import java.awt.*;

public class FXController {
    //Vue login
    @FXML
    private TextField textFieldLogin;
    @FXML
    protected void login(){

    }

    //Vue Main
    @FXML
    private ListView<String> listViewImagestoTranslate;
    @FXML
    private ChoiceBox<String> choiceLangFrom;
    @FXML
    private ChoiceBox<String> choiceLangTranslate;
    @FXML
    private ListView<String> listViewTranslations;

    @FXML
    protected void translate(){

    }
    @FXML
    protected void openTranslation(){

    }

    //Vue Result
    @FXML
    private Button buttonBack;
    @FXML
    private TextField textFieldFileName;

    @FXML
    protected void buttonBack(){

    }
    @FXML
    protected void saveTranslation(){

    }



}