package spring.stages.service;

import java.util.List;

import org.springframework.data.domain.Page;

import spring.stages.model.Etudiant;

public interface IEtudiantService {

    Page<Etudiant> chercher(String motCle, int page);

    List<Etudiant> listerTous();

    Etudiant trouver(Long id);

    // The role is always ETUDIANT: it is not a parameter, so no form can choose it
    Etudiant ajouter(Etudiant donnees, String username, String motDePasse);

    // An empty password keeps the old one. The username and the role never change.
    Etudiant modifier(Long id, Etudiant donnees, String motDePasse);

    void supprimer(Long id);

    Etudiant affecterEnseignant(Long etudiantId, Long enseignantId);

    List<Etudiant> listerSansStage();

    // Only the students of this teacher
    List<Etudiant> listerPourEnseignant(String username);
}
