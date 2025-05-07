package be.he2b.esi.traductionocr.controller;

import be.he2b.esi.traductionocr.OCRApplication;
import be.he2b.esi.traductionocr.dto.LanguageDto;
import be.he2b.esi.traductionocr.dto.TranslatedFileDto;
import be.he2b.esi.traductionocr.model.FileException;
import be.he2b.esi.traductionocr.repository.LanguageDao;
import be.he2b.esi.traductionocr.repository.RepositoryException;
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
    private static int userId;

    private OCRApplication app;

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        Platform.runLater(()-> {
            this.buttonTranslate.setDisable(false);
            app.setRoot("result");
            FXController newController = (FXController) this.app.getController();
                newController.labelScanned.setText(this.controller.getToTranslate());
                newController.labelTranslation.setText(evt.getNewValue().toString());
                try {
                    newController.imageScanned.setImage(new Image(new FileInputStream(this.controller.getCurrentImageURL())));
                } catch (FileNotFoundException e) {
                    app.showErrorDialog(e.getMessage());
                }
        });
    }

    public void initialize() {
        List<LanguageDto> languages = controller.getAllLanguages();
        List<String> languagesNames = controller.getLanguageNames(languages);

        this.choiceLangFrom.getItems().setAll(languagesNames);
        this.choiceLangFrom.setValue(languagesNames.get(0));
        this.choiceLangTranslate.getItems().setAll(languagesNames);
        this.choiceLangTranslate.setValue(languagesNames.get(1));


        this.listViewImagestoTranslate.getItems().setAll(this.controller.getImages());
        this.controller.removeMissingTranslationsFromDb(userId);
        try {
            this.listViewImagestoTranslate.getItems().setAll(this.controller.getImages());
        }catch (FileException e){
            this.app.showErrorDialog(e.getMessage());
        }
        this.listViewTranslations.getItems().setAll(this.controller.getTranslations(userId));
    }

    public void setApp(OCRApplication app){
        this.app = app;
    }

    //Vue login
    @FXML
    private TextField textFieldLogin;

    /**
     * Logs the user and changes the scene to the main menu
     */
    @FXML
    protected void login() {
        this.controller.login(textFieldLogin.getText());
        userId = controller.getUserId();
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

    /**
     * Gathers all necessary information (origin and destination languages) and scans the image for text which is then
     * translated
     */
    @FXML
    private void scanAndTranslate(){
        try {
            String selectedOriginName = choiceLangFrom.getValue();
            String selectedDestName = choiceLangTranslate.getValue();
            LanguageDto originLang = controller.getLanguageByName(selectedOriginName);
            LanguageDto destLang = controller.getLanguageByName(selectedDestName);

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
        }catch (FileException e){
            app.showErrorDialog(e.getMessage());
        }
    }

    @FXML
    protected void openTranslation() {
        String selectedName = listViewTranslations.getSelectionModel().getSelectedItem();
        if (selectedName == null) {
            return;
        }
        String trueName = userId + "_" + selectedName;
        TranslatedFileDto selectedFile = controller.getTranslationByName(trueName);
        if (selectedFile == null) {
            return;
        }
        try {
            String translatedText = this.controller.readTranslationFile(selectedName);
            String imagePath = selectedFile.originalImage();
            app.setRoot("result");
            FXController newController = (FXController) app.getController();
            newController.labelTranslation.setText(translatedText);
        }catch (IOException e){
            throw new RuntimeException("Erreur de lecture du fichier traduit : ", e.getCause());
        }
        try {
            newController.imageScanned.setImage(new Image(new FileInputStream(imagePath)));
            newController.labelScanned.setText("");
        } catch (IOException e) {
            app.showErrorDialog(e.getMessage());
        }

    }

    /**
     * Loads the image in a window to be shown to the user
     */
    @FXML
    protected void deleteTranslation() {
        String selectedName = listViewTranslations.getSelectionModel().getSelectedItem();
        if (selectedName == null) {
            return;
        }

        String trueName = userId + "_" + selectedName;

        controller.deleteTranslation(trueName);
        try {
            this.controller.deleteFile(selectedName+".txt");
        }catch (FileException e){
            app.showErrorDialog(e.getMessage());
        }

        listViewTranslations.getItems().remove(selectedName);

    }

    /**
     * Loads the image in a window to be shown to the user
     */
    @FXML
    private void loadPreview(){
        Object obj = this.listViewImagestoTranslate.getSelectionModel().getSelectedItem();
        String path;
        if(obj != null)
             path = this.controller.getImage(this.listViewImagestoTranslate.getSelectionModel().getSelectedItem());
        else
            return;
        try {
            this.imagePreview.setImage(new Image(new FileInputStream(path)));
        } catch (FileNotFoundException e) {
            app.showErrorDialog(e.getMessage());
        }
    }

    /**
     * Adapts the image folder to user's choice
     */
    @FXML
    private void changeImagesFolder(){
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setInitialDirectory(this.controller.getImagesFolder());
        chooser.setTitle("Sélectionner un nouveau dossier pour les images");
        File selectedDir = chooser.showDialog(this.app.getStage());
        if (selectedDir != null) {
            try {
                this.controller.updateImagesFolder(selectedDir.toPath().toString());
                this.listViewImagestoTranslate.getItems().setAll(this.controller.getImages());
            }catch (FileException e){
                app.showErrorDialog(e.getMessage());
            }
        }
    }

    /**
     * Opens the current image folder using the user's default file browser
     */
    @FXML
    private void openImagesFolder(){
        try {
            Desktop.getDesktop().open(new File(this.controller.getImagesFolder().toURI()));
        } catch (IOException e) {
            app.showErrorDialog(e.getMessage());
        }
    }

    /**
     * Adapts the translation folder to user's choice
     */
    @FXML
    private void changeTranslationsFolder(){
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setInitialDirectory(this.controller.getTranslationsFolder());
        chooser.setTitle("Sélectionner un nouveau dossier pour les traductions");
        File selectedDir = chooser.showDialog(this.app.getStage());
        if (selectedDir != null) {
            try {
                this.controller.updateTranslationsFolder(selectedDir.toPath().toString());
            }catch (FileException e){
                app.showErrorDialog(e.getMessage());
            }
        }
    }

    /**
     * Opens the current translations folder using the user's default file browser
     */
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

    /**
     * After an image has been scanned and translated, saves the translation to a file named by the user
     */
    @FXML
    private void saveTranslation(){
        try {
            this.controller.saveTranslation(
                    this.textFileFileName.getText(),
                    this.controller.getCurrentImageURL(),
                    this.labelTranslation.getText(),
                    userId);
        }catch (RepositoryException e){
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

    /**
     * Checks if the trained data for the selected language is available locally and offers the possibility to download it
     */
    @FXML
    private void checkOCRLang(){
        String selectedOriginName = choiceLangFrom.getValue();
        LanguageDto originLang = controller.getLanguageByName(selectedOriginName);
        try {
            if (!this.controller.isTrainedDataFound(originLang.ocrName()))
                app.showErrorDialogAndDownloadLanguage(originLang.name());
        }catch (FileException e){
            app.showErrorDialog(e.getMessage());
        }
    }

    /**
     * Downloads the trained data for the currently selected language
     */
    public void downloadLanguage (){
        String selectedOriginName = choiceLangFrom.getValue();
        LanguageDto originLang = controller.getLanguageByName(selectedOriginName);
        try {
            this.controller.downloadLanguage(originLang.ocrName());
        }catch (FileException e){
            app.showErrorDialog(e.getMessage());
        }
    }




}