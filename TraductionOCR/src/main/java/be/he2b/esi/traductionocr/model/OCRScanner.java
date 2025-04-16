package be.he2b.esi.traductionocr.model;

import be.he2b.esi.traductionocr.utils.Languages;
import net.sourceforge.tess4j.Tesseract;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.File;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.Paths;

import static be.he2b.esi.traductionocr.utils.FileUtils.getTraineddataDirectory;
import static be.he2b.esi.traductionocr.utils.FileUtils.writeTo;

public class OCRScanner extends Thread {
    private Path fileToScan;
    private Tesseract tesseract;
    private PropertyChangeSupport observable;

    public OCRScanner() {
        this.observable = new PropertyChangeSupport(this);
        this.fileToScan = fileToScan;
        this.tesseract = new Tesseract();
        this.observable = observable;
    }

    public void setFileToScan(String imageName) {
        this.fileToScan = Paths.get(imageName);
    }

    public void addObserver(PropertyChangeListener observer){
        observable.addPropertyChangeListener(observer);
    }

    public void run() {
        if (fileToScan == null) {
            //view.printError("Erreur : Aucun fichier valide à scanner.");
            return;
        }

        try {
            String dataDirectory = getTraineddataDirectory();
            tesseract.setDatapath(dataDirectory);

            File imageFile = new File(fileToScan.toUri());

            observable.firePropertyChange("resultOCR", null, tesseract.doOCR(imageFile));

            //view.printResult("Scan en cours...\nRésultat sauvegardé dans : " + externalPath.getFileName());

        } catch (Exception e) {
            //view.printError("Erreur lors de l'OCR: " + e.getMessage());
        }

    }

    void setLanguage (Languages lang){
        this.tesseract.setLanguage(lang.ocrName);
    }

}
