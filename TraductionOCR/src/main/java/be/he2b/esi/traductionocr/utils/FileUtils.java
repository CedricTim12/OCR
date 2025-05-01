package be.he2b.esi.traductionocr.utils;

import be.he2b.esi.traductionocr.dto.LanguageDto;
import be.he2b.esi.traductionocr.model.OCRScanner;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class FileUtils {
    static String imagesFolder = "./external-data/images/";
    static String translationsFolder = "./external-data/translations/";


    public static boolean isFileFound(String fileName) {
        return new File(imagesFolder + fileName).exists();
    }

    public static void writeTo(String results, String name) {
        Path filePath = new File(translationsFolder + name+".txt").toPath().toAbsolutePath();
        try {
            Files.write(filePath, results.getBytes(), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (FileAlreadyExistsException e) {
            throw new RuntimeException("Un fichier avec ce nom existe déjà : " + name, e);
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de l'écriture du fichier : " + name, e);
        }
    }

    public static void deleteFile(String fileName) {
        Path filePath = new File(translationsFolder + fileName).toPath().toAbsolutePath();
        try {
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de l'écriture du fichier : " , e);
        }
    }

    public static String getTraineddataDirectory() {
        try {
            return Paths.get(FileUtils.class.getClassLoader().getResource("data").toURI()).toString();
        } catch (Exception e) {
            throw new IllegalArgumentException("Le dossier 'data' est introuvable dans le classpath.");
        }
    }

    public static String getTranslation(String name) {
        return Paths.get(translationsFolder + "/" + name).toString();
    }

    public static List<String> getImagesToScan() {
        List<String> images = new ArrayList<>();
        File folder = Paths.get(imagesFolder).toFile();
//        try {
//            folder = Paths.get(imagesFolder).toFile();
//        }catch (InvalidPathException e){
//            //todo
//            System.out.println("Images folder not found");
//            return null;
//        }
        if (folder.isDirectory()) {
            File[] files = folder.listFiles();
            if (files != null) {
                for (File file : files) {
                    images.add((file.getName()));
                }
            } else {
                //todo
                System.out.println("Could not list files in the directory.");
            }
        } else {
            //todo
            System.out.println("The folder is either null or not a directory.");
        }
        return images;
    }

    public static Path getImage(String file) {
        if (isFileFound(file)) {
            return Paths.get(imagesFolder + file);
        }
        return null;
    }


    public static void setImagesFolder(String imagesFolder) {
        //todo: checks?
        FileUtils.imagesFolder = imagesFolder;
    }

    public static void setTranslationsFolder(String translationsFolder) {
        //todo: checks
        FileUtils.translationsFolder = translationsFolder;
    }
    public static List<String> getLanguageNames(List<LanguageDto> languages) {
        List<String> languageNames = new ArrayList<>();
        for (LanguageDto language : languages) {
            languageNames.add(language.name());
        }
        return languageNames;
    }

    public static String getImagesFolder() {
        return imagesFolder;
    }

    public static String getTranslationsFolder() {
        return translationsFolder;
    }

    public static boolean isFolderFound(String path) {
        //todo: check if found and error management
        //todo: if not found, create or throw error?
        return true;
    }

    public static String readTranslationFile(String fileName) {
        Path path = Paths.get("external-data", "translations", fileName + ".txt");
        try {
            return Files.readString(path);
        } catch (IOException e) {
            throw new RuntimeException("Erreur de lecture du fichier traduit : " + path, e);
        }
    }


}
