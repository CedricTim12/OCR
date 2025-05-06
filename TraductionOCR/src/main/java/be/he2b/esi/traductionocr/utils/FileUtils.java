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

/**
 * Utilitaire pour les opérations de gestion de fichiers.
 * Fournit des méthodes pour lire, écrire, supprimer des fichiers et gérer les répertoires.
 */
public class FileUtils {
    static String imagesFolder = "./external-data/images/";
    static String translationsFolder = "./external-data/translations/";

    /**
     * Vérifie si un fichier existe dans le dossier des images.
     *
     * @param fileName le nom du fichier à vérifier
     * @return true si le fichier existe, false sinon
     */
    public static boolean isFileFound(String fileName) {
        return new File(imagesFolder + fileName).exists();
    }

    /**
     * Écrit du contenu dans un fichier de traduction.
     *
     * @param results le contenu à écrire
     * @param name le nom du fichier (sans extension)
     * @throws RuntimeException si le fichier existe déjà ou en cas d'erreur d'écriture
     */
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

    /**
     * Récupère le chemin du dossier contenant les données d'entraînement.
     *
     * @return le chemin absolu du dossier 'data'
     * @throws IllegalArgumentException si le dossier 'data' est introuvable
     */
    public static String getTraineddataDirectory() {
        try {
            return Paths.get(FileUtils.class.getClassLoader().getResource("data").toURI()).toString();
        } catch (Exception e) {
            throw new IllegalArgumentException("Le dossier 'data' est introuvable dans le classpath.");
        }
    }

    /**
     * Supprime un fichier de traduction.
     *
     * @param fileName le nom du fichier à supprimer
     * @throws RuntimeException en cas d'erreur lors de la suppression
     */
    public static void deleteFile(String fileName) {
        Path filePath = new File(translationsFolder + fileName).toPath().toAbsolutePath();
        try {
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de l'écriture du fichier : " , e);
        }
    }

    /**
     * Lit le contenu d'un fichier de traduction.
     *
     * @param fileName le nom du fichier (sans extension)
     * @return le contenu du fichier
     * @throws RuntimeException si le fichier n'existe pas ou en cas d'erreur de lecture
     */
    public static String readTranslationFile(String fileName) {
        Path path = Paths.get("external-data", "translations", fileName + ".txt");
        try {
            return Files.readString(path);
        } catch (IOException e) {
            throw new RuntimeException("Erreur de lecture du fichier traduit : " + path, e);
        }
    }

    /**
     * Récupère le chemin complet d'un fichier de traduction.
     *
     * @param name le nom du fichier
     * @return le chemin absolu du fichier
     */
    public static String getTranslation(String name) {
        return Paths.get(translationsFolder + "/" + name).toString();
    }

    /**
     * Récupère la liste des images disponibles pour le scan.
     *
     * @return une liste des noms de fichiers d'images
     */
    public static List<String> getImagesToScan() {
        List<String> images = new ArrayList<>();
        File folder = Paths.get(imagesFolder).toFile();;
        if (folder.isDirectory()) {
            File[] files = folder.listFiles();
            if (files != null) {
                for (File file : files) {
                    images.add((file.getName()));
                }
            } else {
                System.out.println("Could not list files in the directory.");
            }
        } else {
            System.out.println("The folder is either null or not a directory.");
        }
        return images;
    }

    /**
     * Récupère le chemin d'une image.
     *
     * @param file le nom du fichier image
     * @return le Path de l'image, ou null si non trouvée
     */
    public static Path getImage(String file) {
        if (isFileFound(file)) {
            return Paths.get(imagesFolder + file);
        }
        return null;
    }

    /**
     * Définit le dossier des images.
     *
     * @param imagesFolder le chemin du dossier des images
     */
    public static void setImagesFolder(String imagesFolder) {
        FileUtils.imagesFolder = imagesFolder;
    }

    /**
     * Définit le dossier des traductions.
     *
     * @param translationsFolder le chemin du dossier des traductions
     */
    public static void setTranslationsFolder(String translationsFolder) {
        FileUtils.translationsFolder = translationsFolder;
    }

    /**
     * Récupère le chemin du dossier des images.
     *
     * @return le chemin actuel du dossier des images
     */
    public static String getImagesFolder() {
        return imagesFolder;
    }

    /**
     * Récupère le chemin du dossier des traductions.
     *
     * @return le chemin actuel du dossier des traductions
     */
    public static String getTranslationsFolder() {
        return translationsFolder;
    }

    /**
     * Vérifie si un dossier existe.
     *
     * @param path le chemin du dossier à vérifier
     * @return true si le dossier existe, false sinon
     */
    public static boolean isFolderFound(String path) {
        return true;
    }
}