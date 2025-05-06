package be.he2b.esi.traductionocr.repository;

/**
 * Exception personnalisée utilisée pour encapsuler les erreurs survenant
 * dans la couche de persistance (DAO/repository).
 * <p>
 * Elle étend {@link RuntimeException} afin de ne pas nécessiter de déclaration explicite
 * dans la signature des méthodes.
 */
public class RepositoryException extends RuntimeException {

    /**
     * Construit une nouvelle exception {@code RepositoryException} avec un message
     * explicite et une cause initiale.
     *
     * @param message le message décrivant l'erreur
     * @param cause   la cause initiale de l'erreur (peut être {@code null})
     */
    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
    public RepositoryException(String message) {
        super(message);
    }
}
