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
import spring.stages.model.Entreprise;
import spring.stages.service.IEntrepriseService;

@Controller
@RequestMapping("/admin/entreprises")
@Secured("ROLE_ADMIN")
public class EntrepriseController {

    @Autowired
    private IEntrepriseService entrepriseService;

    // The form always fills a new object, never one loaded from the database
    @ModelAttribute("entreprise")
    public Entreprise nouvelleEntreprise() {
        return new Entreprise();
    }

    // The form can fill only these fields, never the id
    @InitBinder("entreprise")
    public void limiterLesChamps(WebDataBinder binder) {
        binder.setAllowedFields("nom", "adresse", "email", "telephone");
    }

    @GetMapping("/index")
    public String index(Model model, @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "") String motCle) {
        Page<Entreprise> resultat = entrepriseService.chercher(motCle, page);
        model.addAttribute("pageEntreprises", resultat);
        model.addAttribute("pageCourante", resultat.getNumber());
        model.addAttribute("motCle", motCle);
        return "admin/entreprises";
    }

    @GetMapping("/form")
    public String form() {
        return "admin/formEntreprise";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("entreprise") Entreprise entreprise, BindingResult resultat,
            RedirectAttributes redirection) {
        if (resultat.hasErrors()) {
            return "admin/formEntreprise";
        }
        entrepriseService.ajouter(entreprise);
        redirection.addFlashAttribute("message", "Entreprise ajoutée");
        return "redirect:index";
    }

    @GetMapping("/edit")
    public String edit(Model model, @RequestParam Long id) {
        model.addAttribute("entreprise", entrepriseService.trouver(id));
        return afficherEdition(id, model);
    }

    @PostMapping("/update")
    public String update(@RequestParam Long id, @Valid @ModelAttribute("entreprise") Entreprise entreprise,
            BindingResult resultat, Model model, RedirectAttributes redirection) {
        if (resultat.hasErrors()) {
            return afficherEdition(id, model);
        }
        entrepriseService.modifier(id, entreprise);
        redirection.addFlashAttribute("message", "Entreprise modifiée");
        return "redirect:index";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam Long id, @RequestParam int page, @RequestParam String motCle,
            RedirectAttributes redirection) {
        try {
            entrepriseService.supprimer(id);
            redirection.addFlashAttribute("message", "Entreprise supprimée");
        } catch (RegleMetierException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        redirection.addAttribute("page", page);
        redirection.addAttribute("motCle", motCle);
        return "redirect:index";
    }

    private String afficherEdition(Long id, Model model) {
        model.addAttribute("id", id);
        return "admin/editEntreprise";
    }
}
