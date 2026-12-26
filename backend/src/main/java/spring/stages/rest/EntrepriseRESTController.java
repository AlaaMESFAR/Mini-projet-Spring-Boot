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
import spring.stages.dto.EntrepriseDTO;
import spring.stages.dto.PageDTO;
import spring.stages.model.Entreprise;
import spring.stages.service.IEntrepriseService;

@RestController
@RequestMapping("/api/admin/entreprises")
@Secured("ROLE_ADMIN")
public class EntrepriseRESTController {

    @Autowired
    private IEntrepriseService entrepriseService;

    @GetMapping
    public PageDTO<EntrepriseDTO> lister(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "") String motCle) {
        return new PageDTO<>(entrepriseService.chercher(motCle, page).map(EntrepriseDTO::depuis));
    }

    // For the <select> of the stage form
    @GetMapping("/tous")
    public List<EntrepriseDTO> listerTous() {
        return entrepriseService.listerTous().stream().map(EntrepriseDTO::depuis).toList();
    }

    @GetMapping("/{id}")
    public EntrepriseDTO trouver(@PathVariable Long id) {
        return EntrepriseDTO.depuis(entrepriseService.trouver(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EntrepriseDTO ajouter(@Valid @RequestBody EntrepriseDTO dto) {
        Entreprise entreprise = entrepriseService.ajouter(dto.versEntite());
        return EntrepriseDTO.depuis(entreprise);
    }

    @PutMapping("/{id}")
    public EntrepriseDTO modifier(@PathVariable Long id, @Valid @RequestBody EntrepriseDTO dto) {
        return EntrepriseDTO.depuis(entrepriseService.modifier(id, dto.versEntite()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        entrepriseService.supprimer(id);
    }
}
