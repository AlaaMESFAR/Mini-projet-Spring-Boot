package spring.stages.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import spring.stages.exception.RegleMetierException;
import spring.stages.model.Etape;

public class EtapeServiceTest extends ServiceTest {

    private Long id;

    @BeforeEach
    public void choisirUneEtape() {
        id = etapesDeSami().get(0).getId();
    }

    @Test
    public void declarerUnAvancement() {
        etapeService.declarerAvancement(id, 40, "En cours", "sami");
        relireDepuisMySQL();

        Etape etape = etapesDeSami().get(0);
        assertEquals(40, etape.getPourcentage());
        assertEquals("En cours", etape.getCommentaire());
    }

    @Test
    public void accepterLesPourcentages0Et100() {
        assertEquals(100, etapeService.declarerAvancement(id, 100, "", "sami").getPourcentage());
        assertEquals(0, etapeService.declarerAvancement(id, 0, "", "sami").getPourcentage());
    }

    @Test
    public void refuserLesPourcentagesMoins1Et101() {
        etapeService.declarerAvancement(id, 40, "", "sami");

        assertThrows(RegleMetierException.class, () -> etapeService.declarerAvancement(id, -1, "", "sami"));
        assertThrows(RegleMetierException.class, () -> etapeService.declarerAvancement(id, 101, "", "sami"));
        assertEquals(40, etapesDeSami().get(0).getPourcentage());
    }

    @Test
    public void refuserDeValiderAvant100() {
        etapeService.declarerAvancement(id, 99, "Presque", "sami");

        assertThrows(RegleMetierException.class, () -> etapeService.valider(id, "triki"));
        assertFalse(etapesDeSami().get(0).isValidee());
    }

    @Test
    public void validerA100() {
        etapeService.declarerAvancement(id, 100, "Fini", "sami");
        etapeService.valider(id, "triki");
        relireDepuisMySQL();

        assertTrue(etapesDeSami().get(0).isValidee());
    }

    @Test
    public void uneEtapeValideeNeChangePlus() {
        etapeService.declarerAvancement(id, 100, "Fini", "sami");
        etapeService.valider(id, "triki");

        assertThrows(RegleMetierException.class,
                () -> etapeService.declarerAvancement(id, 50, "Retour", "sami"));
        assertThrows(RegleMetierException.class, () -> etapeService.valider(id, "triki"));
        assertEquals(100, etapesDeSami().get(0).getPourcentage());
    }
}
