package be.he2b.esi.traductionocr.controller;

import be.he2b.esi.traductionocr.OCRApplication;
import be.he2b.esi.traductionocr.dto.LanguageDto;
import be.he2b.esi.traductionocr.dto.TranslatedFileDto;
import be.he2b.esi.traductionocr.repository.LanguageDao;
import be.he2b.esi.traductionocr.utils.FileUtils;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.DirectoryChooser;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.util.List;

public class FXController implements PropertyChangeListener {
    private final OCRController controller = new OCRController(this);
    private final LanguageDao languageDao = new LanguageDao();
    private static int userId;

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
            throw new RuntimeException(e);
            // todo: afficher erreur quelque part? Erreur possible??
        }
        });

            //todo: Platform.runlater?

    }

    public void initialize() {
        /*
        this.choiceLangFrom.getItems().setAll(Languages.values());
        this.choiceLangFrom.setValue(Languages.ENGLISH);
        this.choiceLangTranslate.getItems().setAll(Languages.values());
        this.choiceLangTranslate.setValue(Languages.FRENCH);
         */
        List<LanguageDto> languages = languageDao.findAll();
        List<String> languagesNames = controller.getLanguageNames(languages);

        this.choiceLangFrom.getItems().setAll(languagesNames);
        this.choiceLangFrom.setValue(languagesNames.get(0));
        this.choiceLangTranslate.getItems().setAll(languagesNames);
        this.choiceLangTranslate.setValue(languagesNames.get(1));


        this.listViewImagestoTranslate.getItems().setAll(this.controller.getImages());
        this.listViewTranslations.getItems().setAll(this.controller.getTranslations(userId));
    }

    public void setApp(OCRApplication app){
        this.app = app;
    }

    //Vue login
    @FXML
    private TextField textFieldLogin;

    @FXML
    protected void login() {
        this.controller.login(textFieldLogin.getText());
        userId = controller.getUserId();
        try {
            app.setRoot("mainMenu");
        } catch (IOException e) {
            // todo: afficher erreur quelque part sur la page login?
        }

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
    private Button buttonTranslate;

    @FXML
    private ImageView imagePreview = new ImageView();

    @FXML
    protected void scanAndTranslate(){
        this.buttonTranslate.setDisable(true);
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
        String selectedName = listViewTranslations.getSelectionModel().getSelectedItem();
        if (selectedName == null) {
            return;
        }
        String trueName = userId + "_" + selectedName;
        TranslatedFileDto selectedFile = controller.getTranslationByName(trueName);
        if (selectedFile == null) {
            return;
        }

        String imagePath = selectedFile.originalImage();
        String translatedText = FileUtils.readTranslationFile(selectedName);

        try {
            app.setRoot("result");
            FXController newController = (FXController) app.getController();

            newController.labelScanned.setText("");
            newController.labelTranslation.setText(translatedText);

            newController.imageScanned.setImage(new Image(new FileInputStream(imagePath)));


        } catch (IOException e) {
            throw new RuntimeException("Erreur lors du chargement de la page de résultat", e);
        }

    }

    @FXML
    protected void deleteTranslation() {
        String selectedName = listViewTranslations.getSelectionModel().getSelectedItem();
        if (selectedName == null) {
            return;
        }

        String trueName = userId + "_" + selectedName;

        controller.deleteTranslation(trueName);
        FileUtils.deleteFile(selectedName+".txt");
        listViewTranslations.getItems().remove(selectedName);

    }


    @FXML
    private void loadPreview(){
        String path = this.controller.getImage(this.listViewImagestoTranslate.getSelectionModel().getSelectedItem());
        try {
            this.imagePreview.setImage(new Image(new FileInputStream(path)));
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
            //todo: message d'erreur affiché sur l'UI (pas popup)
        }
    }

    @FXML
    private void changeImagesFolder(){
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setInitialDirectory(this.controller.getImagesFolder());
        chooser.setTitle("Sélectionner un nouveau dossier pour les images");
        File selectedDir = chooser.showDialog(this.app.getStage());
        if (selectedDir != null) {
            this.controller.updateImagesFolder(selectedDir.toPath().toString());
            //Abosulte path? Or suppose the app doesn't move folder?
        }
    }

    private void updateWorkingDirectory (Path path){

    }

    @FXML
    private void changeTranslationsFolder(){
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setInitialDirectory(this.controller.getTranslationsFolder());
        chooser.setTitle("Sélectionner un nouveau dossier pour les traductions");
        File selectedDir = chooser.showDialog(this.app.getStage());
        if (selectedDir != null) {
            this.controller.updateTranslationsFolder(selectedDir.toPath().toString());
            //Abosulte path? Or suppose the app doesn't move folder?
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
        this.controller.saveTranslation(
                this.textFileFileName.getText(),
                this.controller.getCurrentImageURL(),
                this.labelTranslation.getText(),
                userId
        );
    }

    @FXML
    private void buttonBack(){
        try {
            app.setRoot("mainMenu");
        } catch (IOException e) {
            throw new RuntimeException(e);
            //todo
        }
    }

    @FXML
    private void backToLogin(){
        try{
            app.setRoot("login");
        }catch (IOException e){
            throw new RuntimeException(e);
            //todo
        }
    }


}