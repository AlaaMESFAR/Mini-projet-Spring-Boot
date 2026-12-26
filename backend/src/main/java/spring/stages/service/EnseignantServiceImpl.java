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
import spring.stages.model.Enseignant;
import spring.stages.model.User;
import spring.stages.repository.EnseignantRepository;
import spring.stages.repository.EtudiantRepository;

@Service
@Transactional
public class EnseignantServiceImpl implements IEnseignantService {

    private static final int TAILLE_PAGE = 6;

    @Autowired
    private EnseignantRepository enseignantRepos;

    @Autowired
    private EtudiantRepository etudiantRepos;

    @Autowired
    private IUserService userService;

    @Override
    public Page<Enseignant> chercher(String motCle, int page) {
        PageRequest demande = PageRequest.of(page, TAILLE_PAGE, Sort.by("nom", "id"));
        return enseignantRepos.findByNomLike("%" + motCle + "%", demande);
    }

    @Override
    public List<Enseignant> listerTous() {
        return enseignantRepos.findAll(Sort.by("nom", "id"));
    }

    @Override
    public Enseignant trouver(Long id) {
        return enseignantRepos.findById(id)
                .orElseThrow(() -> new IntrouvableException("Enseignant introuvable"));
    }

    @Override
    public Enseignant ajouter(Enseignant donnees, String username, String motDePasse) {
        User user = userService.creerCompte(username, motDePasse, "ENSEIGNANT");
        userService.verifierEmailLibre(donnees.getEmail(), username);
        Enseignant enseignant = new Enseignant(donnees.getNom(), donnees.getPrenom(), donnees.getEmail(), user);
        return enseignantRepos.save(enseignant);
    }

    @Override
    public Enseignant modifier(Long id, Enseignant donnees, String motDePasse) {
        Enseignant enseignant = trouver(id);
        userService.verifierEmailLibre(donnees.getEmail(), enseignant.getUser().getUsername());
        enseignant.setNom(donnees.getNom());
        enseignant.setPrenom(donnees.getPrenom());
        enseignant.setEmail(donnees.getEmail());
        userService.changerMotDePasse(enseignant.getUser(), motDePasse);
        return enseignantRepos.save(enseignant);
    }

    @Override
    public void supprimer(Long id) {
        Enseignant enseignant = trouver(id);
        if (etudiantRepos.existsByEnseignantId(id)) {
            throw new RegleMetierException("Cet enseignant encadre des étudiants : suppression impossible");
        }
        enseignantRepos.delete(enseignant);
    }
}
