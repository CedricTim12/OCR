package be.he2b.esi.traductionocr.model;

import be.he2b.esi.traductionocr.dto.LanguageDto;
import be.he2b.esi.traductionocr.utils.FileUtils;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.FileNotFoundException;
import java.net.URISyntaxException;
import java.nio.file.Path;


public class OCRScanner extends Thread {
    private static Path fileToScan;
    private final Tesseract tesseract;
    private final PropertyChangeSupport observable;

    public OCRScanner() throws URISyntaxException {
        this.observable = new PropertyChangeSupport(this);
        this.tesseract = new Tesseract();
        String dataDirectory = FileUtils.getTraineddataDirectory();
        tesseract.setDatapath(dataDirectory);
    }

    public void setFileToScan(String imageName) throws FileNotFoundException {
        if(isFileFound(imageName)){
           fileToScan = FileUtils.getImage(imageName);
        }
        else
            throw new FileNotFoundException("No File found: " + imageName);
    }

    public boolean isFileFound(String imageName){
        return FileUtils.isImageFound(imageName);
    }

    public void addObserver(PropertyChangeListener observer){
        observable.addPropertyChangeListener(observer);
    }

    public void run() {
        try {
            String results = tesseract.doOCR(this.fileToScan.toFile());
            observable.firePropertyChange("resultOCR", null, results);
        } catch (TesseractException e) {
            throw new RuntimeException("Erreur lors de l'exécution de l'OCR", e.getCause());
        }

    }

    void setLanguage (LanguageDto lang){
        this.tesseract.setLanguage(lang.ocrName());
    }

    public String getImageURL() {
        return fileToScan.toAbsolutePath().toString();
    }
}
