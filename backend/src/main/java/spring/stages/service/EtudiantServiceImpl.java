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
import spring.stages.model.Etudiant;
import spring.stages.model.User;
import spring.stages.repository.EtudiantRepository;
import spring.stages.repository.StageRepository;

@Service
@Transactional
public class EtudiantServiceImpl implements IEtudiantService {

    @Autowired
    private EtudiantRepository etudiantRepos;

    @Autowired
    private StageRepository stageRepos;

    @Autowired
    private IUserService userService;

    @Autowired
    private IEnseignantService enseignantService;

    @Override
    public Page<Etudiant> chercher(String motCle, int page) {
        String filtre = "%" + motCle + "%";
        PageRequest demande = Pagination.creer(page, etudiantRepos.countByNomLike(filtre), "nom");
        return etudiantRepos.findByNomLike(filtre, demande);
    }

    @Override
    public List<Etudiant> listerTous() {
        return etudiantRepos.findAll(Sort.by("nom", "id"));
    }

    @Override
    public Etudiant trouver(Long id) {
        return etudiantRepos.findById(id)
                .orElseThrow(() -> new IntrouvableException("Étudiant introuvable"));
    }

    @Override
    public Etudiant ajouter(Etudiant donnees, String username, String motDePasse) {
        User user = userService.creerCompte(username, motDePasse, "ETUDIANT");
        userService.verifierEmailLibre(donnees.getEmail(), username);
        Etudiant etudiant = new Etudiant(donnees.getNom(), donnees.getPrenom(), donnees.getEmail(), user);
        return etudiantRepos.save(etudiant);
    }

    @Override
    public Etudiant modifier(Long id, Etudiant donnees, String motDePasse) {
        Etudiant etudiant = trouver(id);
        userService.verifierEmailLibre(donnees.getEmail(), etudiant.getUser().getUsername());
        etudiant.setNom(donnees.getNom());
        etudiant.setPrenom(donnees.getPrenom());
        etudiant.setEmail(donnees.getEmail());
        userService.changerMotDePasse(etudiant.getUser(), motDePasse);
        return etudiantRepos.save(etudiant);
    }

    @Override
    public void supprimer(Long id) {
        Etudiant etudiant = trouver(id);
        if (stageRepos.existsByEtudiantId(id)) {
            throw new RegleMetierException("Cet étudiant a un stage : suppression impossible");
        }
        etudiantRepos.delete(etudiant);
    }

    @Override
    public Etudiant affecterEnseignant(Long etudiantId, Long enseignantId) {
        Etudiant etudiant = trouver(etudiantId);
        etudiant.setEnseignant(enseignantService.trouver(enseignantId));
        return etudiantRepos.save(etudiant);
    }

    @Override
    public List<Etudiant> listerSansStage() {
        return etudiantRepos.trouverSansStage();
    }

    @Override
    public List<Etudiant> listerPourEnseignant(String username) {
        return etudiantRepos.findByEnseignantUserUsername(username);
    }
}
