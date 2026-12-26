package spring.stages.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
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
import spring.stages.exception.RegleMetierException;
import spring.stages.model.Stage;
import spring.stages.service.IEntrepriseService;
import spring.stages.service.IEtudiantService;
import spring.stages.service.IStageService;

@Controller
@RequestMapping("/admin/stages")
@Secured("ROLE_ADMIN")
public class StageController {

    @Autowired
    private IStageService stageService;

    @Autowired
    private IEtudiantService etudiantService;

    @Autowired
    private IEntrepriseService entrepriseService;

    // The form always fills a new object, never one loaded from the database
    @ModelAttribute("stage")
    public Stage nouveauStage() {
        return new Stage();
    }

    // The form can fill only these fields, never the id or the student
    @InitBinder("stage")
    public void limiterLesChamps(WebDataBinder binder) {
        binder.setAllowedFields("sujet", "dateDebut", "dateFin");
    }

    @GetMapping("/index")
    public String index(Model model, @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "") String motCle) {
        Page<Stage> resultat = stageService.chercher(motCle, page);
        model.addAttribute("pageStages", resultat);
        model.addAttribute("pageCourante", resultat.getNumber());
        model.addAttribute("motCle", motCle);
        return "admin/stages";
    }

    @GetMapping("/form")
    public String form(Model model) {
        return afficherAjout(null, null, model);
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("stage") Stage stage, BindingResult resultat,
            @RequestParam(required = false) Long etudiantId, @RequestParam(required = false) Long entrepriseId,
            Model model, RedirectAttributes redirection) {
        if (resultat.hasErrors()) {
            return afficherAjout(etudiantId, entrepriseId, model);
        }
        try {
            stageService.ajouter(stage, etudiantId, entrepriseId);
        } catch (RegleMetierException e) {
            resultat.reject("regle", e.getMessage());
            return afficherAjout(etudiantId, entrepriseId, model);
        }
        redirection.addFlashAttribute("message", "Stage ajouté avec ses quatre étapes");
        return "redirect:index";
    }

    @GetMapping("/edit")
    public String edit(Model model, @RequestParam Long id) {
        Stage stage = stageService.trouver(id);
        model.addAttribute("stage", stage);
        return afficherEdition(id, stage.getEntreprise().getId(), model);
    }

    @PostMapping("/update")
    public String update(@RequestParam Long id, @Valid @ModelAttribute("stage") Stage stage,
            BindingResult resultat, @RequestParam(required = false) Long entrepriseId,
            Model model, RedirectAttributes redirection) {
        if (resultat.hasErrors()) {
            return afficherEdition(id, entrepriseId, model);
        }
        try {
            stageService.modifier(id, stage, entrepriseId);
        } catch (RegleMetierException e) {
            resultat.reject("regle", e.getMessage());
            return afficherEdition(id, entrepriseId, model);
        }
        redirection.addFlashAttribute("message", "Stage modifié");
        return "redirect:index";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam Long id, @RequestParam int page, @RequestParam String motCle,
            RedirectAttributes redirection) {
        stageService.supprimer(id);
        redirection.addFlashAttribute("message", "Stage supprimé");
        redirection.addAttribute("page", page);
        redirection.addAttribute("motCle", motCle);
        return "redirect:index";
    }

    // The two ids keep the choices already made in the lists
    private String afficherAjout(Long etudiantId, Long entrepriseId, Model model) {
        model.addAttribute("etudiants", etudiantService.listerSansStage());
        model.addAttribute("entreprises", entrepriseService.listerTous());
        model.addAttribute("etudiantId", etudiantId);
        model.addAttribute("entrepriseId", entrepriseId);
        return "admin/formStage";
    }

    // The student is only displayed: it is read again from the service, never from the form
    private String afficherEdition(Long id, Long entrepriseId, Model model) {
        model.addAttribute("id", id);
        model.addAttribute("etudiant", stageService.trouver(id).getEtudiant());
        model.addAttribute("entreprises", entrepriseService.listerTous());
        model.addAttribute("entrepriseId", entrepriseId);
        return "admin/editStage";
    }
}
