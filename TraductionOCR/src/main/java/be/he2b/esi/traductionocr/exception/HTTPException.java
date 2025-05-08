package be.he2b.esi.traductionocr.exception;

/**
 * Custom exception used to encapsulate errors occurring for accessing internet
 * It extends {@link RuntimeException} to avoid requiring explicit declaration
 * in method signatures.
 */
public class HTTPException extends RuntimeException{
    /**
     * Constructs a new {@code RepositoryException} with a descriptive
     * message and root cause.
     *
     * @param message le message décrivant l'erreur
     * @param cause   la cause initiale de l'erreur (peut être {@code null})
     */
    public HTTPException(String message, Throwable cause) {
        super(message, cause);
    }
}

