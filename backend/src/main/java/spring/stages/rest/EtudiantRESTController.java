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
import spring.stages.dto.AffectationDTO;
import spring.stages.dto.EtudiantDTO;
import spring.stages.dto.PageDTO;
import spring.stages.model.Etudiant;
import spring.stages.service.IEtudiantService;

@RestController
@RequestMapping("/api/admin/etudiants")
@Secured("ROLE_ADMIN")
public class EtudiantRESTController {

    @Autowired
    private IEtudiantService etudiantService;

    @GetMapping
    public PageDTO<EtudiantDTO> lister(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "") String motCle) {
        return new PageDTO<>(etudiantService.chercher(motCle, page).map(EtudiantDTO::depuis));
    }

    // For the <select> of the stage form
    @GetMapping("/sans-stage")
    public List<EtudiantDTO> listerSansStage() {
        return etudiantService.listerSansStage().stream().map(EtudiantDTO::depuis).toList();
    }

    @GetMapping("/{id}")
    public EtudiantDTO trouver(@PathVariable Long id) {
        return EtudiantDTO.depuis(etudiantService.trouver(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EtudiantDTO ajouter(@Valid @RequestBody EtudiantDTO dto) {
        Etudiant etudiant = etudiantService.ajouter(dto.versEntite(), dto.getUsername(), dto.getPassword());
        return EtudiantDTO.depuis(etudiant);
    }

    @PutMapping("/{id}")
    public EtudiantDTO modifier(@PathVariable Long id, @Valid @RequestBody EtudiantDTO dto) {
        return EtudiantDTO.depuis(etudiantService.modifier(id, dto.versEntite(), dto.getPassword()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        etudiantService.supprimer(id);
    }

    @PutMapping("/{id}/enseignant")
    public EtudiantDTO affecter(@PathVariable Long id, @Valid @RequestBody AffectationDTO dto) {
        return EtudiantDTO.depuis(etudiantService.affecterEnseignant(id, dto.getEnseignantId()));
    }
}
