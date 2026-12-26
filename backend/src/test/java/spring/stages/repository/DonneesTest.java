package spring.stages.repository;

import java.util.Date;

import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import spring.stages.model.Enseignant;
import spring.stages.model.Entreprise;
import spring.stages.model.Etape;
import spring.stages.model.Etudiant;
import spring.stages.model.Livrable;
import spring.stages.model.Observation;
import spring.stages.model.Reunion;
import spring.stages.model.Stage;
import spring.stages.model.User;

// Saves small examples in the database, shared by the repository tests
public class DonneesTest {

    private final TestEntityManager em;

    public DonneesTest(TestEntityManager em) {
        this.em = em;
    }

    public Enseignant creerEnseignant(String nom) {
        return em.persist(new Enseignant(nom, "Prenom", nom + "@test.tn", creerCompte(nom)));
    }

    public Etudiant creerEtudiant(String nom, Enseignant enseignant) {
        Etudiant etudiant = new Etudiant(nom, "Prenom", nom + "@test.tn", creerCompte(nom));
        etudiant.setEnseignant(enseignant);
        return em.persist(etudiant);
    }

    public Entreprise creerEntreprise(String nom) {
        return em.persist(new Entreprise(nom, "Sfax", "contact@test.tn", "74000000"));
    }

    // The stage has two steps, one meeting, one observation and one deliverable
    public Stage creerStage(Etudiant etudiant, Entreprise entreprise, boolean etapesValidees) {
        Stage stage = new Stage("Application web", new Date(), new Date(), etudiant, entreprise);
        stage.getEtapes().add(creerEtape("Analyse", stage, true));
        stage.getEtapes().add(creerEtape("Rapport", stage, etapesValidees));
        stage.getReunions().add(new Reunion(new Date(), "Suivi", "", stage));
        stage.getObservations().add(new Observation(new Date(), "Bon travail", "", stage));
        stage.getLivrables().add(new Livrable("Rapport", "", "https://test.tn/r", new Date(), stage));
        return em.persist(stage);
    }

    // Empties the JPA memory, so the next read really comes from MySQL
    public void relireDepuisMySQL() {
        em.flush();
        em.clear();
    }

    private User creerCompte(String username) {
        User user = new User();
        user.setUsername(username);
        user.setPassword("secret");
        user.setActived(true);
        return user;
    }

    private Etape creerEtape(String libelle, Stage stage, boolean validee) {
        Etape etape = new Etape(libelle, stage);
        etape.setValidee(validee);
        return etape;
    }
}
