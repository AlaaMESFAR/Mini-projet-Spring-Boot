package spring.stages.rest;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import spring.stages.dto.LigneStatistiqueDTO;
import spring.stages.dto.StatistiquesDTO;
import spring.stages.service.IStatistiqueService;

@RestController
@RequestMapping("/api/admin/statistiques")
@Secured("ROLE_ADMIN")
public class StatistiqueRESTController {

    @Autowired
    private IStatistiqueService statistiqueService;

    @GetMapping
    public StatistiquesDTO afficher() {
        return new StatistiquesDTO(
                statistiqueService.compterStages(),
                statistiqueService.compterStagesEnCours(),
                statistiqueService.compterStagesTermines(),
                convertir(statistiqueService.compterStagesParEntreprise()),
                convertir(statistiqueService.compterEtudiantsParEnseignant()));
    }

    // Each line of the service contains a name and a number
    private List<LigneStatistiqueDTO> convertir(List<Object[]> lignes) {
        List<LigneStatistiqueDTO> resultat = new ArrayList<>();
        for (Object[] ligne : lignes) {
            resultat.add(new LigneStatistiqueDTO((String) ligne[0], (Long) ligne[1]));
        }
        return resultat;
    }
}
