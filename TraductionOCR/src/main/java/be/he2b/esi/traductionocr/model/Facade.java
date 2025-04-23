package be.he2b.esi.traductionocr.model;

import be.he2b.esi.traductionocr.repository.TraductionRepository;
import be.he2b.esi.traductionocr.utils.Languages;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.lang.reflect.Parameter;
import java.nio.file.Path;
import java.util.List;

public class Facade {
    private final OCRScanner scanner;
    private final Translation translation;
    private final User user;

    private final TraductionRepository traductionRepository = new TraductionRepository();


    //User
    public Facade(PropertyChangeListener observerOCR, PropertyChangeListener observerFX) {
        this.scanner = new OCRScanner();
        this.scanner.addObserver(observerOCR);
        this.translation = new Translation();
        this.translation.addObserver(observerFX);
        this.user = new User(traductionRepository);
    }

    public void login (String name){
        this.user.login(name);
    }

    public void saveTranslation(String name, String originalName){
        this.user.saveTranslation(name, originalName);
    }

    public List<String> getTranslations(){
        return this.user.getTranslations();
    }

    public List<String> getImagesToScan(){
        return this.user.getImagesToScan();
    }

    // Translation
    public void translate(){
        this.translation.translate();
    }

    public void setToTranslate(String toTranslate) {
        this.translation.setToTranslate(toTranslate);
    }

    public void setOrigin(Languages origin) {
        this.translation.setOrigin(origin);
    }

    public void setDest(Languages dest) {
        this.translation.setDest(dest);
    }

    public void runTranslation(){
        this.translation.start();
    }

    //OCR

    public void setFileToScan(String imageName){
        this.scanner.setFileToScan(imageName);
    }

    public void runOCR(){
        this.scanner.start();
    }

    public void setLangOCR(Languages lang){
        this.scanner.setLanguage(lang);
    }
}
