package be.he2b.esi.traductionocr.model;

import be.he2b.esi.traductionocr.dto.TranslatedFileDto;
import be.he2b.esi.traductionocr.dto.UserDto;
import be.he2b.esi.traductionocr.repository.TraductionRepository;
import be.he2b.esi.traductionocr.utils.FileUtils;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class User {
    private int id;
    private final TraductionRepository traductionRepository;

    public User(TraductionRepository traductionRepository) {
        this.traductionRepository = traductionRepository;
    }

    public List<String> getTranslations(int id) {
        List<String> translations = new ArrayList<>();
        for (TranslatedFileDto translation : traductionRepository.findFilesByUserId(id)) {
            String fullName = translation.name();
            int underscoreIndex = fullName.indexOf('_');
            String displayName = (underscoreIndex != -1)
                    ? fullName.substring(underscoreIndex + 1)
                    : fullName;
            translations.add(displayName);
        }
        return translations;
    }

    public List<String> getImagesToScan() {
        return FileUtils.getImagesToScan();
    }

    public void saveTranslation(String name, String path, int userId){
        TranslatedFileDto translatedFileDto = new TranslatedFileDto(null, userId, userId+"_"+name, path);
        traductionRepository.saveFile(translatedFileDto);
    }


    public void login(String name) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Le nom d'utilisateur ne peut pas être vide ou null.");
        }
        for (UserDto user : traductionRepository.findAllUsers()) {
            if (Objects.equals(user.name(), name)) {
                this.id = user.id();
                return;
            }
        }
        createUser(name);
    }

    public void createUser(String name) {
        UserDto user = new UserDto(0, name);
        int generatedId = traductionRepository.saveUser(user);
        this.id = generatedId;
    }

    public int getId() {
        return id;
    }

    //todo: faire en sorte que quand il enregistre un fichier le nom c'est username_+nomfichier
    // et a l'affichage enlever la première
}
