package spring.stages.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Date;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import spring.stages.exception.IntrouvableException;
import spring.stages.exception.RegleMetierException;
import spring.stages.model.Enseignant;
import spring.stages.model.Entreprise;
import spring.stages.model.Etudiant;
import spring.stages.model.Reunion;
import spring.stages.model.Role;
import spring.stages.model.Stage;
import spring.stages.repository.RoleRepository;

// No @Transactional on this test: it proves that the one on the services is enough,
// as in the real application. The test deletes its own data at the end, except the roles.
@SpringBootTest
@ActiveProfiles("test")
public class TransactionServiceTest {

    @Autowired
    private RoleRepository roleRepos;

    @Autowired
    private IEnseignantService enseignantService;

    @Autowired
    private IEtudiantService etudiantService;

    @Autowired
    private IEntrepriseService entrepriseService;

    @Autowired
    private IStageService stageService;

    @Autowired
    private IReunionService reunionService;

    @Test
    public void cycleCompletDunStage() {
        roleRepos.save(new Role("ENSEIGNANT", ""));
        roleRepos.save(new Role("ETUDIANT", ""));
        Long enseignantId = enseignantService.ajouter(
                new Enseignant("Karim", "P", "k@test.tn", null), "karim", "secret").getId();
        Long etudiantId = etudiantService.ajouter(
                new Etudiant("Nour", "P", "n@test.tn", null), "nour", "secret").getId();
        etudiantService.affecterEnseignant(etudiantId, enseignantId);
        Long entrepriseId = entrepriseService.ajouter(new Entreprise("Vermeg", "", "", "")).getId();
        Stage donnees = new Stage("Application", new Date(), new Date(), null, null);
        Long stageId = stageService.ajouter(donnees, etudiantId, entrepriseId).getId();

        Long reunionId = reunionService.ajouter(
                stageId, new Reunion(new Date(), "Suivi", "", null), "karim").getId();
        assertEquals(1, reunionService.listerPourEnseignant(stageId, "karim").size());
        reunionService.supprimer(reunionId, "karim");
        assertEquals(0, reunionService.listerPourEnseignant(stageId, "karim").size());

        stageService.supprimer(stageId);
        etudiantService.supprimer(etudiantId);
        enseignantService.supprimer(enseignantId);
        entrepriseService.supprimer(entrepriseId);
        assertThrows(IntrouvableException.class, () -> stageService.trouver(stageId));
    }

    // The name is changed first, then the password is refused: the name must come back
    @Test
    public void uneExceptionAnnuleLesChangements() {
        roleRepos.save(new Role("ETUDIANT", ""));
        Long id = etudiantService.ajouter(
                new Etudiant("Nour", "P", "n@test.tn", null), "nour", "secret").getId();

        assertThrows(RegleMetierException.class, () -> etudiantService.modifier(
                id, new Etudiant("Change", "P", "n@test.tn", null), "a".repeat(73)));

        assertEquals("Nour", etudiantService.trouver(id).getNom());
        etudiantService.supprimer(id);
    }
}
