package spring.stages.rest;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import spring.stages.dto.EnseignantDTO;
import spring.stages.dto.PageDTO;
import spring.stages.model.Enseignant;
import spring.stages.service.IEnseignantService;

@RestController
@RequestMapping("/api/admin/enseignants")
@Secured("ROLE_ADMIN")
public class EnseignantRESTController {

    @Autowired
    private IEnseignantService enseignantService;

    @GetMapping
    public PageDTO<EnseignantDTO> lister(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "") String motCle) {
        return new PageDTO<>(enseignantService.chercher(motCle, page).map(EnseignantDTO::depuis));
    }

    // For the <select> that assigns a teacher
    @GetMapping("/tous")
    public List<EnseignantDTO> listerTous() {
        return enseignantService.listerTous().stream().map(EnseignantDTO::depuis).toList();
    }

    @GetMapping("/{id}")
    public EnseignantDTO trouver(@PathVariable Long id) {
        return EnseignantDTO.depuis(enseignantService.trouver(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnseignantDTO ajouter(@Valid @RequestBody EnseignantDTO dto) {
        Enseignant enseignant = enseignantService.ajouter(dto.versEntite(), dto.getUsername(), dto.getPassword());
        return EnseignantDTO.depuis(enseignant);
    }

    @PutMapping("/{id}")
    public EnseignantDTO modifier(@PathVariable Long id, @Valid @RequestBody EnseignantDTO dto) {
        return EnseignantDTO.depuis(enseignantService.modifier(id, dto.versEntite(), dto.getPassword()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        enseignantService.supprimer(id);
    }
}
