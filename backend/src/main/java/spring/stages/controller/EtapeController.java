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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import spring.stages.exception.RegleMetierException;
import spring.stages.model.Etape;
import spring.stages.service.IEtapeService;

@Controller
public class EtapeController {

    @Autowired
    private IEtapeService etapeService;

    // The form always fills a new object, never one loaded from the database
    @ModelAttribute("etape")
    public Etape nouvelleEtape() {
        return new Etape();
    }

    // The form can fill only these fields, never the id, the stage or the validation
    @InitBinder("etape")
    public void limiterLesChamps(WebDataBinder binder) {
        binder.setAllowedFields("pourcentage", "commentaire");
    }

    @Secured("ROLE_ETUDIANT")
    @GetMapping("/etudiant/etapes/edit")
    public String edit(@RequestParam Long id, Model model, Principal principal, RedirectAttributes redirection) {
        try {
            Etape etape = etapeService.trouverModifiable(id, principal.getName());
            model.addAttribute("etape", etape);
            return afficherEdition(etape, model);
        } catch (RegleMetierException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/etudiant/stage";
        }
    }

    @Secured("ROLE_ETUDIANT")
    @PostMapping("/etudiant/etapes/update")
    public String update(@RequestParam Long id, @Valid @ModelAttribute("etape") Etape etape,
            BindingResult resultat, Model model, Principal principal, RedirectAttributes redirection) {
        String username = principal.getName();
        try {
            if (resultat.hasErrors()) {
                return afficherEdition(etapeService.trouverModifiable(id, username), model);
            }
            etapeService.declarerAvancement(id, etape.getPourcentage(), etape.getCommentaire(), username);
            redirection.addFlashAttribute("message", "Avancement enregistré");
        } catch (RegleMetierException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/etudiant/stage";
    }

    // stageId only chooses the page shown next: that page checks the teacher again
    @Secured("ROLE_ENSEIGNANT")
    @PostMapping("/enseignant/etapes/valider")
    public String valider(@RequestParam Long id, @RequestParam Long stageId, Principal principal,
            RedirectAttributes redirection) {
        try {
            etapeService.valider(id, principal.getName());
            redirection.addFlashAttribute("message", "Étape validée");
        } catch (RegleMetierException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        redirection.addAttribute("id", stageId);
        return "redirect:/enseignant/stages/detail";
    }

    // The id and the name come from the saved step, never from the form
    private String afficherEdition(Etape enregistree, Model model) {
        model.addAttribute("id", enregistree.getId());
        model.addAttribute("libelle", enregistree.getLibelle());
        return "etudiant/editEtape";
    }
}
