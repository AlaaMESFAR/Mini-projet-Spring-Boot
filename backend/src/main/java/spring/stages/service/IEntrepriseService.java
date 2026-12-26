package spring.stages.service;

import java.util.List;

import org.springframework.data.domain.Page;

import spring.stages.model.Entreprise;

public interface IEntrepriseService {

    Page<Entreprise> chercher(String motCle, int page);

    List<Entreprise> listerTous();

    Entreprise trouver(Long id);

    Entreprise ajouter(Entreprise donnees);

    Entreprise modifier(Long id, Entreprise donnees);

    void supprimer(Long id);
}
