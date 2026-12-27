package spring.stages.rest;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import spring.stages.dto.EtudiantDTO;
import spring.stages.dto.StageDTO;
import spring.stages.service.IEtudiantService;
import spring.stages.service.IStageService;

// The students and the internships that a teacher or a student can see
@RestController
public class SuiviRESTController {

    @Autowired
    private IEtudiantService etudiantService;

    @Autowired
    private IStageService stageService;

    @Secured("ROLE_ENSEIGNANT")
    @GetMapping("/api/enseignant/etudiants")
    public List<EtudiantDTO> mesEtudiants(Principal principal) {
        return etudiantService.listerPourEnseignant(principal.getName()).stream().map(EtudiantDTO::depuis).toList();
    }

    @Secured("ROLE_ENSEIGNANT")
    @GetMapping("/api/enseignant/stages/{id}")
    public StageDTO stageDunEtudiant(@PathVariable Long id, Principal principal) {
        return StageDTO.depuis(stageService.trouverPourEnseignant(id, principal.getName()));
    }

    // 404 when the student has no internship yet
    @Secured("ROLE_ETUDIANT")
    @GetMapping("/api/etudiant/stage")
    public StageDTO monStage(Principal principal) {
        return StageDTO.depuis(stageService.trouverPourEtudiant(principal.getName()));
    }
}
