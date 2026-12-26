package spring.stages.rest;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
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
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErreurDTO donneesInvalides(MethodArgumentNotValidException e) {
        List<ErreurChampDTO> erreurs = new ArrayList<>();
        for (FieldError erreur : e.getBindingResult().getFieldErrors()) {
            erreurs.add(new ErreurChampDTO(erreur.getField(), erreur.getDefaultMessage()));
        }
        return new ErreurDTO(400, "Données invalides", erreurs);
    }

    // A body that is not correct JSON, or a parameter that cannot be read (page=abc)
    @ExceptionHandler({ HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            ServletRequestBindingException.class })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErreurDTO demandeIncorrecte() {
        return new ErreurDTO(400, "Demande incorrecte");
    }

    // A service refused: its message is written for the user
    @ExceptionHandler(RegleMetierException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErreurDTO regleMetier(RegleMetierException e) {
        return new ErreurDTO(400, e.getMessage());
    }

    // Same message in every case: nobody can guess which usernames exist
    @ExceptionHandler({ BadCredentialsException.class, DisabledException.class })
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ErreurDTO loginRefuse() {
        return new ErreurDTO(401, "Nom d'utilisateur ou mot de passe incorrect");
    }

    // The first exception comes from @Secured (wrong role), the second from our services
    @ExceptionHandler({ AccessDeniedException.class, AccesInterditException.class })
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ErreurDTO accesInterdit() {
        return new ErreurDTO(403, "Accès interdit");
    }

    @ExceptionHandler(IntrouvableException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErreurDTO introuvable(IntrouvableException e) {
        return new ErreurDTO(404, e.getMessage());
    }

    // Everything else is a real problem: details in the log, a simple message for the user
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErreurDTO erreurInterne(Exception e, HttpServletRequest request) {
        log.error("Erreur interne sur {}", request.getRequestURI(), e);
        return new ErreurDTO(500, "Erreur interne");
    }
}
