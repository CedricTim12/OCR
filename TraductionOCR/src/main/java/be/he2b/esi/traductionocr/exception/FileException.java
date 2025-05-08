package be.he2b.esi.traductionocr.exception;

/**
 * Exception personnalisée utilisée pour encapsuler les erreurs de fichiers
 * Elle étend {@link RuntimeException} afin de ne pas nécessiter de déclaration explicite
 * dans la signature des méthodes.
 */
public class FileException extends RuntimeException {

    /**
     * Construit une nouvelle exception {@code FileException} avec un message
     * explicite et une cause initiale.
     *
     * @param message le message décrivant l'erreur
     * @param cause   la cause initiale de l'erreur (peut être {@code null})
     */
    public FileException(String message, Throwable cause) {
        super(message, cause);
    }
    public FileException(String message) {
        super(message);
    }
}
