package spring.stages.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import jakarta.validation.ConstraintViolationException;
import spring.stages.model.Entreprise;
import spring.stages.model.Etape;
import spring.stages.model.Etudiant;
import spring.stages.model.Livrable;
import spring.stages.model.Stage;

// Replace.NONE: use our MySQL test database, not an in-memory one
@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
@ActiveProfiles("test")
public class StageRepositoryTest {

    @Autowired
    private StageRepository stageRepos;

    @Autowired
    private EtapeRepository etapeRepos;

    @Autowired
    private ReunionRepository reunionRepos;

    @Autowired
    private ObservationRepository observationRepos;

    @Autowired
    private LivrableRepository livrableRepos;

    @Autowired
    private EtudiantRepository etudiantRepos;

    @Autowired
    private EntrepriseRepository entrepriseRepos;

    @Autowired
    private TestEntityManager em;

    private DonneesTest donnees;

    @BeforeEach
    public void preparer() {
        donnees = new DonneesTest(em);
    }

    @Test
    public void ajouterUnStageAjouteSesEtapes() {
        Stage stage = creerStage("sami", "Sofrecom", false);

        List<Etape> etapes = etapeRepos.findByStageIdOrderById(stage.getId());

        assertEquals(2, etapes.size());
        assertEquals("Analyse", etapes.get(0).getLibelle());
    }

    @Test
    public void supprimerUnStageSupprimeSonContenuSeulement() {
        Stage stage = creerStage("sami", "Sofrecom", false);

        Stage stageLu = stageRepos.findById(stage.getId()).get();
        stageLu.getEtudiant().setStage(null);
        stageRepos.delete(stageLu);
        donnees.relireDepuisMySQL();

        assertFalse(stageRepos.existsById(stage.getId()));
        assertEquals(0, etapeRepos.count());
        assertEquals(0, reunionRepos.count());
        assertEquals(0, observationRepos.count());
        assertEquals(0, livrableRepos.count());
        assertTrue(etudiantRepos.existsById(stage.getEtudiant().getId()));
        assertTrue(entrepriseRepos.existsById(stage.getEntreprise().getId()));
    }

    @Test
    public void trouverLeStageDunEtudiant() {
        Stage stage = creerStage("sami", "Sofrecom", false);

        assertEquals(stage.getId(), stageRepos.findByEtudiantUserUsername("sami").get().getId());
        assertTrue(stageRepos.findByEtudiantUserUsername("leila").isEmpty());
        assertTrue(stageRepos.existsByEtudiantId(stage.getEtudiant().getId()));
        assertTrue(stageRepos.existsByEntrepriseId(stage.getEntreprise().getId()));
    }

    @Test
    public void refuserDeuxStagesPourUnEtudiant() {
        Etudiant etudiant = donnees.creerEtudiant("sami", null);
        Entreprise entreprise = donnees.creerEntreprise("Sofrecom");
        donnees.creerStage(etudiant, entreprise, false);
        em.flush();

        Stage deuxieme = new Stage("Autre sujet", new Date(), new Date(), etudiant, entreprise);

        assertThrows(DataIntegrityViolationException.class, () -> stageRepos.saveAndFlush(deuxieme));
    }

    @Test
    public void compterLesStagesTermines() {
        creerStage("sami", "Sofrecom", true);
        creerStage("leila", "Vermeg", false);

        assertEquals(2, stageRepos.count());
        assertEquals(1, stageRepos.compterStagesTermines());
    }

    @Test
    public void compterLesStagesParEntreprise() {
        creerStage("sami", "Sofrecom", false);
        donnees.creerEntreprise("Vermeg");
        donnees.relireDepuisMySQL();

        List<Object[]> lignes = entrepriseRepos.compterStagesParEntreprise();

        assertEquals("Sofrecom", lignes.get(0)[0]);
        assertEquals(1L, lignes.get(0)[1]);
        assertEquals("Vermeg", lignes.get(1)[0]);
        assertEquals(0L, lignes.get(1)[1]);
    }

    @Test
    public void refuserUnPourcentageSuperieurA100() {
        Stage stage = creerStage("sami", "Sofrecom", false);
        Etape etape = etapeRepos.findByStageIdOrderById(stage.getId()).get(0);
        etape.setPourcentage(101);

        assertThrows(ConstraintViolationException.class, () -> em.flush());
    }

    @Test
    public void refuserUnLienQuiNestPasUneAdresseWeb() {
        Stage stage = creerStage("sami", "Sofrecom", false);
        Livrable livrable = new Livrable("Code", "", "javascript:alert(1)", new Date(), stage);

        assertThrows(ConstraintViolationException.class, () -> livrableRepos.saveAndFlush(livrable));
    }

    private Stage creerStage(String nomEtudiant, String nomEntreprise, boolean etapesValidees) {
        Etudiant etudiant = donnees.creerEtudiant(nomEtudiant, null);
        Entreprise entreprise = donnees.creerEntreprise(nomEntreprise);
        Stage stage = donnees.creerStage(etudiant, entreprise, etapesValidees);
        donnees.relireDepuisMySQL();
        return stage;
    }
}
