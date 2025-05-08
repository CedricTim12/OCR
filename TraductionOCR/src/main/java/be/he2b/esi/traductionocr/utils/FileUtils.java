package be.he2b.esi.traductionocr.utils;

import okhttp3.*;

import java.io.*;
import java.net.URISyntaxException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/**
 * File operation utilitary. Read, write, delete files and manages folders
 */
public class FileUtils {
    private static String imagesFolder = "./external-data/images/";
    private static String translationsFolder = "./external-data/translations/";
    private static final String BASE_URL = "https://raw.githubusercontent.com/tesseract-ocr/tessdata/main/";

    private FileUtils(){
        throw new IllegalStateException("Utility class");
    }

    /**
     * Checks if the file exists in the image folder
     * @param fileName String. The name of the file
     * @return true if file exists
     */
    public static boolean isImageFound(String fileName) {
        return new File(imagesFolder + fileName).exists();
    }

    /**
     * Writes translation content in specified file
     * @param results the translation to write
     * @param name the file name (no extension)
     */
    public static void writeTo(String results, String name) throws IOException{
        if(!isFolderFound(translationsFolder)){
            createFolder(Path.of(translationsFolder));
        }
        Path filePath = new File(translationsFolder + name + ".txt").toPath().toAbsolutePath();
        Files.write(filePath, results.getBytes(), StandardOpenOption.CREATE,StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
    }

    /**
     * Returns the path of the folder containing all .traineddata files
     * @return String. The path
     */
    public static String getTraineddataDirectory() throws URISyntaxException {
        return Paths.get(FileUtils.class.getClassLoader().getResource("data").toURI()).toString();
    }

    /**
     *
     * @param lang String the name of the trained data language, respecting ISO 639-2 format
     * @return true if the file was found
     */
    public static boolean isTrainedDataFound(String lang) throws URISyntaxException{
        return new File(getTraineddataDirectory() + "/" + lang + ".trainedData").exists();
    }

    /**
     * Deletes a translation
     * @param fileName the file to delete
     */
    public static void deleteFile(String fileName) throws IOException {
        Path filePath = new File(translationsFolder + fileName).toPath().toAbsolutePath();
        Files.deleteIfExists(filePath);
    }

    /**
     * Returns the content of a translated file
     * @param fileName String. the name of the file (no extensions)
     * @return String The content of the file
     */
    public static String readTranslationFile(String fileName) throws IOException{
        Path path = Paths.get("external-data", "translations", fileName + ".txt");
        return Files.readString(path);
    }

    /**
     * Returns the list of available images to scan
     * @return List<String>
     */
    public static List<String> getImagesToScan() throws IOException {
        List<String> images = new ArrayList<>();
        File folder = Paths.get(imagesFolder).toFile();
        if (folder.isDirectory()) {
            File[] files = folder.listFiles();
            if (files != null) {
                for (File file : files) {
                    images.add((file.getName()));
                }
            } else {
                throw new IOException("Impossible de lister les images dans le dossier");
            }
        } else {
            throw new IOException("Le dossier image n'est pas un dossier");
        }
        return images;
    }

    /**
     * Return the path of an image
     * @param file String. The name of the image
     * @return Path
     */
    public static Path getImage(String file) {
        if (isImageFound(file)) {
            return Paths.get(imagesFolder + file);
        }
        return null;
    }

    /**
     * Sets the image folder to given one
     * @param imagesFolder String. The path to new image folder.
     */
    public static void setImagesFolder(String imagesFolder) throws NotDirectoryException {
        if (isFolderFound(imagesFolder))
            FileUtils.imagesFolder = imagesFolder;
        else
            throw new NotDirectoryException("Impossible de changer le dossier images. " + imagesFolder);
    }

    /**
     * Sets the translation folder
     * @param translationsFolder String The path of the folder
     */
    public static void setTranslationsFolder(String translationsFolder) throws NotDirectoryException {
        if (isFolderFound(translationsFolder))
            FileUtils.translationsFolder = translationsFolder;
        else
            throw new NotDirectoryException("Impossible de changer le dossier de traduction. " + translationsFolder);
    }


    /**
     * Returns the path of the image folder
     * @return String
     */
    public static String getImagesFolder() {
        return imagesFolder;
    }

    /**
     * Returns the path of the image folder
     * @return String
     */
    public static String getTranslationsFolder() {
        return translationsFolder;
    }

    /**
     * Checks if a folder exists
     *
     * @param path String
     * @return true if the folder exists
     */
    public static boolean isFolderFound(String path) {
        return Paths.get(path).toFile().isDirectory();
    }

    /**
     * Downloads the trained data associated to given language
     * @param lang String. Can be found under ocrName in the LanguageDto
     * @throws IOException thrown by OkHttpClient.newCall(), InputStream.readAllBytes(), and FileOutputStream.write()
     * @throws URISyntaxException thrown by FileUtils.getTraineddataDirectory()
     */
    public static void downloadOCRLanguage(String lang) throws IOException, URISyntaxException {
        // Example download url: https://raw.githubusercontent.com/tesseract-ocr/tessdata/main/afr.traineddata
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder()
                .url(BASE_URL + lang + ".traineddata")
                .build();
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response);
            }
            File trainedData = new File( FileUtils.getTraineddataDirectory() + "/"+  lang + ".traineddata");
            try (InputStream in = response.body().byteStream();
                FileOutputStream out = new FileOutputStream(trainedData)) {
                byte[] buffer = in.readAllBytes();
                out.write(buffer);
            }
        }
    }

    public static List<String> getTranslationsFolderContent() throws IOException {
        if(!isFolderFound(imagesFolder)){
            createFolder(Path.of(imagesFolder));
        }
        List<String> translations = new ArrayList<>();
        File folder = Paths.get(translationsFolder).toFile();
        if (folder.isDirectory()) {
            File[] files = folder.listFiles();
            if (files != null) {
                for (File file : files) {
                    translations.add(file.getName());
                }
            }
        }
        return translations;
    }

    public static void createFolder(Path path) throws IOException{
        Files.createDirectory(path);
    }


}

