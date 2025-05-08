package be.he2b.esi.traductionocr.controller;

import be.he2b.esi.traductionocr.dto.LanguageDto;
import be.he2b.esi.traductionocr.dto.TranslatedFileDto;
import be.he2b.esi.traductionocr.exception.FileException;
import be.he2b.esi.traductionocr.model.Facade;
import be.he2b.esi.traductionocr.utils.FileUtils;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class OCRController implements PropertyChangeListener{
    private final Facade facade;
    private final PropertyChangeSupport observable;


    public OCRController(FXController view) {
        this.observable = new PropertyChangeSupport(this);
        this.facade = new Facade(this, view);
        this.addObserver(view);
    }

    public void addObserver(PropertyChangeListener observer){
        observable.addPropertyChangeListener(observer);
    }


    //User
    public void login (String name){
        this.facade.login(name);
    }
    public List<String> getImages(){
        return this.facade.getImagesToScan();
    }

    public void saveTranslation(String name, String path, String translation, int id){
        this.facade.saveTranslation(name, path, translation, id);
    }

    public List<String> getTranslations(int id){
        return this.facade.getTranslations(id);
    }

    public int getUserId(){
        return facade.getUserId();
    }

    // Translation
    public void setOrigin(LanguageDto origin) {
        this.facade.setOrigin(origin);
    }

    public void setDest(LanguageDto dest) {
        this.facade.setDest(dest);
    }

    public void deleteTranslation(String name){
        facade.deleteTranslationByName(name);
    }


    public String getToTranslate(){
        return this.facade.getToTranslate();
    }

    public TranslatedFileDto getTranslationByName(String name) {
        return facade.getTranslationByName(name);
    }

    public void removeMissingTranslationsFromDb(int userId){
        this.facade.removeMissingTranslationsFromDb(userId);
    }



    //OCR

    public void setFileToScan(String imageName){
        this.facade.setFileToScan(imageName);
    }

    public void runOCR(){
        this.facade.runOCR();
    }

    public void setLangOCR(LanguageDto lang){
        this.facade.setLangOCR(lang);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        this.facade.setToTranslate((String) evt.getNewValue());
        this.facade.translate();
    }
    public String getCurrentImageURL() {
        return this.facade.getCurrentImageURL();
    }

    public String getImage(String file){
        return this.facade.getImage(file);
    }

    public List<String> getLanguageNames(List<LanguageDto> languages) {
        return this.facade.getLanguageNames(languages);
    }

    public void updateImagesFolder(String path){
        this.facade.updateImagesFolder(path);
    }
    public void updateTranslationsFolder(String path){
        this.facade.updateTranslationsFolder(path);
    }

    public File getImagesFolder() {
        return this.facade.getImagesFolder();
    }

    public File getTranslationsFolder() {
        return this.facade.getTranslationsFolder();
    }

    public boolean isTrainedDataFound(String lang){
        return this.facade.isTrainedDataFound(lang);
    }

    public void downloadLanguage (String lang){
        this.facade.downloadLanguage(lang);
    }

    public String readTranslationFile(String fileName){
        return this.facade.readTranslationFile(fileName);
    }
    public void deleteFile(String fileName) {
        this.facade.deleteFile(fileName);
    }

    //Languages
    public LanguageDto getLanguageByName(String name){
        return this.facade.getLanguageByName(name);
    }

    public List<LanguageDto> getAllLanguages(){
        return this.facade.getAllLanguages();
    }

    public void createFolder(String path){
        this.facade.createFolder(path);
    }
    public boolean isFolderFound(String path){
        return this.facade.isFolderFound(path);
    }
}
