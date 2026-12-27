package spring.stages.rest;

import java.security.Principal;

import org.springframework.security.access.annotation.Secured;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// Exists only in the tests: simple endpoints to check the token, the role and the model
@RestController
public class ProtegeRESTController {

    @Secured("ROLE_ENSEIGNANT")
    @GetMapping("/api/test/enseignant")
    public String nom(Principal principal) {
        return principal.getName();
    }

    // The names MenuAdvice and the other advices added to the model
    @GetMapping("/api/test/model")
    public String attributs(Model model) {
        return model.asMap().keySet().toString();
    }
}
