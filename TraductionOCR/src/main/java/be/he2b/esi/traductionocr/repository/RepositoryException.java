package be.he2b.esi.traductionocr.repository;

/**
 * Custom exception used to encapsulate errors occurring
 * in the persistence layer (DAO/repository).
 * <p>
 * It extends {@link RuntimeException} to avoid requiring explicit declaration
 * in method signatures.
 */
public class RepositoryException extends RuntimeException {

    /**
     * Constructs a new {@code RepositoryException} with a descriptive
     * message and root cause.
     *
     * @param message the error description message
     * @param cause   the root cause of the error (may be {@code null})
     */
    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }

    public RepositoryException(String message) {
        super(message);
    }
}
