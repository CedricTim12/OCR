package be.he2b.esi.traductionocr.controller;

import be.he2b.esi.traductionocr.OCRApplication;
import be.he2b.esi.traductionocr.dto.LanguageDto;
import be.he2b.esi.traductionocr.repository.LanguageDao;
import be.he2b.esi.traductionocr.utils.FileUtils;
import be.he2b.esi.traductionocr.utils.Languages;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.sql.Connection;
import java.util.Arrays;
import java.util.List;

public class FXController implements PropertyChangeListener {
    private OCRController controller = new OCRController(this);
    private LanguageDao languageDao = new LanguageDao();

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        System.out.println("FXController: propertyChange L22");
    }

    public void initialize() {
        /*
        this.choiceLangFrom.getItems().setAll(Languages.values());
        this.choiceLangFrom.setValue(Languages.ENGLISH);
        this.choiceLangTranslate.getItems().setAll(Languages.values());
        this.choiceLangTranslate.setValue(Languages.FRENCH);
         */
        List<LanguageDto> languages = languageDao.findAll();
        List<String> languagesNames = FileUtils.getLanguageNames(languages);

        this.choiceLangFrom.getItems().setAll(languagesNames);
        this.choiceLangFrom.setValue(languagesNames.get(0));
        this.choiceLangTranslate.getItems().setAll(languagesNames);
        this.choiceLangTranslate.setValue(languagesNames.get(1));


        this.listViewImagestoTranslate.getItems().setAll(this.controller.getImages());
        this.listViewTranslations.getItems().setAll(this.controller.getTranslations());
    }

    //Vue login
    @FXML
    private TextField textFieldLogin;

    @FXML
    protected void login() {
        try {
            OCRApplication.setRoot("mainMenu");
        } catch (IOException e) {
            // todo: afficher erreur quelque part sur la page login?
        }
        this.controller.login(textFieldLogin.getText());
    }

    //Vue Main
    @FXML
    private ListView<String> listViewImagestoTranslate = new ListView<>();
    @FXML
    //private ChoiceBox<Languages> choiceLangFrom = new ChoiceBox<>();
    private ChoiceBox<String> choiceLangFrom = new ChoiceBox<>();
    @FXML
    //private ChoiceBox<Languages> choiceLangTranslate = new ChoiceBox<>();
    private ChoiceBox<String> choiceLangTranslate = new ChoiceBox<>();

    @FXML
    private ListView<String> listViewTranslations = new ListView<>();

    @FXML
    protected void scanAndTranslate() {
        this.controller.setFileToScan(this.listViewImagestoTranslate.getSelectionModel().getSelectedItem());
        String selectedOriginName = choiceLangFrom.getValue();
        String selectedDestName = choiceLangTranslate.getValue();

        LanguageDto originLang = languageDao.findByName(selectedOriginName).orElseThrow();
        LanguageDto destLang = languageDao.findByName(selectedDestName).orElseThrow();

        this.controller.setLangOCR(originLang);
        this.controller.runOCR();

        this.controller.setOrigin(originLang);
        this.controller.setDest(destLang);
    }

    @FXML
    protected void openTranslation() {

    }

    //Vue Result

    @FXML
    private TextField textFieldFileName;

    @FXML
    protected void saveTranslation() {

    }


}