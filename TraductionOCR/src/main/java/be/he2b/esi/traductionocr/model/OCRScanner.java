package be.he2b.esi.traductionocr.model;

import net.sourceforge.tess4j.Tesseract;

import java.beans.PropertyChangeSupport;
import java.io.File;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.Paths;

import static be.he2b.esi.traductionocr.utils.FileUtils.getTraineddataDirectory;
import static be.he2b.esi.traductionocr.utils.FileUtils.writeTo;

public class OCRScanner {
    private Path fileToScan;
    private Tesseract tesseract;
    private PropertyChangeSupport observable;

    public OCRScanner(Path fileToScan, Tesseract tesseract, PropertyChangeSupport observable) {
        this.fileToScan = fileToScan;
        this.tesseract = tesseract;
        this.observable = observable;
    }

    public void setFileToScan(String imageName) {

        this.fileToScan = Paths.get(imageName);
    }

    public String scan() {
        if (fileToScan == null) {
            //view.printError("Erreur : Aucun fichier valide à scanner.");
            return null;
        }

        try {
            String dataDirectory = getTraineddataDirectory();
            tesseract.setDatapath(dataDirectory);
            tesseract.setLanguage("fra");

            File imageFile = new File(fileToScan.toUri());
            return tesseract.doOCR(imageFile);

            //view.printResult("Scan en cours...\nRésultat sauvegardé dans : " + externalPath.getFileName());
            //fireproperty et enlever le type de retour
        } catch (Exception e) {
            //view.printError("Erreur lors de l'OCR: " + e.getMessage());
        }
        return null;

    }

    public Path getFileToScan() {
        return fileToScan;
    }

    void setTesseract(Tesseract tesseract) {
        this.tesseract = tesseract;
    }


}
