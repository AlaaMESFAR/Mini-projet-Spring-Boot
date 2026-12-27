package spring.stages.rest;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import jakarta.servlet.http.HttpServletRequest;
import spring.stages.dto.ErreurChampDTO;
import spring.stages.dto.ErreurDTO;
import spring.stages.exception.AccesInterditException;
import spring.stages.exception.IntrouvableException;
import spring.stages.exception.RegleMetierException;

// Errors of the REST controllers only, always in JSON
@RestControllerAdvice(basePackages = "spring.stages.rest")
public class ErreurRESTAdvice {

    private static final Logger log = LoggerFactory.getLogger(ErreurRESTAdvice.class);

    // @Valid refused the DTO: one line for each wrong field
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurDTO> donneesInvalides(MethodArgumentNotValidException e) {
        List<ErreurChampDTO> erreurs = new ArrayList<>();
        for (FieldError erreur : e.getBindingResult().getFieldErrors()) {
            erreurs.add(new ErreurChampDTO(erreur.getField(), erreur.getDefaultMessage()));
        }
        return repondre(new ErreurDTO(400, "Données invalides", erreurs));
    }

    // A body that is not correct JSON, or a parameter that cannot be read (page=abc)
    @ExceptionHandler({ HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            ServletRequestBindingException.class })
    public ResponseEntity<ErreurDTO> demandeIncorrecte() {
        return repondre(new ErreurDTO(400, "Demande incorrecte"));
    }

    // The body is not declared as JSON (text/plain, HTML form...)
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErreurDTO> formatRefuse() {
        return repondre(new ErreurDTO(415, "Les données doivent être envoyées en JSON"));
    }

    // The client does not accept JSON, the only format of this API
    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<ErreurDTO> reponseNonAcceptee() {
        return repondre(new ErreurDTO(406, "Cette API répond seulement en JSON"));
    }

    // A service refused: its message is written for the user
    @ExceptionHandler(RegleMetierException.class)
    public ResponseEntity<ErreurDTO> regleMetier(RegleMetierException e) {
        return repondre(new ErreurDTO(400, e.getMessage()));
    }

    // Same message in every case: nobody can guess which usernames exist
    @ExceptionHandler({ BadCredentialsException.class, DisabledException.class })
    public ResponseEntity<ErreurDTO> loginRefuse() {
        return repondre(new ErreurDTO(401, "Nom d'utilisateur ou mot de passe incorrect"));
    }

    // The first exception comes from @Secured (wrong role), the second from our services
    @ExceptionHandler({ AccessDeniedException.class, AccesInterditException.class })
    public ResponseEntity<ErreurDTO> accesInterdit() {
        return repondre(new ErreurDTO(403, "Accès interdit"));
    }

    @ExceptionHandler(IntrouvableException.class)
    public ResponseEntity<ErreurDTO> introuvable(IntrouvableException e) {
        return repondre(new ErreurDTO(404, e.getMessage()));
    }

    // Everything else is a real problem: details in the log, a simple message for the user
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErreurDTO> erreurInterne(Exception e, HttpServletRequest request) {
        log.error("Erreur interne sur {}", request.getRequestURI(), e);
        return repondre(new ErreurDTO(500, "Erreur interne"));
    }

    // JSON is imposed: without it, Spring could follow the "Accept: text/html" of a browser
    static ResponseEntity<ErreurDTO> repondre(ErreurDTO erreur) {
        return ResponseEntity.status(erreur.getStatus()).contentType(MediaType.APPLICATION_JSON).body(erreur);
    }
}
