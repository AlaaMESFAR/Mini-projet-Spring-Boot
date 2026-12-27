package spring.stages.rest;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import spring.stages.dto.ReunionDTO;
import spring.stages.service.IReunionService;

// For the teacher only: the student API has no meetings
@RestController
@RequestMapping("/api/enseignant")
@Secured("ROLE_ENSEIGNANT")
public class ReunionRESTController {

    @Autowired
    private IReunionService reunionService;

    @GetMapping("/stages/{stageId}/reunions")
    public List<ReunionDTO> lister(@PathVariable Long stageId, Principal principal) {
        return reunionService.listerPourEnseignant(stageId, principal.getName()).stream()
                .map(ReunionDTO::depuis).toList();
    }

    @PostMapping("/stages/{stageId}/reunions")
    @ResponseStatus(HttpStatus.CREATED)
    public ReunionDTO ajouter(@PathVariable Long stageId, @Valid @RequestBody ReunionDTO dto, Principal principal) {
        return ReunionDTO.depuis(reunionService.ajouter(stageId, dto.versEntite(), principal.getName()));
    }

    @PutMapping("/reunions/{id}")
    public ReunionDTO modifier(@PathVariable Long id, @Valid @RequestBody ReunionDTO dto, Principal principal) {
        return ReunionDTO.depuis(reunionService.modifier(id, dto.versEntite(), principal.getName()));
    }

    @DeleteMapping("/reunions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id, Principal principal) {
        reunionService.supprimer(id, principal.getName());
    }
}
