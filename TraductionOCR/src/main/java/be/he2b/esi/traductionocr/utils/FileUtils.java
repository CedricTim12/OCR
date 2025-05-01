package be.he2b.esi.traductionocr.utils;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class FileUtils {
    private static String imagesFolder = "./external-data/images/";
    private static String translationsFolder = "./external-data/translations/";



    public static boolean isImageFound(String fileName) {
        return new File(imagesFolder + fileName).exists();
    }

    public static void writeTo(String results, String name) throws IOException{
        Path filePath = new File(translationsFolder + name + ".txt").toPath().toAbsolutePath();
        Files.write(filePath, results.getBytes(), StandardOpenOption.CREATE_NEW ,StandardOpenOption.WRITE, StandardOpenOption.APPEND);
    }

    public static String getTraineddataDirectory() throws URISyntaxException {
        return Paths.get(FileUtils.class.getClassLoader().getResource("data").toURI()).toString();
    }

    public static boolean isTrainedDataFound(String lang) throws URISyntaxException{
        return new File(getTraineddataDirectory() + "/" + lang + ".trainedData").exists();
    }

    public static String getTranslation(String name) {
        return Paths.get(translationsFolder + "/" + name).toString();
        //todo: unused?
    }

    public static List<String> getImagesToScan() throws IOException {
        List<String> images = new ArrayList<>();
        File folder = Paths.get(imagesFolder).toFile();;
        if (folder.isDirectory()) {
            File[] files = folder.listFiles();
            if (files != null) {
                for (File file : files) {
                    images.add((file.getName()));
                }
            } else {
                throw new IOException("Could not list files in the images directory.");
            }
        } else {
            throw new IOException("Images folder is not a folder");
        }
        return images;
    }

    public static Path getImage(String file) {
        if (isImageFound(file)) {
            return Paths.get(imagesFolder + file);
        }
        return null;
    }


    public static void setImagesFolder(String imagesFolder) throws FileSystemException {
        if (isFolderFound(imagesFolder))
            FileUtils.imagesFolder = imagesFolder;
        else
            throw new NotDirectoryException("Cannot set image folder to: " + imagesFolder);
    }

    public static void setTranslationsFolder(String translationsFolder) throws NotDirectoryException {
        if (isFolderFound(translationsFolder))
            FileUtils.translationsFolder = translationsFolder;
        else
            throw new NotDirectoryException("Cannot set translations folder to: " + translationsFolder);
   }

    public static String getImagesFolder() {
        return imagesFolder;
    }

    public static String getTranslationsFolder() {
        return translationsFolder;
    }

    public static boolean isFolderFound(String path) {
        return Paths.get(path).toFile().isDirectory();
    }

    public static void downloadOCRLanguage(String lang){
        //todo: appel curl
    }

}
