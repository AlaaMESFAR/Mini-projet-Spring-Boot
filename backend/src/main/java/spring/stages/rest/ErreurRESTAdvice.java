package spring.stages.rest;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import spring.stages.dto.ErreurDTO;

// Errors of the REST controllers only, always in JSON
@RestControllerAdvice(basePackages = "spring.stages.rest")
public class ErreurRESTAdvice {

    // Same message in every case: nobody can guess which usernames exist
    @ExceptionHandler({ BadCredentialsException.class, DisabledException.class })
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ErreurDTO loginRefuse() {
        return new ErreurDTO(401, "Nom d'utilisateur ou mot de passe incorrect");
    }

    // An empty field, or a body that is not JSON
    @ExceptionHandler({ MethodArgumentNotValidException.class, HttpMessageNotReadableException.class })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErreurDTO demandeIncorrecte() {
        return new ErreurDTO(400, "Demande incorrecte");
    }
}
