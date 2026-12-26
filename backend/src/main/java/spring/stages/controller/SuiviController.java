package spring.stages.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import spring.stages.exception.IntrouvableException;
import spring.stages.service.IEtapeService;
import spring.stages.service.IEtudiantService;
import spring.stages.service.ILivrableService;
import spring.stages.service.IObservationService;
import spring.stages.service.IReunionService;
import spring.stages.service.IStageService;

// The pages that show a stage to its teacher and to its student
@Controller
public class SuiviController {

    @Autowired
    private IEtudiantService etudiantService;

    @Autowired
    private IStageService stageService;

    @Autowired
    private IEtapeService etapeService;

    @Autowired
    private ILivrableService livrableService;

    @Autowired
    private IReunionService reunionService;

    @Autowired
    private IObservationService observationService;

    @Secured("ROLE_ENSEIGNANT")
    @GetMapping("/enseignant/etudiants/index")
    public String mesEtudiants(Model model, Principal principal) {
        model.addAttribute("etudiants", etudiantService.listerPourEnseignant(principal.getName()));
        return "enseignant/etudiants";
    }

    @Secured("ROLE_ENSEIGNANT")
    @GetMapping("/enseignant/stages/detail")
    public String stageDunEtudiant(@RequestParam Long id, Model model, Principal principal) {
        String username = principal.getName();
        model.addAttribute("stage", stageService.trouverPourEnseignant(id, username));
        model.addAttribute("etapes", etapeService.listerPourEnseignant(id, username));
        model.addAttribute("livrables", livrableService.listerPourEnseignant(id, username));
        model.addAttribute("reunions", reunionService.listerPourEnseignant(id, username));
        model.addAttribute("observations", observationService.listerPourEnseignant(id, username));
        return "enseignant/stage";
    }

    @Secured("ROLE_ETUDIANT")
    @GetMapping("/etudiant/stage")
    public String monStage(Model model, Principal principal) {
        String username = principal.getName();
        try {
            model.addAttribute("stage", stageService.trouverPourEtudiant(username));
        } catch (IntrouvableException e) {
            model.addAttribute("sansStage", e.getMessage());
            return "etudiant/sansStage";
        }
        model.addAttribute("etapes", etapeService.listerPourEtudiant(username));
        model.addAttribute("livrables", livrableService.listerPourEtudiant(username));
        model.addAttribute("observations", observationService.listerPourEtudiant(username));
        return "etudiant/stage";
    }
}
