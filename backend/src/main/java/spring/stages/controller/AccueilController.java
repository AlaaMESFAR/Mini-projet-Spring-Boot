package spring.stages.controller;

import java.security.Principal;

import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccueilController {

    @GetMapping("/accueil")
    public String accueil(Model model, Principal principal) {
        model.addAttribute("username", principal.getName());
        return "accueil";
    }

    @Secured("ROLE_ADMIN")
    @GetMapping("/admin/accueil")
    public String accueilAdmin() {
        return "admin/accueil";
    }

    @Secured("ROLE_ENSEIGNANT")
    @GetMapping("/enseignant/accueil")
    public String accueilEnseignant() {
        return "enseignant/accueil";
    }

    @Secured("ROLE_ETUDIANT")
    @GetMapping("/etudiant/accueil")
    public String accueilEtudiant() {
        return "etudiant/accueil";
    }
}
