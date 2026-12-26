package spring.stages.rest;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import spring.stages.dto.PageDTO;
import spring.stages.dto.StageDTO;
import spring.stages.model.Stage;
import spring.stages.service.IStageService;

@RestController
@RequestMapping("/api/admin/stages")
@Secured("ROLE_ADMIN")
public class StageRESTController {

    @Autowired
    private IStageService stageService;

    @GetMapping
    public PageDTO<StageDTO> lister(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "") String motCle) {
        return new PageDTO<>(stageService.chercher(motCle, page).map(StageDTO::depuis));
    }

    @GetMapping("/{id}")
    public StageDTO trouver(@PathVariable Long id) {
        return StageDTO.depuis(stageService.trouver(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StageDTO ajouter(@Valid @RequestBody StageDTO dto) {
        Stage stage = stageService.ajouter(dto.versEntite(), dto.getEtudiantId(), dto.getEntrepriseId());
        return StageDTO.depuis(stage);
    }

    @PutMapping("/{id}")
    public StageDTO modifier(@PathVariable Long id, @Valid @RequestBody StageDTO dto) {
        return StageDTO.depuis(stageService.modifier(id, dto.versEntite(), dto.getEntrepriseId()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        stageService.supprimer(id);
    }
}
