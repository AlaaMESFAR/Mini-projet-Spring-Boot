package spring.stages.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import spring.stages.service.IStatistiqueService;

@Controller
@RequestMapping("/admin/statistiques")
@Secured("ROLE_ADMIN")
public class StatistiqueController {

    @Autowired
    private IStatistiqueService statistiqueService;

    @GetMapping("/index")
    public String index(Model model) {
        model.addAttribute("total", statistiqueService.compterStages());
        model.addAttribute("enCours", statistiqueService.compterStagesEnCours());
        model.addAttribute("termines", statistiqueService.compterStagesTermines());
        model.addAttribute("parEntreprise", statistiqueService.compterStagesParEntreprise());
        model.addAttribute("parEnseignant", statistiqueService.compterEtudiantsParEnseignant());
        return "admin/statistiques";
    }
}
