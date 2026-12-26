package spring.stages.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import jakarta.servlet.http.HttpServletRequest;
import spring.stages.exception.AccesInterditException;
import spring.stages.exception.IntrouvableException;
import spring.stages.exception.RegleMetierException;

// Error pages of the Thymeleaf controllers only: the REST controllers will be in another package
@ControllerAdvice(basePackages = "spring.stages.controller")
public class ErreurAdvice {

    private static final Logger log = LoggerFactory.getLogger(ErreurAdvice.class);

    @Autowired
    private MenuAdvice menuAdvice;

    // A parameter that cannot be read (page=abc), a missing one, or a refused rule
    @ExceptionHandler({ MethodArgumentTypeMismatchException.class, ServletRequestBindingException.class,
            RegleMetierException.class })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String demandeIncorrecte(Model model, HttpServletRequest request) {
        return afficher("error/400", model, request);
    }

    // The first exception comes from @Secured (wrong role), the second from our services
    @ExceptionHandler({ AccessDeniedException.class, AccesInterditException.class })
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String accesInterdit(Model model, HttpServletRequest request) {
        return afficher("error/403", model, request);
    }

    @ExceptionHandler(IntrouvableException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String introuvable(Model model, HttpServletRequest request) {
        return afficher("error/404", model, request);
    }

    // Everything else is a real problem: details in the log, a simple page for the user
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String erreurInterne(Exception e, Model model, HttpServletRequest request) {
        log.error("Erreur interne sur {}", request.getRequestURI(), e);
        return afficher("error/500", model, request);
    }

    // MenuAdvice is not called after an error, so the menu needs the role here
    private String afficher(String page, Model model, HttpServletRequest request) {
        model.addAttribute("role", menuAdvice.ajouterRole(request));
        return page;
    }
}
