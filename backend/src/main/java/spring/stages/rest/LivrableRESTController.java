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
import spring.stages.dto.LivrableDTO;
import spring.stages.service.ILivrableService;

@RestController
public class LivrableRESTController {

    @Autowired
    private ILivrableService livrableService;

    @Secured("ROLE_ENSEIGNANT")
    @GetMapping("/api/enseignant/stages/{stageId}/livrables")
    public List<LivrableDTO> listerPourEnseignant(@PathVariable Long stageId, Principal principal) {
        return livrableService.listerPourEnseignant(stageId, principal.getName()).stream().map(LivrableDTO::depuis).toList();
    }

    @Secured("ROLE_ETUDIANT")
    @GetMapping("/api/etudiant/stage/livrables")
    public List<LivrableDTO> listerPourEtudiant(Principal principal) {
        return livrableService.listerPourEtudiant(principal.getName()).stream().map(LivrableDTO::depuis).toList();
    }

    @Secured("ROLE_ETUDIANT")
    @PostMapping("/api/etudiant/stage/livrables")
    @ResponseStatus(HttpStatus.CREATED)
    public LivrableDTO ajouter(@Valid @RequestBody LivrableDTO dto, Principal principal) {
        return LivrableDTO.depuis(livrableService.ajouter(dto.versEntite(), principal.getName()));
    }
}
