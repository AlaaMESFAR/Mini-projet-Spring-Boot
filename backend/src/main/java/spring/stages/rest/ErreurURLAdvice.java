package spring.stages.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.servlet.http.HttpServletRequest;
import spring.stages.dto.ErreurDTO;

// Here no controller was found, so basePackages cannot work: we look at the URL instead
@RestControllerAdvice
public class ErreurURLAdvice {

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErreurDTO> adresseInconnue(NoResourceFoundException e, HttpServletRequest request)
            throws Exception {
        return repondre(new ErreurDTO(404, "Adresse introuvable"), e, request);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErreurDTO> mauvaiseMethode(HttpRequestMethodNotSupportedException e,
            HttpServletRequest request) throws Exception {
        return repondre(new ErreurDTO(405, "Méthode non autorisée"), e, request);
    }

    // For a page, the same exception is thrown again: Spring Boot shows its usual error page
    private ResponseEntity<ErreurDTO> repondre(ErreurDTO erreur, Exception e, HttpServletRequest request)
            throws Exception {
        if (!(request.getRequestURI() + "/").startsWith("/api/")) {
            throw e;
        }
        return ErreurRESTAdvice.repondre(erreur);
    }
}
