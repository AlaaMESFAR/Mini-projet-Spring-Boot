package spring.stages.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import spring.stages.exception.AccesInterditException;
import spring.stages.exception.IntrouvableException;
import spring.stages.exception.RegleMetierException;
import spring.stages.model.Etape;
import spring.stages.model.Stage;
import spring.stages.repository.EtapeRepository;

@Service
@Transactional
public class EtapeServiceImpl implements IEtapeService {

    @Autowired
    private EtapeRepository etapeRepos;

    @Autowired
    private IStageService stageService;

    @Override
    public List<Etape> listerPourEtudiant(String username) {
        Stage stage = stageService.trouverPourEtudiant(username);
        return etapeRepos.findByStageIdOrderById(stage.getId());
    }

    @Override
    public List<Etape> listerPourEnseignant(Long stageId, String username) {
        Stage stage = stageService.trouverPourEnseignant(stageId, username);
        return etapeRepos.findByStageIdOrderById(stage.getId());
    }

    @Override
    public Etape trouverModifiable(Long id, String username) {
        Etape etape = trouver(id);
        Stage monStage = stageService.trouverPourEtudiant(username);
        if (!etape.getStage().getId().equals(monStage.getId())) {
            throw new AccesInterditException("Cette étape n'est pas dans votre stage");
        }
        verifierNonValidee(etape);
        return etape;
    }

    @Override
    public Etape declarerAvancement(Long id, int pourcentage, String commentaire, String username) {
        Etape etape = trouverModifiable(id, username);
        if (pourcentage < 0 || pourcentage > 100) {
            throw new RegleMetierException("Le pourcentage doit être entre 0 et 100");
        }
        etape.setPourcentage(pourcentage);
        etape.setCommentaire(commentaire);
        return etapeRepos.save(etape);
    }

    @Override
    public Etape valider(Long id, String username) {
        Etape etape = trouver(id);
        stageService.trouverPourEnseignant(etape.getStage().getId(), username);
        verifierNonValidee(etape);
        if (etape.getPourcentage() != 100) {
            throw new RegleMetierException("L'étape doit être à 100 % pour être validée");
        }
        etape.setValidee(true);
        return etapeRepos.save(etape);
    }

    private Etape trouver(Long id) {
        return etapeRepos.findById(id)
                .orElseThrow(() -> new IntrouvableException("Étape introuvable"));
    }

    private void verifierNonValidee(Etape etape) {
        if (etape.isValidee()) {
            throw new RegleMetierException("Cette étape est déjà validée");
        }
    }
}
