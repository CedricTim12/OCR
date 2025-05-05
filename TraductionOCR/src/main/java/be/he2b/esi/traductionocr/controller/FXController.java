package be.he2b.esi.traductionocr.controller;

import be.he2b.esi.traductionocr.OCRApplication;
import be.he2b.esi.traductionocr.dto.LanguageDto;
import be.he2b.esi.traductionocr.repository.LanguageDao;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.DirectoryChooser;

import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;

public class FXController implements PropertyChangeListener {
    private final OCRController controller = new OCRController(this);
    private final LanguageDao languageDao = new LanguageDao();

    private OCRApplication app;

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        System.out.println("FXController: propertyChange L22");
        Platform.runLater(()-> {
            this.buttonTranslate.setDisable(false);
        try {
            app.setRoot("result");
            FXController newController = (FXController) this.app.getController();
            newController.labelScanned.setText(this.controller.getToTranslate());
            newController.labelTranslation.setText(evt.getNewValue().toString());
            newController.imageScanned.setImage(new Image(new FileInputStream(this.controller.getCurrentImageURL())));
        } catch (IOException e) {
            app.showErrorDialog(e.getMessage());
        }
        });

            //todo: Platform.runlater?

    }

    public void initialize() {
        List<LanguageDto> languages = languageDao.findAll();
        List<String> languagesNames = controller.getLanguageNames(languages);

        this.choiceLangFrom.getItems().setAll(languagesNames);
        this.choiceLangFrom.setValue(languagesNames.get(0));
        this.choiceLangTranslate.getItems().setAll(languagesNames);
        this.choiceLangTranslate.setValue(languagesNames.get(1));


        this.listViewImagestoTranslate.getItems().setAll(this.controller.getImages());
        this.listViewTranslations.getItems().setAll(this.controller.getTranslations());
    }

    public void setApp(OCRApplication app){
        this.app = app;
    }

    //Vue login
    @FXML
    private TextField textFieldLogin;

    @FXML
    private void login() {
        try {
            this.controller.login(textFieldLogin.getText());
            app.setRoot("mainMenu");
        }
        catch (IllegalArgumentException e){
            app.showErrorDialog(e.getMessage());
        }
    }

    //Vue Main
    @FXML
    private ListView<String> listViewImagestoTranslate = new ListView<>();
    @FXML
    private ComboBox<String> choiceLangFrom = new ComboBox<>();
    @FXML
    private ComboBox<String> choiceLangTranslate = new ComboBox<>();

    @FXML
    private ListView<String> listViewTranslations = new ListView<>();

    @FXML
    private Button buttonTranslate;

    @FXML
    private ImageView imagePreview = new ImageView();


    @FXML
    private void scanAndTranslate(){
        try {
            String selectedOriginName = choiceLangFrom.getValue();
            String selectedDestName = choiceLangTranslate.getValue();
            LanguageDto originLang = languageDao.findByName(selectedOriginName).orElseThrow();
            LanguageDto destLang = languageDao.findByName(selectedDestName).orElseThrow();

            if(this.controller.isTrainedDataFound(originLang.ocrName())) {
                this.buttonTranslate.setDisable(true);
                this.controller.setFileToScan(this.listViewImagestoTranslate.getSelectionModel().getSelectedItem());
                this.controller.setLangOCR(originLang);
                this.controller.runOCR();
                this.controller.setOrigin(originLang);
                this.controller.setDest(destLang);
            }
            else{
                app.showErrorDialogAndDownloadLanguage(originLang.name());
            }
        }catch (RuntimeException e){
            app.showErrorDialog(e.getMessage());
        }
    }

    @FXML
    protected void openTranslation() {

    }

    @FXML
    private void loadPreview(){
        String path = this.controller.getImage(this.listViewImagestoTranslate.getSelectionModel().getSelectedItem());
        try {
            this.imagePreview.setImage(new Image(new FileInputStream(path)));
        } catch (FileNotFoundException e) {
            app.showErrorDialog(e.getMessage());
        }
    }

    @FXML
    private void changeImagesFolder(){
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setInitialDirectory(this.controller.getImagesFolder());
        chooser.setTitle("Sélectionner un nouveau dossier pour les images");
        File selectedDir = chooser.showDialog(this.app.getStage());
        if (selectedDir != null) {
            try {
                this.controller.updateImagesFolder(selectedDir.toPath().toString());
            }catch (RuntimeException e){
                app.showErrorDialog(e.getMessage());
            }
        }
    }

    @FXML
    private void openImagesFolder(){
        try {
            Desktop.getDesktop().open(new File(this.controller.getImagesFolder().toURI()));
        } catch (IOException e) {
            app.showErrorDialog(e.getMessage());
        }
    }

    @FXML
    private void changeTranslationsFolder(){
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setInitialDirectory(this.controller.getTranslationsFolder());
        chooser.setTitle("Sélectionner un nouveau dossier pour les traductions");
        File selectedDir = chooser.showDialog(this.app.getStage());
        if (selectedDir != null) {
            try {
                this.controller.updateTranslationsFolder(selectedDir.toPath().toString());
            }catch (RuntimeException e){
                app.showErrorDialog(e.getMessage());
            }
        }
    }

    @FXML
    private void openTranslationsFolder(){
        try {
            Desktop.getDesktop().open(new File(this.controller.getTranslationsFolder().toURI()));
        } catch (IOException e) {
            app.showErrorDialog(e.getMessage());
        }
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
        try {
            this.controller.saveTranslation(this.textFileFileName.getText(), this.controller.getCurrentImageURL(), this.labelTranslation.getText());
        }catch (RuntimeException e){
            app.showErrorDialog(e.getMessage());
        }
    }

    @FXML
    private void buttonBack(){
        app.setRoot("mainMenu");
    }

    @FXML
    private void backToLogin(){
        app.setRoot("login");
    }

    @FXML
    private void checkOCRLang(){
        String selectedOriginName = choiceLangFrom.getValue();
        LanguageDto originLang = languageDao.findByName(selectedOriginName).orElseThrow();
        try {
            if (!this.controller.isTrainedDataFound(originLang.ocrName()))
                app.showErrorDialogAndDownloadLanguage(originLang.name());
        }catch (RuntimeException e){
            app.showErrorDialog(e.getMessage());
        }
    }

    public boolean downloadLanguage (String lang){
        String selectedOriginName = choiceLangFrom.getValue();
        LanguageDto originLang = languageDao.findByName(selectedOriginName).orElseThrow();
        try {
            return this.controller.downloadLanguage(originLang.ocrName());
        }catch (RuntimeException e){
            app.showErrorDialog(e.getMessage());
            return false;
        }
    }




}