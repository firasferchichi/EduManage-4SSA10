package tn.esprit.cours.coursservice.exception;

/** Levée en cas de doublon ou de changement de statut interdit -> HTTP 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
