package spring.stages.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import spring.stages.model.Observation;
import spring.stages.service.IObservationService;
import spring.stages.service.IStageService;

@Controller
@RequestMapping("/enseignant/observations")
@Secured("ROLE_ENSEIGNANT")
public class ObservationController {

    @Autowired
    private IObservationService observationService;

    @Autowired
    private IStageService stageService;

    // The form always fills a new object, never one loaded from the database
    @ModelAttribute("observation")
    public Observation nouvelleObservation() {
        return new Observation();
    }

    // The form can fill only these fields, never the id, the date or the stage
    @InitBinder("observation")
    public void limiterLesChamps(WebDataBinder binder) {
        binder.setAllowedFields("contenu", "recommandation");
    }

    @GetMapping("/form")
    public String form(@RequestParam Long stageId, Model model, Principal principal) {
        return afficherAjout(stageId, model, principal);
    }

    @PostMapping("/save")
    public String save(@RequestParam Long stageId, @Valid @ModelAttribute("observation") Observation observation,
            BindingResult resultat, Model model, Principal principal, RedirectAttributes redirection) {
        if (resultat.hasErrors()) {
            return afficherAjout(stageId, model, principal);
        }
        observationService.ajouter(stageId, observation, principal.getName());
        redirection.addFlashAttribute("message", "Observation ajoutée");
        redirection.addAttribute("id", stageId);
        return "redirect:/enseignant/stages/detail";
    }

    // The service refuses the stage of another teacher
    private String afficherAjout(Long stageId, Model model, Principal principal) {
        model.addAttribute("stage", stageService.trouverPourEnseignant(stageId, principal.getName()));
        return "enseignant/formObservation";
    }
}
