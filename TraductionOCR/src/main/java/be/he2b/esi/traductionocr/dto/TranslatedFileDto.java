package be.he2b.esi.traductionocr.dto;

/**
 * Represents a translated file belonging to a user.
 *
 * @param id            the unique identifier of the file
 * @param user          the identifier of the owner user
 * @param name          the name of the file
 * @param originalImage the content or path of the original image to translate
 */
public record TranslatedFileDto(Integer id, Integer user, String name, String originalImage) {
}