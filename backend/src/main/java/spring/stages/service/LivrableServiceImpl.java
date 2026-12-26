package spring.stages.service;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import spring.stages.model.Livrable;
import spring.stages.model.Stage;
import spring.stages.repository.LivrableRepository;

@Service
@Transactional
public class LivrableServiceImpl implements ILivrableService {

    @Autowired
    private LivrableRepository livrableRepos;

    @Autowired
    private IStageService stageService;

    @Override
    public List<Livrable> listerPourEtudiant(String username) {
        Stage stage = stageService.trouverPourEtudiant(username);
        return livrableRepos.findByStageIdOrderById(stage.getId());
    }

    @Override
    public List<Livrable> listerPourEnseignant(Long stageId, String username) {
        Stage stage = stageService.trouverPourEnseignant(stageId, username);
        return livrableRepos.findByStageIdOrderById(stage.getId());
    }

    @Override
    public Livrable ajouter(Livrable donnees, String username) {
        Stage stage = stageService.trouverPourEtudiant(username);
        Livrable livrable = new Livrable(donnees.getTitre(), donnees.getDescription(),
                donnees.getLien(), new Date(), stage);
        stage.getLivrables().add(livrable);
        return livrableRepos.save(livrable);
    }
}
