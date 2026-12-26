package spring.stages.model;

import jakarta.persistence.Entity;

@Entity
public class Enseignant extends Personne {

    public Enseignant() {
    }

    public Enseignant(String nom, String prenom, String email, User user) {
        super(nom, prenom, email, user);
    }
}
