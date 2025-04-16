package be.he2b.esi.traductionocr.utils;

import be.he2b.esi.traductionocr.model.OCRScanner;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class FileUtils {
    static String imagesFolder = "./external-data/images/";
    static String translationsFolder = "./external-data/translations";


    public static boolean isFileFound(String fileName) {
        return new File(fileName).exists();
    }

    public static void writeTo(String results, Path filePath) {
        try {
            Files.write(filePath, results.getBytes(), StandardOpenOption.WRITE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static String getTraineddataDirectory() {
        try {
            return Paths.get(OCRScanner.class.getClassLoader().getResource("data").toURI()).toString();
        } catch (Exception e) {
            throw new IllegalArgumentException("Le dossier 'data' est introuvable dans le classpath.");
        }
    }

    public static String getTranslation(String name) {
        return Paths.get(translationsFolder + "/" + name).toString();
    }

    public static List<String> getImagesToScan() {
        List<String> images = new ArrayList<>();
        for (Path img : Paths.get(imagesFolder)) {
            images.add(img.getFileName().toString());
        }
        return images;
    }

    public static Path getImage(String file) {
        if (isFileFound(file)) {
            return Paths.get(file);
        }
        return null;
    }

}
