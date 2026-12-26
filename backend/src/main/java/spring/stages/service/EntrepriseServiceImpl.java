package spring.stages.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import spring.stages.exception.IntrouvableException;
import spring.stages.exception.RegleMetierException;
import spring.stages.model.Entreprise;
import spring.stages.repository.EntrepriseRepository;
import spring.stages.repository.StageRepository;

@Service
@Transactional
public class EntrepriseServiceImpl implements IEntrepriseService {

    private static final int TAILLE_PAGE = 6;

    @Autowired
    private EntrepriseRepository entrepriseRepos;

    @Autowired
    private StageRepository stageRepos;

    @Override
    public Page<Entreprise> chercher(String motCle, int page) {
        PageRequest demande = PageRequest.of(page, TAILLE_PAGE, Sort.by("nom", "id"));
        return entrepriseRepos.findByNomLike("%" + motCle + "%", demande);
    }

    @Override
    public List<Entreprise> listerTous() {
        return entrepriseRepos.findAll(Sort.by("nom", "id"));
    }

    @Override
    public Entreprise trouver(Long id) {
        return entrepriseRepos.findById(id)
                .orElseThrow(() -> new IntrouvableException("Entreprise introuvable"));
    }

    @Override
    public Entreprise ajouter(Entreprise donnees) {
        Entreprise entreprise = new Entreprise();
        copier(donnees, entreprise);
        return entrepriseRepos.save(entreprise);
    }

    @Override
    public Entreprise modifier(Long id, Entreprise donnees) {
        Entreprise entreprise = trouver(id);
        copier(donnees, entreprise);
        return entrepriseRepos.save(entreprise);
    }

    @Override
    public void supprimer(Long id) {
        Entreprise entreprise = trouver(id);
        if (stageRepos.existsByEntrepriseId(id)) {
            throw new RegleMetierException("Cette entreprise a un stage : suppression impossible");
        }
        entrepriseRepos.delete(entreprise);
    }

    private void copier(Entreprise source, Entreprise destination) {
        destination.setNom(source.getNom());
        destination.setAdresse(source.getAdresse());
        destination.setEmail(source.getEmail());
        destination.setTelephone(source.getTelephone());
    }
}
