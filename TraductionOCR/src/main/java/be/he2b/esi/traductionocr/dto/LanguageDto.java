package be.he2b.esi.traductionocr.dto;

/**
 * Représente une langue utilisée pour l'OCR et/ou la traduction.
 *
 * @param id        l'identifiant unique de la langue
 * @param name      le nom lisible de la langue (ex: "Anglais")
 * @param ocrName   le nom utilisé par le moteur OCR (ex: "eng")
 * @param lectoName le nom utilisé par l'API de traduction Lecto (ex: "en")
 */
public record LanguageDto(int id, String name, String ocrName, String lectoName) {
}
