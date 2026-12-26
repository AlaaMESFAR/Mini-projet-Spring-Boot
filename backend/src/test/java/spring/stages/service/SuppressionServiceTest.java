package spring.stages.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import spring.stages.exception.RegleMetierException;
import spring.stages.repository.UserRepository;

public class SuppressionServiceTest extends ServiceTest {

    @Autowired
    private UserRepository userRepos;

    @Test
    public void refuserDeSupprimerUneEntrepriseAvecUnStage() {
        assertThrows(RegleMetierException.class, () -> entrepriseService.supprimer(entreprise.getId()));
        assertEquals(1, compter("Entreprise"));
    }

    @Test
    public void refuserDeSupprimerUnEtudiantAvecUnStage() {
        assertThrows(RegleMetierException.class, () -> etudiantService.supprimer(sami.getId()));
        assertEquals(2, compter("Etudiant"));
    }

    @Test
    public void refuserDeSupprimerUnEnseignantAvecDesEtudiants() {
        assertThrows(RegleMetierException.class, () -> enseignantService.supprimer(triki.getId()));
        assertEquals(2, compter("Enseignant"));
    }

    @Test
    public void toutSupprimerDansLeBonOrdre() {
        relireDepuisMySQL();

        stageService.supprimer(stageSami.getId());
        stageService.supprimer(stageLeila.getId());
        etudiantService.supprimer(sami.getId());
        enseignantService.supprimer(triki.getId());
        entrepriseService.supprimer(entreprise.getId());
        relireDepuisMySQL();

        assertFalse(userRepos.existsById("sami"));
        assertFalse(userRepos.existsById("triki"));
        assertEquals(0, compter("Entreprise"));
    }
}
