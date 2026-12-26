package spring.stages.service;

import java.util.List;

import org.springframework.data.domain.Page;

import spring.stages.model.Enseignant;

public interface IEnseignantService {

    Page<Enseignant> chercher(String motCle, int page);

    List<Enseignant> listerTous();

    Enseignant trouver(Long id);

    // The role is always ENSEIGNANT: it is not a parameter, so no form can choose it
    Enseignant ajouter(Enseignant donnees, String username, String motDePasse);

    // An empty password keeps the old one. The username and the role never change.
    Enseignant modifier(Long id, Enseignant donnees, String motDePasse);

    void supprimer(Long id);
}
