package tn.esprit.cours.coursservice.exception;

/** Levée quand les données sont incohérentes (ex : heure de fin avant heure de début) -> HTTP 400. */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
