package be.he2b.esi.traductionocr.dto;

/**
 * Represents a language used for OCR and/or translation.
 *
 * @param id        the unique identifier of the language
 * @param name      the human-readable name of the language (e.g., "English")
 * @param ocrName   the name used by the OCR engine (e.g., "eng")
 * @param lectoName the name used by the Lecto translation API (e.g., "en")
 */
public record LanguageDto(int id, String name, String ocrName, String lectoName) {
}