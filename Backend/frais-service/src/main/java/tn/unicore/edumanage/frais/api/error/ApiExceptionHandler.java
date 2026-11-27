package tn.unicore.edumanage.frais.api.error;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tn.unicore.edumanage.frais.service.error.BusinessConflictException;
import tn.unicore.edumanage.frais.service.error.PdfGenerationException;
import tn.unicore.edumanage.frais.service.error.ResourceNotFoundException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> gererValidation(
            MethodArgumentNotValidException exception, HttpServletRequest request) {
        Map<String, String> details = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors()
                .forEach(error -> details.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return reponse(HttpStatus.BAD_REQUEST, "Requete invalide", request.getRequestURI(), details);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> gererContrainte(
            ConstraintViolationException exception, HttpServletRequest request) {
        return reponse(HttpStatus.BAD_REQUEST, exception.getMessage(), request.getRequestURI(), Map.of());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> gererCorpsInvalide(
            HttpMessageNotReadableException exception, HttpServletRequest request) {
        return reponse(HttpStatus.BAD_REQUEST, "Corps de requete illisible ou invalide",
                request.getRequestURI(), Map.of());
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> gererIntrouvable(
            ResourceNotFoundException exception, HttpServletRequest request) {
        return reponse(HttpStatus.NOT_FOUND, exception.getMessage(), request.getRequestURI(), Map.of());
    }

    @ExceptionHandler(BusinessConflictException.class)
    public ResponseEntity<ApiError> gererConflit(
            BusinessConflictException exception, HttpServletRequest request) {
        return reponse(HttpStatus.CONFLICT, exception.getMessage(), request.getRequestURI(), Map.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> gererConflitDonnees(
            DataIntegrityViolationException exception, HttpServletRequest request) {
        return reponse(HttpStatus.CONFLICT, "Une contrainte d'unicite ou d'integrite a ete violee",
                request.getRequestURI(), Map.of());
    }

    @ExceptionHandler(PdfGenerationException.class)
    public ResponseEntity<ApiError> gererGenerationPdf(
            PdfGenerationException exception, HttpServletRequest request) {
        return reponse(HttpStatus.INTERNAL_SERVER_ERROR, "La generation du PDF a echoue",
                request.getRequestURI(), Map.of());
    }

    private ResponseEntity<ApiError> reponse(HttpStatus status, String message, String path,
                                             Map<String, String> validationErrors) {
        var body = new ApiError(Instant.now(), status.value(), status.getReasonPhrase(),
                message, path, validationErrors);
        return ResponseEntity.status(status).body(body);
    }
}
