package be.he2b.esi.traductionocr.controller;

import be.he2b.esi.traductionocr.model.Facade;
import be.he2b.esi.traductionocr.utils.Languages;

import java.beans.PropertyChangeListener;
import java.util.List;

public class OCRController {
    Facade facade;

    FXController view;

    public OCRController(PropertyChangeListener observer, FXController view) {
        this.facade = new Facade(observer);
        this.view = view;
    }

    //User
    public void login (String name){
        this.facade.login(name);
    }
    public List<String> getImages(){
        return this.facade.getImagesToScan();
    }

    public void saveTranslation(String name, String originalName){
        this.facade.saveTranslation(name, originalName);
    }

    public List<String> getTranslations(){
        return this.facade.getTranslations();
    }

    public List<String> getImagesToScan(){
        return this.facade.getImagesToScan();
    }

    // Translation
    public void translate(){
        this.facade.translate();
    }

    public void setToTranslate(String toTranslate) {
        this.facade.setToTranslate(toTranslate);
    }

    public void setOrigin(Languages origin) {
        this.facade.setOrigin(origin);
    }

    public void setDest(Languages dest) {
        this.facade.setDest(dest);
    }

    public void runTranslation(){
        this.facade.runTranslation();
    }

    //OCR

    public void setFileToScan(String imageName){
        this.facade.setFileToScan(imageName);
    }

    public void runOCR(){
        this.facade.runOCR();
    }

    public void setLangOCR(Languages lang){
        this.facade.setLangOCR(lang);
    }
}
