package be.he2b.esi.traductionocr.model;

import be.he2b.esi.traductionocr.dto.LanguageDto;
import be.he2b.esi.traductionocr.repository.TraductionRepository;
import be.he2b.esi.traductionocr.utils.FileUtils;

import java.beans.PropertyChangeListener;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.FileSystemException;
import java.nio.file.NotDirectoryException;
import java.util.ArrayList;
import java.util.List;

public class Facade {
    private final OCRScanner scanner;
    private final Translation translation;
    private final User user;


    //User
    public Facade(PropertyChangeListener observerController, PropertyChangeListener observerFX) {
        try {
            this.scanner = new OCRScanner();
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Could not instantiate ORCScanner due to error with data directory" + e.getMessage());
        }
        this.scanner.addObserver(observerController);
        this.translation = new Translation();
        this.translation.addObserver(observerFX);
        this.user = new User(new TraductionRepository());
    }

    public void login (String name){
        this.user.login(name);
    }

    public void saveTranslation(String name, String path, String translation){
        this.user.saveTranslation(name, path);
        try {
            FileUtils.writeTo(translation, name);
        } catch (IOException e) {
            throw new RuntimeException("Could not save translation", e.getCause());
        }
    }

    public List<String> getTranslations(){
        return this.user.getTranslations();
    }

    public List<String> getImagesToScan(){
        try {
            return this.user.getImagesToScan();
        } catch (IOException e) {
            throw new RuntimeException("Could not get images", e.getCause());
        }
    }

    // Translation
    public void translate(){
        this.translation.translate();
    }

    public void setToTranslate(String toTranslate) {
        this.translation.setToTranslate(toTranslate);
    }

    public void setOrigin(LanguageDto origin) {
        this.translation.setOrigin(origin);
    }

    public void setDest(LanguageDto dest) {
        this.translation.setDest(dest);
    }

    public void runTranslation(){
        this.translation.start();
    }

    //OCR

    public void setFileToScan(String imageName){
        try {
            this.scanner.setFileToScan(imageName);
        } catch (FileNotFoundException e) {
            throw new RuntimeException("Cannot set file to scan" + e);
        }
    }

    public void setLangOCR(LanguageDto lang){
        this.scanner.setLanguage(lang);
    }

    public String getToTranslate(){
        return this.translation.getToTranslate();
    }
    public void runOCR(){
        this.scanner.start();
    }

    public String getCurrentImageURL() {
        return this.scanner.getImageURL();
    }

    public String getImage(String file){
        return FileUtils.getImage(file).toAbsolutePath().toString();
    }

    public List<String> getLanguageNames(List<LanguageDto> languages) {
        List<String> languageNames = new ArrayList<>();
        for (LanguageDto language : languages) {
            languageNames.add(language.name());
        }
        return languageNames;
    }

    public void updateImagesFolder(String path){
        try {
            FileUtils.setImagesFolder(path + "/");
        } catch (FileSystemException e) {
            throw new RuntimeException("Cannot update images folder", e.getCause());
        }
    }

    public void updateTranslationsFolder(String path){
        try {
            FileUtils.setTranslationsFolder(path + "/");
        } catch (NotDirectoryException e) {
            throw new RuntimeException("Could not update translations folder", e.getCause());
        }
    }

    public File getImagesFolder() {
        return new File(FileUtils.getImagesFolder());
    }

    public File getTranslationsFolder() {
        return new File(FileUtils.getTranslationsFolder());
    }
}
