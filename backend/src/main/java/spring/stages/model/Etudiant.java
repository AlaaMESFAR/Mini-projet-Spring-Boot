package spring.stages.model;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;

@Entity
public class Etudiant extends Personne {

    // Empty until the admin assigns a teacher
    @ManyToOne
    private Enseignant enseignant;

    // Set this to null before deleting the stage, or Hibernate refuses the deletion
    @OneToOne(mappedBy = "etudiant")
    private Stage stage;

    public Etudiant() {
    }

    public Etudiant(String nom, String prenom, String email, User user) {
        super(nom, prenom, email, user);
    }

    public Enseignant getEnseignant() {
        return enseignant;
    }

    public void setEnseignant(Enseignant enseignant) {
        this.enseignant = enseignant;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }
}
