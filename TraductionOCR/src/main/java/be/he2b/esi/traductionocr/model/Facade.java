package be.he2b.esi.traductionocr.model;

import be.he2b.esi.traductionocr.dto.LanguageDto;
import be.he2b.esi.traductionocr.dto.TranslatedFileDto;
import be.he2b.esi.traductionocr.exception.FileException;
import be.he2b.esi.traductionocr.exception.RepositoryException;
import be.he2b.esi.traductionocr.repository.TraductionRepository;
import be.he2b.esi.traductionocr.utils.FileUtils;

import java.beans.PropertyChangeListener;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.NotDirectoryException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Facade {
    private final OCRScanner scanner;
    private final Translation translation;
    private final User user;

    private TraductionRepository traductionRepository = new TraductionRepository();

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

    public Facade(OCRScanner scanner, Translation translation, User user, TraductionRepository traductionRepository) {
        this.scanner = scanner;
        this.translation = translation;
        this.user = user;
        this.traductionRepository = traductionRepository;
    }


    public void login(String name) {
        this.user.login(name);
    }

    /**
     * Saves the translation to path using given name.
     * @param name String. The name for the file.
     * @param path Path. Where to save the file.
     * @param translation String. The content to save.
     * @throws RuntimeException After having caught possible IOExceptions from writing in the file system
     */
    public void saveTranslation(String name, String path, String translation, int id) {
        this.user.saveTranslation(name, path, id);
        try {
            FileUtils.writeTo(translation,id + "_" + name);
        } catch (IOException e) {
            throw new RepositoryException("Impossible de sauver la traduction", e.getCause());
        }
    }

    public List<String> getTranslations(int id) {
        return this.user.getTranslations(id);
    }

    /**
     * Returns a list of containing all images names
     * @return List<String>
     * @throws RuntimeException After having caught possible IOExceptions from reading the file system
     */
    public List<String> getImagesToScan(){
        try {
            return this.user.getImagesToScan();
        } catch (IOException e) {
            throw new FileException("Impossible de récupérer les images. ", e.getCause());
        }
    }

    public int getUserId() {
        return user.getId();
    }

    // Translation
    public void translate() {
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

    public TranslatedFileDto getTranslationByName(String name) {
        return traductionRepository.findTranslatedFileByName(name);
    }

    public void deleteTranslationByName(String name) {
        TranslatedFileDto translatedFileDto = traductionRepository.findTranslatedFileByName(name);
        traductionRepository.deleteFile(translatedFileDto.id());
    }

    public void removeMissingTranslationsFromDb(int userId) {
        List<TranslatedFileDto> translationsInDb = traductionRepository.findFilesByUserId(userId);
        try {
            List<String> translationFiles = FileUtils.getTranslationsFolderContent();
            for (TranslatedFileDto file : translationsInDb) {
                String actualFileName = file.name() + ".txt";
                if (!translationFiles.contains(actualFileName)) {
                    traductionRepository.deleteFile(file.id());
                }
            }
        }catch (IOException e){
            throw new FileException("Erreur fichiers : ", e.getCause());
        }
    }

    //OCR

    /**
     * Sets the file to be scanned by the OCR
     * @param imageName String. The name of the image
     * @throws RuntimeException After having caught possible FileNotFoundException from checking if the file with the name exists
     */
    public void setFileToScan(String imageName){
        try {
            this.scanner.setFileToScan(imageName);
        } catch (FileNotFoundException e) {
            throw new FileException("Impossible de sélectionner le fichier à scanner. " + e);
        }
    }

    public void setLangOCR(LanguageDto lang) {
        this.scanner.setLanguage(lang);
    }

    public String getToTranslate() {
        return this.translation.getToTranslate();
    }

    public void runOCR() {
        this.scanner.start();
    }

    public String getCurrentImageURL() {
        return this.scanner.getImageURL();
    }

    public String getImage(String file) {
        return Objects.requireNonNull(FileUtils.getImage(file)).toAbsolutePath().toString();
    }

    public List<String> getLanguageNames(List<LanguageDto> languages) {
        List<String> languageNames = new ArrayList<>();
        for (LanguageDto language : languages) {
            languageNames.add(language.name());
        }
        return languageNames;
    }

    /**
     * Updates the image folder to a new one
     * @param path String
     * @throws RuntimeException After having caught possible NotDirectoryException from the given path possibly not being a directory
     */
    public void updateImagesFolder(String path){
        try {
            FileUtils.setImagesFolder(path + "/");
        } catch (NotDirectoryException e) {
            throw new FileException("Impossible de mettre à jour le dossier images", e.getCause());
        }
    }

    /**
     * Updates the translation folder to a new one
     * @param path String
     * @throws RuntimeException After having caught possible NotDirectoryException from the given path possibly not being a directory
     */
    public void updateTranslationsFolder(String path){
        try {
            FileUtils.setTranslationsFolder(path + "/");
        } catch (NotDirectoryException e) {
            throw new FileException("Impossible de mettre à jour le dossier traduction", e.getCause());
        }
    }

    public File getImagesFolder() {
        return new File(FileUtils.getImagesFolder());
    }

    public File getTranslationsFolder() {
        return new File(FileUtils.getTranslationsFolder());
    }

    /**
     * Download given language from <a href="https://raw.githubusercontent.com/tesseract-ocr/tessdata/main/">githubusercontent api</a>
     * @param lang String. Respecting the ISO 693-2 format, from the here above-mentioned git
     * @throws RuntimeException After having caught possible IOException or URISyntaxException from either trying
     * to download a trained data file or saving that same file to local file system
     */
    public void downloadLanguage(String lang){
        try {
            FileUtils.downloadOCRLanguage(lang);
        } catch (IOException e) {
            throw new FileException("Erreur lors du téléchargement du .traineddata ", e.getCause());
        } catch (URISyntaxException e) {
            throw new FileException("Erreur lors de l'écriture du nouveau fichier .traineddata", e.getCause());
        }
    }

    /**
     * Return true if the trained data file was found
     * @param lang String. The 3-letter code for the language respecting the ISO 693-2 format
     * @return Boolean
     */
    public boolean isTrainedDataFound(String lang){
        try{
            return FileUtils.isTrainedDataFound(lang);
        } catch (URISyntaxException e) {
            throw new FileException("Erreur lors de l'ouverture du dossier ou fichier", e.getCause());
        }
    }

    public String readTranslationFile(String fileName){
        try {
            return FileUtils.readTranslationFile(fileName);
        }
        catch (IOException e){
            throw new FileException("Erreur lors de la lecture de la traduction", e.getCause());
        }
    }

    public void deleteFile(String fileName) {
        try{
            FileUtils.deleteFile(fileName);
        }
        catch (IOException e){
            throw new FileException("Erreur lors de la suppression du fichier: " + fileName, e.getCause());
        }
    }

    //Languages
    public LanguageDto getLanguageByName(String languageName) {
        return traductionRepository.findLanguageByName(languageName);
    }

    public List<LanguageDto> getAllLanguages() {
        return traductionRepository.findAllLanguages();
    }

    public void createFolder(String path){
        try {
            FileUtils.createFolder(Path.of(path));
        }catch (IOException e){
            throw new FileException("Erreur lors de la création du dossier: ", e.getCause());
        }
    }

    public boolean isFolderFound(String path){
        return FileUtils.isFolderFound(path);
    }
}
