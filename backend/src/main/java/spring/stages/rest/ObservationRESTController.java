package spring.stages.rest;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import spring.stages.dto.ObservationDTO;
import spring.stages.service.IObservationService;

@RestController
public class ObservationRESTController {

    @Autowired
    private IObservationService observationService;

    @Secured("ROLE_ENSEIGNANT")
    @GetMapping("/api/enseignant/stages/{stageId}/observations")
    public List<ObservationDTO> listerPourEnseignant(@PathVariable Long stageId, Principal principal) {
        return observationService.listerPourEnseignant(stageId, principal.getName()).stream().map(ObservationDTO::depuis).toList();
    }

    @Secured("ROLE_ENSEIGNANT")
    @PostMapping("/api/enseignant/stages/{stageId}/observations")
    @ResponseStatus(HttpStatus.CREATED)
    public ObservationDTO ajouter(@PathVariable Long stageId, @Valid @RequestBody ObservationDTO dto,
            Principal principal) {
        return ObservationDTO.depuis(observationService.ajouter(stageId, dto.versEntite(), principal.getName()));
    }

    @Secured("ROLE_ETUDIANT")
    @GetMapping("/api/etudiant/stage/observations")
    public List<ObservationDTO> listerPourEtudiant(Principal principal) {
        return observationService.listerPourEtudiant(principal.getName()).stream().map(ObservationDTO::depuis).toList();
    }
}
