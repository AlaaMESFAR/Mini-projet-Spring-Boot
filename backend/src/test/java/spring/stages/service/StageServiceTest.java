package spring.stages.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import spring.stages.exception.IntrouvableException;
import spring.stages.exception.RegleMetierException;
import spring.stages.model.Etape;
import spring.stages.model.Etudiant;
import spring.stages.model.Livrable;
import spring.stages.model.Observation;
import spring.stages.model.Reunion;
import spring.stages.model.Stage;

public class StageServiceTest extends ServiceTest {

    private static final long UN_JOUR = 24 * 60 * 60 * 1000;

    @Autowired
    private IReunionService reunionService;

    @Autowired
    private IObservationService observationService;

    @Autowired
    private ILivrableService livrableService;

    @Autowired
    private IStatistiqueService statistiqueService;

    @Test
    public void unNouveauStageALesQuatreEtapes() {
        relireDepuisMySQL();

        List<Etape> etapes = etapesDeSami();

        assertEquals(4, etapes.size());
        assertEquals("Démarrage", etapes.get(0).getLibelle());
        assertEquals("Analyse", etapes.get(1).getLibelle());
        assertEquals("Réalisation", etapes.get(2).getLibelle());
        assertEquals("Rapport", etapes.get(3).getLibelle());
    }

    @Test
    public void refuserUnDeuxiemeStage() {
        assertThrows(RegleMetierException.class,
                () -> stageService.ajouter(nouveauStage(), sami.getId(), entreprise.getId()));
        assertEquals(2, compter("Stage"));
    }

    @Test
    public void refuserUneDateDeFinAvantLeDebut() {
        Stage mauvais = nouveauStage();
        mauvais.setDateFin(new Date(mauvais.getDateDebut().getTime() - UN_JOUR));
        Etudiant nouveau = creerEtudiant("nouveau", triki);

        assertThrows(RegleMetierException.class,
                () -> stageService.ajouter(mauvais, nouveau.getId(), entreprise.getId()));
        assertThrows(RegleMetierException.class,
                () -> stageService.modifier(stageSami.getId(), mauvais, entreprise.getId()));
    }

    @Test
    public void unStageEstTermineSeulementAvecQuatreEtapesValidees() {
        List<Etape> etapes = etapesDeSami();
        for (int i = 0; i < 3; i++) {
            terminer(etapes.get(i));
        }
        assertFalse(stageSami.isTermine());
        assertEquals(0, statistiqueService.compterStagesTermines());

        terminer(etapes.get(3));
        relireDepuisMySQL();

        assertTrue(stageService.trouver(stageSami.getId()).isTermine());
        assertEquals(1, statistiqueService.compterStagesTermines());
        assertEquals(1, statistiqueService.compterStagesEnCours());
    }

    @Test
    public void supprimerUnStageSupprimeSonSuivi() {
        Long id = stageSami.getId();
        reunionService.ajouter(id, new Reunion(new Date(), "Suivi", "", null), "triki");
        observationService.ajouter(id, new Observation(null, "Bien", "", null), "triki");
        livrableService.ajouter(new Livrable("Rapport", "", "", null, null), "sami");
        relireDepuisMySQL();

        stageService.supprimer(id);
        relireDepuisMySQL();

        assertThrows(IntrouvableException.class, () -> stageService.trouver(id));
        assertEquals(4, compter("Etape")); // only the steps of "leila" remain
        assertEquals(0, compter("Reunion"));
        assertEquals(0, compter("Observation"));
        assertEquals(0, compter("Livrable"));
        assertEquals("sami", etudiantService.trouver(sami.getId()).getNom());
    }

    @Test
    public void supprimerUneReunionQuandLeStageEstCharge() {
        Long id = stageSami.getId();
        reunionService.ajouter(id, new Reunion(new Date(), "Premiere", "", null), "triki");
        Reunion deuxieme = reunionService.ajouter(id, new Reunion(new Date(), "Deuxieme", "", null), "triki");
        relireDepuisMySQL();
        Stage charge = stageService.trouver(id);
        assertEquals(2, charge.getReunions().size());

        reunionService.supprimer(deuxieme.getId(), "triki");
        relireDepuisMySQL();

        List<Reunion> restantes = reunionService.listerPourEnseignant(id, "triki");
        assertEquals(1, restantes.size());
        assertEquals("Premiere", restantes.get(0).getSujet());
    }

    private void terminer(Etape etape) {
        etapeService.declarerAvancement(etape.getId(), 100, "Fini", "sami");
        etapeService.valider(etape.getId(), "triki");
    }
}
