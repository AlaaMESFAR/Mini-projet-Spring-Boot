package spring.stages.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import spring.stages.exception.AccesInterditException;
import spring.stages.model.Etape;
import spring.stages.model.Etudiant;
import spring.stages.model.Observation;
import spring.stages.model.Reunion;

// Teacher "triki" tries to reach the internship of "leila", who is followed by another teacher
public class AccesEnseignantTest extends ServiceTest {

    @Autowired
    private IReunionService reunionService;

    @Autowired
    private IObservationService observationService;

    @Autowired
    private ILivrableService livrableService;

    @Test
    public void voitSeulementSesEtudiants() {
        List<Etudiant> etudiants = etudiantService.listerPourEnseignant("triki");

        assertEquals(1, etudiants.size());
        assertEquals("sami", etudiants.get(0).getNom());
    }

    @Test
    public void litLeStageDeSonEtudiant() {
        Long id = stageSami.getId();

        assertEquals(id, stageService.trouverPourEnseignant(id, "triki").getId());
        assertEquals(4, etapeService.listerPourEnseignant(id, "triki").size());
        assertEquals(0, livrableService.listerPourEnseignant(id, "triki").size());
    }

    @Test
    public void neLitRienDuStageDunAutre() {
        Long id = stageLeila.getId();

        assertInterdit(() -> stageService.trouverPourEnseignant(id, "triki"));
        assertInterdit(() -> etapeService.listerPourEnseignant(id, "triki"));
        assertInterdit(() -> reunionService.listerPourEnseignant(id, "triki"));
        assertInterdit(() -> observationService.listerPourEnseignant(id, "triki"));
        assertInterdit(() -> livrableService.listerPourEnseignant(id, "triki"));
    }

    @Test
    public void neValidePasUneEtapeDunAutre() {
        Etape etape = etapeService.listerPourEtudiant("leila").get(0);
        etapeService.declarerAvancement(etape.getId(), 100, "Fini", "leila");

        assertInterdit(() -> etapeService.valider(etape.getId(), "triki"));
        assertFalse(etape.isValidee());
    }

    @Test
    public void neTouchePasAuxReunionsDunAutre() {
        Reunion reunion = reunionService.ajouter(stageLeila.getId(), nouvelleReunion("Suivi"), "autre");
        Long id = reunion.getId();

        assertInterdit(() -> reunionService.ajouter(stageLeila.getId(), nouvelleReunion("Pirate"), "triki"));
        assertInterdit(() -> reunionService.trouver(id, "triki"));
        assertInterdit(() -> reunionService.modifier(id, nouvelleReunion("Pirate"), "triki"));
        assertInterdit(() -> reunionService.supprimer(id, "triki"));

        relireDepuisMySQL();
        assertEquals("Suivi", reunionService.trouver(id, "autre").getSujet());
        assertEquals(1, compter("Reunion"));
    }

    @Test
    public void najoutePasDobservationChezUnAutre() {
        Observation observation = new Observation(null, "Bien", "", null);

        assertInterdit(() -> observationService.ajouter(stageLeila.getId(), observation, "triki"));
        assertEquals(0, compter("Observation"));
    }

    @Test
    public void unStageSansEnseignantEstRefuse() {
        stageSami.getEtudiant().setEnseignant(null);

        assertInterdit(() -> stageService.trouverPourEnseignant(stageSami.getId(), "triki"));
    }

    private Reunion nouvelleReunion(String sujet) {
        return new Reunion(new Date(), sujet, "", null);
    }

    private void assertInterdit(Runnable action) {
        assertThrows(AccesInterditException.class, () -> action.run());
    }
}
