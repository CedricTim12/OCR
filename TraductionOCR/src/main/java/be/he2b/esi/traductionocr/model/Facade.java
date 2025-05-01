package be.he2b.esi.traductionocr.model;

import be.he2b.esi.traductionocr.dto.LanguageDto;
import be.he2b.esi.traductionocr.dto.TranslatedFileDto;
import be.he2b.esi.traductionocr.repository.TraductionRepository;
import be.he2b.esi.traductionocr.utils.FileUtils;
import be.he2b.esi.traductionocr.utils.Languages;

import java.beans.PropertyChangeListener;
import java.io.File;
import java.io.FileNotFoundException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Facade {
    private final OCRScanner scanner;
    private final Translation translation;
    private final User user;

    private final TraductionRepository traductionRepository = new TraductionRepository();


    //User
    public Facade(PropertyChangeListener observerController, PropertyChangeListener observerFX) {
        this.scanner = new OCRScanner();
        this.scanner.addObserver(observerController);
        this.translation = new Translation();
        this.translation.addObserver(observerFX);
        this.user = new User(traductionRepository);
    }

    public void login(String name) {
        this.user.login(name);
    }

    public void saveTranslation(String name, String path, String translation, int id) {
        this.user.saveTranslation(name, path, id);
        FileUtils.writeTo(translation, name);
    }

    public List<String> getTranslations(int id) {
        return this.user.getTranslations(id);
    }

    public List<String> getImagesToScan() {
        return this.user.getImagesToScan();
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

    public void runTranslation() {
        this.translation.start();
    }

    public TranslatedFileDto getTranslationByName(String name) {
        return traductionRepository.findTranslatedFileByName(name);
    }

    public void deleteTranslationByName(String name) {
        TranslatedFileDto translatedFileDto = traductionRepository.findTranslatedFileByName(name);

        traductionRepository.deleteFile(translatedFileDto.id());
    }


    //OCR

    public void setFileToScan(String imageName) {
        try {
            this.scanner.setFileToScan(imageName);
        } catch (FileNotFoundException e) {
            throw new RuntimeException("Cannot set file to scan: " + e);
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
        return FileUtils.getImage(file).toAbsolutePath().toString();
    }

    public List<String> getLanguageNames(List<LanguageDto> languages) {
        List<String> languageNames = new ArrayList<>();
        for (LanguageDto language : languages) {
            languageNames.add(language.name());
        }
        return languageNames;
    }

    public void updateImagesFolder(String path) {
        FileUtils.setImagesFolder(path + "/");
    }

    public void updateTranslationsFolder(String path) {
        FileUtils.setTranslationsFolder(path + "/");
    }

    public File getImagesFolder() {
        return new File(FileUtils.getImagesFolder());
    }

    public File getTranslationsFolder() {
        return new File(FileUtils.getTranslationsFolder());
    }
}
