package spring.stages.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import jakarta.validation.ConstraintViolationException;
import spring.stages.model.Enseignant;
import spring.stages.model.Etudiant;
import spring.stages.model.Role;
import spring.stages.model.User;

// Replace.NONE: use our MySQL test database, not an in-memory one
@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
@ActiveProfiles("test")
public class PersonneRepositoryTest {

    @Autowired
    private EtudiantRepository etudiantRepos;

    @Autowired
    private EnseignantRepository enseignantRepos;

    @Autowired
    private UserRepository userRepos;

    @Autowired
    private RoleRepository roleRepos;

    @Autowired
    private TestEntityManager em;

    private DonneesTest donnees;

    @BeforeEach
    public void preparer() {
        donnees = new DonneesTest(em);
    }

    @Test
    public void ajouterUnEtudiantAjouteSonCompte() {
        donnees.creerEtudiant("sami", null);
        donnees.relireDepuisMySQL();

        assertTrue(userRepos.existsById("sami"));
    }

    @Test
    public void supprimerUnEtudiantSupprimeSonCompteMaisPasSonEnseignant() {
        Enseignant enseignant = donnees.creerEnseignant("triki");
        Etudiant etudiant = donnees.creerEtudiant("sami", enseignant);
        donnees.relireDepuisMySQL();

        etudiantRepos.deleteById(etudiant.getId());
        donnees.relireDepuisMySQL();

        assertFalse(etudiantRepos.existsById(etudiant.getId()));
        assertFalse(userRepos.existsById("sami"));
        assertTrue(enseignantRepos.existsById(enseignant.getId()));
    }

    @Test
    public void supprimerUnEnseignantSupprimeSonCompteMaisPasLeRole() {
        Role role = roleRepos.save(new Role("ENSEIGNANT", "Enseignant encadrant"));
        Enseignant enseignant = donnees.creerEnseignant("triki");
        enseignant.getUser().getRoles().add(role);
        donnees.relireDepuisMySQL();

        User user = userRepos.findById("triki").get();
        assertEquals(1, user.getRoles().size());

        enseignantRepos.deleteById(enseignant.getId());
        donnees.relireDepuisMySQL();

        assertFalse(userRepos.existsById("triki"));
        assertTrue(roleRepos.existsById("ENSEIGNANT"));
    }

    @Test
    public void trouverLesEtudiantsDunEnseignant() {
        Enseignant triki = donnees.creerEnseignant("triki");
        Enseignant autre = donnees.creerEnseignant("autre");
        donnees.creerEtudiant("sami", triki);
        donnees.creerEtudiant("leila", autre);
        donnees.relireDepuisMySQL();

        List<Etudiant> etudiants = etudiantRepos.findByEnseignantUserUsername("triki");

        assertEquals(1, etudiants.size());
        assertEquals("sami", etudiants.get(0).getNom());
        assertTrue(etudiantRepos.existsByEnseignantId(triki.getId()));
    }

    @Test
    public void chercherParNomAvecPagination() {
        donnees.creerEtudiant("sami", null);
        donnees.creerEtudiant("samir", null);
        donnees.creerEtudiant("leila", null);
        donnees.relireDepuisMySQL();

        Page<Etudiant> page = etudiantRepos.findByNomLike("%sam%", PageRequest.of(0, 1));

        assertEquals(2, page.getTotalElements());
        assertEquals(1, page.getContent().size());
    }

    @Test
    public void refuserUnNomVide() {
        Etudiant etudiant = donnees.creerEtudiant("sami", null);
        etudiant.setNom("");

        assertThrows(ConstraintViolationException.class, () -> em.flush());
    }

    @Test
    public void compterLesEtudiantsParEnseignant() {
        Enseignant triki = donnees.creerEnseignant("triki");
        donnees.creerEnseignant("autre");
        donnees.creerEtudiant("sami", triki);
        donnees.creerEtudiant("leila", triki);
        donnees.relireDepuisMySQL();

        List<Object[]> lignes = enseignantRepos.compterEtudiantsParEnseignant();

        assertEquals(2, lignes.size());
        assertEquals("Prenom autre", lignes.get(0)[0]);
        assertEquals(0L, lignes.get(0)[1]);
        assertEquals(2L, lignes.get(1)[1]);
    }
}
