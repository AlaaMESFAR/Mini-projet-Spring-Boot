package spring.stages.service;

import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import spring.stages.model.Enseignant;
import spring.stages.model.Entreprise;
import spring.stages.model.Etape;
import spring.stages.model.Etudiant;
import spring.stages.model.Role;
import spring.stages.model.Stage;
import spring.stages.repository.RoleRepository;

// Shared data: teacher "triki" follows student "sami", teacher "autre" follows student "leila".
// @Transactional here cancels everything after each test.
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public abstract class ServiceTest {

    @PersistenceContext
    protected EntityManager em;

    @Autowired
    protected RoleRepository roleRepos;

    @Autowired
    protected IEtudiantService etudiantService;

    @Autowired
    protected IEnseignantService enseignantService;

    @Autowired
    protected IEntrepriseService entrepriseService;

    @Autowired
    protected IStageService stageService;

    @Autowired
    protected IEtapeService etapeService;

    protected Enseignant triki;
    protected Etudiant sami;
    protected Entreprise entreprise;
    protected Stage stageSami;
    protected Stage stageLeila;

    @BeforeEach
    public void preparerDonnees() {
        roleRepos.save(new Role("ENSEIGNANT", "Enseignant encadrant"));
        roleRepos.save(new Role("ETUDIANT", "Étudiant stagiaire"));

        triki = creerEnseignant("triki");
        Enseignant autre = creerEnseignant("autre");
        sami = creerEtudiant("sami", triki);
        Etudiant leila = creerEtudiant("leila", autre);
        entreprise = entrepriseService.ajouter(new Entreprise("Sofrecom", "Tunis", "contact@test.tn", ""));

        stageSami = stageService.ajouter(nouveauStage(), sami.getId(), entreprise.getId());
        stageLeila = stageService.ajouter(nouveauStage(), leila.getId(), entreprise.getId());
    }

    protected Enseignant creerEnseignant(String nom) {
        Enseignant donnees = new Enseignant(nom, "Prenom", nom + "@test.tn", null);
        return enseignantService.ajouter(donnees, nom, "secret");
    }

    protected Etudiant creerEtudiant(String nom, Enseignant enseignant) {
        Etudiant donnees = new Etudiant(nom, "Prenom", nom + "@test.tn", null);
        Etudiant etudiant = etudiantService.ajouter(donnees, nom, "secret");
        return etudiantService.affecterEnseignant(etudiant.getId(), enseignant.getId());
    }

    protected Stage nouveauStage() {
        return new Stage("Application web", new Date(), new Date(), null, null);
    }

    protected List<Etape> etapesDeSami() {
        return etapeService.listerPourEtudiant("sami");
    }

    // Empties the JPA memory, so the next read really comes from MySQL
    protected void relireDepuisMySQL() {
        em.flush();
        em.clear();
    }

    protected long compter(String entite) {
        return em.createQuery("select count(e) from " + entite + " e", Long.class).getSingleResult();
    }
}
