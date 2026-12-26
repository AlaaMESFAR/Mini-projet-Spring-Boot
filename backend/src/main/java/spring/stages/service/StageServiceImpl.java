package spring.stages.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import spring.stages.exception.AccesInterditException;
import spring.stages.exception.IntrouvableException;
import spring.stages.exception.RegleMetierException;
import spring.stages.model.Enseignant;
import spring.stages.model.Entreprise;
import spring.stages.model.Etape;
import spring.stages.model.Etudiant;
import spring.stages.model.Stage;
import spring.stages.repository.StageRepository;

@Service
@Transactional
public class StageServiceImpl implements IStageService {

    private static final String[] ETAPES = { "Démarrage", "Analyse", "Réalisation", "Rapport" };

    @Autowired
    private StageRepository stageRepos;

    @Autowired
    private IEtudiantService etudiantService;

    @Autowired
    private IEntrepriseService entrepriseService;

    @Override
    public Page<Stage> chercher(String motCle, int page) {
        String filtre = "%" + motCle + "%";
        PageRequest demande = Pagination.creer(page, stageRepos.countBySujetLike(filtre), "sujet");
        return stageRepos.findBySujetLike(filtre, demande);
    }

    @Override
    public List<Stage> listerTous() {
        return stageRepos.findAll(Sort.by("sujet", "id"));
    }

    @Override
    public Stage trouver(Long id) {
        return stageRepos.findById(id)
                .orElseThrow(() -> new IntrouvableException("Stage introuvable"));
    }

    @Override
    public Stage ajouter(Stage donnees, Long etudiantId, Long entrepriseId) {
        verifierChoix(etudiantId, "Choisissez un étudiant");
        verifierChoix(entrepriseId, "Choisissez une entreprise");
        verifierDates(donnees);
        Etudiant etudiant = etudiantService.trouver(etudiantId);
        if (stageRepos.existsByEtudiantId(etudiantId)) {
            throw new RegleMetierException("Cet étudiant a déjà un stage");
        }
        Entreprise entreprise = entrepriseService.trouver(entrepriseId);

        Stage stage = new Stage(donnees.getSujet(), donnees.getDateDebut(), donnees.getDateFin(),
                etudiant, entreprise);
        for (String libelle : ETAPES) {
            stage.getEtapes().add(new Etape(libelle, stage));
        }
        etudiant.setStage(stage);
        return stageRepos.save(stage);
    }

    @Override
    public Stage modifier(Long id, Stage donnees, Long entrepriseId) {
        verifierChoix(entrepriseId, "Choisissez une entreprise");
        verifierDates(donnees);
        Stage stage = trouver(id);
        stage.setSujet(donnees.getSujet());
        stage.setDateDebut(donnees.getDateDebut());
        stage.setDateFin(donnees.getDateFin());
        stage.setEntreprise(entrepriseService.trouver(entrepriseId));
        return stageRepos.save(stage);
    }

    @Override
    public void supprimer(Long id) {
        Stage stage = trouver(id);
        // The student must forget the stage first, or Hibernate refuses the deletion
        stage.getEtudiant().setStage(null);
        stageRepos.delete(stage);
    }

    @Override
    public Stage trouverPourEnseignant(Long id, String username) {
        Stage stage = trouver(id);
        Enseignant enseignant = stage.getEtudiant().getEnseignant();
        if (enseignant == null || !enseignant.getUser().getUsername().equals(username)) {
            throw new AccesInterditException("Ce stage n'est pas celui d'un de vos étudiants");
        }
        return stage;
    }

    @Override
    public Stage trouverPourEtudiant(String username) {
        return stageRepos.findByEtudiantUserUsername(username)
                .orElseThrow(() -> new IntrouvableException("Vous n'avez pas encore de stage"));
    }

    private void verifierChoix(Long id, String message) {
        if (id == null) {
            throw new RegleMetierException(message);
        }
    }

    private void verifierDates(Stage donnees) {
        if (donnees.getDateFin().before(donnees.getDateDebut())) {
            throw new RegleMetierException("La date de fin est avant la date de début");
        }
    }
}
