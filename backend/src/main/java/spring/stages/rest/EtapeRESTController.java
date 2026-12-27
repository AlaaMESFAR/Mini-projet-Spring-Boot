package spring.stages.rest;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import spring.stages.dto.EtapeDTO;
import spring.stages.service.IEtapeService;

// The username always comes from the token (Principal): the service checks that the stage is theirs
@RestController
public class EtapeRESTController {

    @Autowired
    private IEtapeService etapeService;

    @Secured("ROLE_ENSEIGNANT")
    @GetMapping("/api/enseignant/stages/{stageId}/etapes")
    public List<EtapeDTO> listerPourEnseignant(@PathVariable Long stageId, Principal principal) {
        return etapeService.listerPourEnseignant(stageId, principal.getName()).stream().map(EtapeDTO::depuis).toList();
    }

    @Secured("ROLE_ENSEIGNANT")
    @PutMapping("/api/enseignant/etapes/{id}/validation")
    public EtapeDTO valider(@PathVariable Long id, Principal principal) {
        return EtapeDTO.depuis(etapeService.valider(id, principal.getName()));
    }

    @Secured("ROLE_ETUDIANT")
    @GetMapping("/api/etudiant/stage/etapes")
    public List<EtapeDTO> listerPourEtudiant(Principal principal) {
        return etapeService.listerPourEtudiant(principal.getName()).stream().map(EtapeDTO::depuis).toList();
    }

    @Secured("ROLE_ETUDIANT")
    @PutMapping("/api/etudiant/etapes/{id}")
    public EtapeDTO declarerAvancement(@PathVariable Long id, @Valid @RequestBody EtapeDTO dto,
            Principal principal) {
        return EtapeDTO.depuis(etapeService.declarerAvancement(id, dto.getPourcentage(), dto.getCommentaire(),
                principal.getName()));
    }
}
