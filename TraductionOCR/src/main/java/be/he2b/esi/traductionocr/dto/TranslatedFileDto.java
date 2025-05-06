package be.he2b.esi.traductionocr.dto;

/**
 * Représente un fichier traduit appartenant à un utilisateur.
 *
 * @param id            l'identifiant unique du fichier
 * @param user          l'identifiant de l'utilisateur propriétaire
 * @param name          le nom du fichier
 * @param originalImage le contenu ou chemin de l'image originale à traduire
 */
public record TranslatedFileDto(Integer id, Integer user, String name, String originalImage) {
}
