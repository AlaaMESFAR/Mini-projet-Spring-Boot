package spring.stages.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import spring.stages.exception.IntrouvableException;
import spring.stages.model.Livrable;
import spring.stages.service.ILivrableService;
import spring.stages.service.IStageService;

@Controller
@RequestMapping("/etudiant/livrables")
@Secured("ROLE_ETUDIANT")
public class LivrableController {

    @Autowired
    private ILivrableService livrableService;

    @Autowired
    private IStageService stageService;

    // The form always fills a new object, never one loaded from the database
    @ModelAttribute("livrable")
    public Livrable nouveauLivrable() {
        return new Livrable();
    }

    // The form can fill only these fields, never the id, the date or the stage
    @InitBinder("livrable")
    public void limiterLesChamps(WebDataBinder binder) {
        binder.setAllowedFields("titre", "description", "lien");
    }

    @GetMapping("/form")
    public String form(Principal principal) {
        // Refused here if the student has no stage
        stageService.trouverPourEtudiant(principal.getName());
        return "etudiant/formLivrable";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("livrable") Livrable livrable, BindingResult resultat,
            Principal principal, RedirectAttributes redirection) {
        if (resultat.hasErrors()) {
            return "etudiant/formLivrable";
        }
        livrableService.ajouter(livrable, principal.getName());
        redirection.addFlashAttribute("message", "Livrable déposé");
        return "redirect:/etudiant/stage";
    }

    // Without a stage, the student goes back to the page that says so
    @ExceptionHandler(IntrouvableException.class)
    public String sansStage() {
        return "redirect:/etudiant/stage";
    }
}
