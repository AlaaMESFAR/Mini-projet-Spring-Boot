package spring.stages.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

import spring.stages.exception.RegleMetierException;
import spring.stages.model.Enseignant;
import spring.stages.model.Etudiant;
import spring.stages.repository.UserRepository;

public class CompteServiceTest extends ServiceTest {

    @Autowired
    private UserRepository userRepos;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    public void leMotDePasseEstCrypteAvecBCrypt() {
        relireDepuisMySQL();
        String enregistre = userRepos.findById("sami").get().getPassword();

        assertTrue(enregistre.startsWith("$2a$"));
        assertTrue(passwordEncoder.matches("secret", enregistre));
    }

    @Test
    public void unMotDePasseVideGardeLancien() {
        String ancienEtudiant = sami.getUser().getPassword();
        String ancienEnseignant = triki.getUser().getPassword();

        etudiantService.modifier(sami.getId(), new Etudiant("Sami2", "P", "s@test.tn", null), "");
        enseignantService.modifier(triki.getId(), new Enseignant("Triki2", "P", "t@test.tn", null), null);
        relireDepuisMySQL();

        assertEquals("Sami2", etudiantService.trouver(sami.getId()).getNom());
        assertEquals(ancienEtudiant, userRepos.findById("sami").get().getPassword());
        assertEquals(ancienEnseignant, userRepos.findById("triki").get().getPassword());
    }

    @Test
    public void unNouveauMotDePasseRemplaceLancien() {
        etudiantService.modifier(sami.getId(), new Etudiant("sami", "P", "s@test.tn", null), "nouveau");
        relireDepuisMySQL();

        String enregistre = userRepos.findById("sami").get().getPassword();
        assertTrue(passwordEncoder.matches("nouveau", enregistre));
        assertFalse(passwordEncoder.matches("secret", enregistre));
    }

    @Test
    public void leRoleEstChoisiParLeService() {
        assertEquals("ETUDIANT", sami.getUser().getRoles().iterator().next().getRole());
        assertEquals("ENSEIGNANT", triki.getUser().getRoles().iterator().next().getRole());
    }

    @Test
    public void refuserUnCompteIncorrect() {
        Etudiant donnees = new Etudiant("Ali", "P", "a@test.tn", null);

        assertThrows(RegleMetierException.class, () -> etudiantService.ajouter(donnees, "sami", "secret"));
        assertThrows(RegleMetierException.class, () -> etudiantService.ajouter(donnees, "ali", ""));
        assertThrows(RegleMetierException.class, () -> etudiantService.ajouter(donnees, "ali", "a".repeat(73)));
    }
}
