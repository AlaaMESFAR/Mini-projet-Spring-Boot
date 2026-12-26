package spring.stages.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import spring.stages.exception.AccesInterditException;
import spring.stages.exception.IntrouvableException;
import spring.stages.model.Etape;
import spring.stages.model.Livrable;
import spring.stages.model.Observation;

// Student "sami" must see only their own data, never the data of "leila"
public class AccesEtudiantTest extends ServiceTest {

    @Autowired
    private IObservationService observationService;

    @Autowired
    private ILivrableService livrableService;

    @Test
    public void litSeulementSonStage() {
        assertEquals(stageSami.getId(), stageService.trouverPourEtudiant("sami").getId());
        for (Etape etape : etapesDeSami()) {
            assertEquals(stageSami.getId(), etape.getStage().getId());
        }
    }

    @Test
    public void neVoitPasLesObservationsDunAutre() {
        observationService.ajouter(stageSami.getId(), new Observation(null, "Pour Sami", "", null), "triki");
        observationService.ajouter(stageLeila.getId(), new Observation(null, "Pour Leila", "", null), "autre");

        List<Observation> observations = observationService.listerPourEtudiant("sami");

        assertEquals(1, observations.size());
        assertEquals("Pour Sami", observations.get(0).getContenu());
    }

    @Test
    public void deposeSeulementDansSonStage() {
        livrableService.ajouter(new Livrable("Rapport", "", "https://test.tn/r", null, null), "sami");

        assertEquals(1, livrableService.listerPourEtudiant("sami").size());
        assertEquals(0, livrableService.listerPourEtudiant("leila").size());
    }

    @Test
    public void neModifiePasUneEtapeDunAutre() {
        Etape etape = etapeService.listerPourEtudiant("leila").get(0);

        assertThrows(AccesInterditException.class,
                () -> etapeService.declarerAvancement(etape.getId(), 50, "Pirate", "sami"));
        assertEquals(0, etape.getPourcentage());
    }

    @Test
    public void unEtudiantNeValidePasSaPropreEtape() {
        Etape etape = etapesDeSami().get(0);
        etapeService.declarerAvancement(etape.getId(), 100, "Fini", "sami");

        assertThrows(AccesInterditException.class, () -> etapeService.valider(etape.getId(), "sami"));
    }

    @Test
    public void sansStageRienNestVisible() {
        creerEtudiant("nouveau", triki);

        assertThrows(IntrouvableException.class, () -> stageService.trouverPourEtudiant("nouveau"));
    }
}
