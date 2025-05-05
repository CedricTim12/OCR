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

//    public List<String> getListOfAdditionalLanguages(){
//        //https://api.github.com/repos/tesseract-ocr/tessdata/contents/
//        //returns the list of files in it, first three are not traineddata files, filter by name
//        /**
//         * 0	{ name: ".gitmodules", path: ".gitmodules", sha: "53098f771f720bf80a8e05ac53f6c281da6cf2b5", … }
//         * 1	{ name: "LICENSE", path: "LICENSE", sha: "d645695673349e3947e8e5ae42332d0ac3164cd7", … }
//         * 2	{ name: "README.md", path: "README.md", sha: "cfb57bec333871e24fe1e1805a5b4c4bb66b1d93", … }
//         * 3
//         * name	"afr.traineddata"
//         * path	"afr.traineddata"
//         * sha	"a0b86d86b7d4c6b313e73c79a0fc8c2400f7e292"
//         * size	7851157
//         * url	"https://api.github.com/repos/tesseract-ocr/tessdata/contents/afr.traineddata?ref=main"
//         * html_url	"https://github.com/tesseract-ocr/tessdata/blob/main/afr.traineddata"
//         * git_url	"https://api.github.com/repos/tesseract-ocr/tessdata/git/blobs/a0b86d86b7d4c6b313e73c79a0fc8c2400f7e292"
//         * download_url	"https://raw.githubusercontent.com/tesseract-ocr/tessdata/main/afr.traineddata"
//         * type	"file"
//         * _links	{ self: "https://api.github.com/repos/tesseract-ocr/tessdata/contents/afr.traineddata?ref=main", git: "https://api.github.com/repos/tesseract-ocr/tessdata/git/blobs/a0b86d86b7d4c6b313e73c79a0fc8c2400f7e292", html: "https://github.com/tesseract-ocr/tessdata/blob/main/afr.traineddata" }
//         * 4	{ name: "amh.traineddata", path: "amh.traineddata", sha: "4025db626bae6dcdcdb2cf96b97bb333565efba9", … }
//         * 5	{ name: "ara.traineddata", path: "ara.traineddata", sha: "42e5c4b387e45f0e54213ce6964543dd6fc6aea0", … }
//         * 6	{ name: "asm.traineddata", path: "asm.traineddata", sha: "2d6e50d87e38c8ceb80a69dd157c98be07cdced8", … }
//         * 7	{ name: "aze.traineddata", path: "aze.traineddata", sha: "8ec678bda6c694269e4ee6b3044533e03846dcc4", … }
//         * 8	{ name: "aze_cyrl.traineddata", path: "aze_cyrl.traineddata", sha: "7ede6aeff904ffed6726b0301dc353b65c353b31", … }
//         * 9	{ name: "bel.traineddata", path: "bel.traineddata", sha: "5955af0798f8a8451fb39d0fa06626d6660b8645", … }
//         * 10	{ name: "ben.traineddata", path: "ben.traineddata", sha: "68872d3e92dcf3eca491ba0536628c5b8ebfc1c1", … }
//         * 11	{ name: "bod.traineddata", path: "bod.traineddata", sha: "8b05da61a341d6385c62a9a376d357fb2048c49c", … }
//         * etc
//         */
//
//        //tesseract respects: ISO 639-2 Alpha-3
//        //Lecto respects ISO 639-1
//        //ISO 639 Code Tables reprend les 2. Mais nécessiterait bcp de filtrage, et par ceux qui on -1 et -2 dispo, puis filtrer par ceux disponible et dans tesseract et lecto
//        //Le faire à la volée semble gros travail (et à appliquer à chaque fois qu'on veut ajouter une langue) mais future proof
//        //Le faire une fois et stocker serait encore un peu plus de travail mais ne nécessite pas une réexécution systématique
//
//
//
//        //https://api.lecto.ai/v1/translate/languages
//        //returns supported lecto languages
//        //returns:
//        /**
//         * {
//         *   "languages": [
//         *     {
//         *       "display_name": "German",
//         *       "language_code": "de",
//         *       "support_source": true,
//         *       "support_target": true
//         *     }
//         *   ]
//         * }
//         */
//
//        //todo: demander à chatgpt de faire une requete sql pour ajouter la liste complète des langues communes à tesseract et lecto
//        //todo: lorsque user sélectionne une langue d'origine dont le .traineddata n'est pas présent -> popup "télécharger?"
//        //todo: lorsque bouton traduire clické, recheck pour traineddata et popup pour télécharger
//        //todo: vérif connexion internet (popup si pas internet)
//        //todo: bloquer si veux pas télécharger / pas internet
//        return List.of();
//    }

    public boolean downloadLanguage(String lang){
        try {
            return FileUtils.downloadOCRLanguage(lang);
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors du téléchargement du .traineddata ", e.getCause());
        } catch (URISyntaxException e) {
            throw new RuntimeException("Erreur lors de l'écriture du nouveau fichier .traineddata", e.getCause());
        }
    }

    public boolean isTrainedDataFound(String lang){
        try{
            return FileUtils.isTrainedDataFound(lang);
        } catch (URISyntaxException e) {
            throw new RuntimeException("Erreur lors de l'ouverture du dossier ou fichier", e.getCause());
        }
    }
}
