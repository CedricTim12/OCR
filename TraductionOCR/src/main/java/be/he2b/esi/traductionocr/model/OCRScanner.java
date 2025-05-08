package be.he2b.esi.traductionocr.model;

import be.he2b.esi.traductionocr.dto.LanguageDto;
import be.he2b.esi.traductionocr.exception.FileException;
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

    /**
     * Sets the image file to be scanned by the OCR scanner
     * @param imageName String. Name, with extension, of the image file
     * @throws FileNotFoundException if the file cannot be found in the image folder
     */
    public void setFileToScan(String imageName) throws FileNotFoundException {
        if(isFileFound(imageName)){
           fileToScan = FileUtils.getImage(imageName);
        }
        else
            throw new FileNotFoundException("Aucun fichier trouvé: " + imageName);
    }

    public boolean isFileFound(String imageName){
        return FileUtils.isImageFound(imageName);
    }

    public void addObserver(PropertyChangeListener observer){
        observable.addPropertyChangeListener(observer);
    }

    /**
     * Starts the OCR scan on the currently set image file. Fires a property change to observers with result of the scan
     * @throws RuntimeException After having caught a possible TesseractException from scanning the image
     */
    @Override
    public void run() {
        try {
            String results = tesseract.doOCR(fileToScan.toFile());
            observable.firePropertyChange("resultOCR", null, results);
        } catch (TesseractException e) {
            throw new FileException("Erreur lors de l'exécution de l'OCR", e.getCause());
        }

    }

    void setLanguage (LanguageDto lang){
        this.tesseract.setLanguage(lang.ocrName());
    }

    public String getImageURL() {
        return fileToScan.toAbsolutePath().toString();
    }


}
