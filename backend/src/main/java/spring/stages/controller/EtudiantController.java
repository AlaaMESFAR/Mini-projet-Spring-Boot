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
import spring.stages.model.Etudiant;
import spring.stages.service.IEnseignantService;
import spring.stages.service.IEtudiantService;

@Controller
@RequestMapping("/admin/etudiants")
@Secured("ROLE_ADMIN")
public class EtudiantController {

    @Autowired
    private IEtudiantService etudiantService;

    @Autowired
    private IEnseignantService enseignantService;

    // The form always fills a new object, never one loaded from the database
    @ModelAttribute("etudiant")
    public Etudiant nouvelEtudiant() {
        return new Etudiant();
    }

    // The form can fill only these fields, never the id, the role or the password
    @InitBinder("etudiant")
    public void limiterLesChamps(WebDataBinder binder) {
        binder.setAllowedFields("nom", "prenom", "email", "user.username");
    }

    @GetMapping("/index")
    public String index(Model model, @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "") String motCle) {
        Page<Etudiant> resultat = etudiantService.chercher(motCle, page);
        model.addAttribute("pageEtudiants", resultat);
        model.addAttribute("pageCourante", resultat.getNumber());
        model.addAttribute("motCle", motCle);
        return "admin/etudiants";
    }

    @GetMapping("/form")
    public String form() {
        return "admin/formEtudiant";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("etudiant") Etudiant etudiant, BindingResult resultat,
            @RequestParam(name = "user.username", defaultValue = "") String username,
            @RequestParam(defaultValue = "") String motDePasse, RedirectAttributes redirection) {
        if (resultat.hasErrors()) {
            return "admin/formEtudiant";
        }
        try {
            etudiantService.ajouter(etudiant, username, motDePasse);
        } catch (RegleMetierException e) {
            resultat.reject("regle", e.getMessage());
            return "admin/formEtudiant";
        }
        redirection.addFlashAttribute("message", "Étudiant ajouté");
        return "redirect:index";
    }

    @GetMapping("/edit")
    public String edit(Model model, @RequestParam Long id) {
        model.addAttribute("etudiant", etudiantService.trouver(id));
        return afficherEdition(id, model);
    }

    @PostMapping("/update")
    public String update(@RequestParam Long id, @Valid @ModelAttribute("etudiant") Etudiant etudiant,
            BindingResult resultat, @RequestParam(defaultValue = "") String motDePasse,
            Model model, RedirectAttributes redirection) {
        if (resultat.hasErrors()) {
            return afficherEdition(id, model);
        }
        try {
            etudiantService.modifier(id, etudiant, motDePasse);
        } catch (RegleMetierException e) {
            resultat.reject("regle", e.getMessage());
            return afficherEdition(id, model);
        }
        redirection.addFlashAttribute("message", "Étudiant modifié");
        return "redirect:index";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam Long id, @RequestParam int page, @RequestParam String motCle,
            RedirectAttributes redirection) {
        try {
            etudiantService.supprimer(id);
            redirection.addFlashAttribute("message", "Étudiant supprimé");
        } catch (RegleMetierException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        redirection.addAttribute("page", page);
        redirection.addAttribute("motCle", motCle);
        return "redirect:index";
    }

    @GetMapping("/affectation")
    public String affectation(Model model, @RequestParam Long id) {
        model.addAttribute("etudiant", etudiantService.trouver(id));
        model.addAttribute("enseignants", enseignantService.listerTous());
        return "admin/affectation";
    }

    @PostMapping("/affecter")
    public String affecter(@RequestParam Long id, @RequestParam Long enseignantId,
            RedirectAttributes redirection) {
        etudiantService.affecterEnseignant(id, enseignantId);
        redirection.addFlashAttribute("message", "Enseignant affecté");
        return "redirect:index";
    }

    // The username is only displayed: it is read again from the service, never from the form
    private String afficherEdition(Long id, Model model) {
        model.addAttribute("id", id);
        model.addAttribute("username", etudiantService.trouver(id).getUser().getUsername());
        return "admin/editEtudiant";
    }
}
