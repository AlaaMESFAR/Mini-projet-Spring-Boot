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
import spring.stages.model.Reunion;
import spring.stages.service.IReunionService;
import spring.stages.service.IStageService;

@Controller
@RequestMapping("/enseignant/reunions")
@Secured("ROLE_ENSEIGNANT")
public class ReunionController {

    @Autowired
    private IReunionService reunionService;

    @Autowired
    private IStageService stageService;

    // The form always fills a new object, never one loaded from the database
    @ModelAttribute("reunion")
    public Reunion nouvelleReunion() {
        return new Reunion();
    }

    // The form can fill only these fields, never the id or the stage
    @InitBinder("reunion")
    public void limiterLesChamps(WebDataBinder binder) {
        binder.setAllowedFields("date", "sujet", "compteRendu");
    }

    @GetMapping("/form")
    public String form(@RequestParam Long stageId, Model model, Principal principal) {
        return afficherAjout(stageId, model, principal);
    }

    @PostMapping("/save")
    public String save(@RequestParam Long stageId, @Valid @ModelAttribute("reunion") Reunion reunion,
            BindingResult resultat, Model model, Principal principal, RedirectAttributes redirection) {
        if (resultat.hasErrors()) {
            return afficherAjout(stageId, model, principal);
        }
        reunionService.ajouter(stageId, reunion, principal.getName());
        redirection.addFlashAttribute("message", "Réunion ajoutée");
        return retourAuStage(stageId, redirection);
    }

    @GetMapping("/edit")
    public String edit(@RequestParam Long id, Model model, Principal principal) {
        Reunion reunion = reunionService.trouver(id, principal.getName());
        model.addAttribute("reunion", reunion);
        return afficherEdition(reunion, model);
    }

    @PostMapping("/update")
    public String update(@RequestParam Long id, @Valid @ModelAttribute("reunion") Reunion reunion,
            BindingResult resultat, Model model, Principal principal, RedirectAttributes redirection) {
        if (resultat.hasErrors()) {
            return afficherEdition(reunionService.trouver(id, principal.getName()), model);
        }
        Reunion modifiee = reunionService.modifier(id, reunion, principal.getName());
        redirection.addFlashAttribute("message", "Réunion modifiée");
        return retourAuStage(modifiee.getStage().getId(), redirection);
    }

    @PostMapping("/delete")
    public String delete(@RequestParam Long id, @RequestParam Long stageId, Principal principal,
            RedirectAttributes redirection) {
        reunionService.supprimer(id, principal.getName());
        redirection.addFlashAttribute("message", "Réunion supprimée");
        return retourAuStage(stageId, redirection);
    }

    // The service refuses the stage of another teacher
    private String afficherAjout(Long stageId, Model model, Principal principal) {
        model.addAttribute("stage", stageService.trouverPourEnseignant(stageId, principal.getName()));
        return "enseignant/formReunion";
    }

    private String afficherEdition(Reunion enregistree, Model model) {
        model.addAttribute("id", enregistree.getId());
        model.addAttribute("stage", enregistree.getStage());
        return "enseignant/editReunion";
    }

    private String retourAuStage(Long stageId, RedirectAttributes redirection) {
        redirection.addAttribute("id", stageId);
        return "redirect:/enseignant/stages/detail";
    }
}
