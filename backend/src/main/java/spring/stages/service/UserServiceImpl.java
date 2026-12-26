package spring.stages.service;

import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import spring.stages.exception.IntrouvableException;
import spring.stages.exception.RegleMetierException;
import spring.stages.model.Role;
import spring.stages.model.User;
import spring.stages.repository.EnseignantRepository;
import spring.stages.repository.EtudiantRepository;
import spring.stages.repository.RoleRepository;
import spring.stages.repository.UserRepository;

@Service
@Transactional
public class UserServiceImpl implements IUserService {

    // BCrypt cannot hash more than 72 bytes
    private static final int TAILLE_MAX_MOT_DE_PASSE = 72;

    @Autowired
    private UserRepository userRepos;

    @Autowired
    private RoleRepository roleRepos;

    @Autowired
    private EtudiantRepository etudiantRepos;

    @Autowired
    private EnseignantRepository enseignantRepos;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public User creerCompte(String username, String motDePasse, String nomRole) {
        if (estVide(username) || estVide(motDePasse)) {
            throw new RegleMetierException("Le nom d'utilisateur et le mot de passe sont obligatoires");
        }
        if (userRepos.existsById(username)) {
            throw new RegleMetierException("Ce nom d'utilisateur existe déjà");
        }
        Role role = roleRepos.findById(nomRole)
                .orElseThrow(() -> new IntrouvableException("Rôle introuvable"));

        User user = new User();
        user.setUsername(username);
        user.setPassword(crypter(motDePasse));
        user.setActived(true);
        user.getRoles().add(role);
        return user;
    }

    @Override
    public void verifierEmailLibre(String email, String username) {
        if (etudiantRepos.existsByEmailAndUserUsernameNot(email, username)
                || enseignantRepos.existsByEmailAndUserUsernameNot(email, username)) {
            throw new RegleMetierException("Cet email est déjà utilisé");
        }
    }

    @Override
    public void creerRole(String nomRole, String description) {
        if (!roleRepos.existsById(nomRole)) {
            roleRepos.save(new Role(nomRole, description));
        }
    }

    @Override
    public void creerAdmin(String username, String motDePasse) {
        if (!userRepos.existsById(username)) {
            userRepos.save(creerCompte(username, motDePasse, "ADMIN"));
        }
    }

    @Override
    public void changerMotDePasse(User user, String motDePasse) {
        if (!estVide(motDePasse)) {
            user.setPassword(crypter(motDePasse));
        }
    }

    private String crypter(String motDePasse) {
        if (motDePasse.getBytes(StandardCharsets.UTF_8).length > TAILLE_MAX_MOT_DE_PASSE) {
            throw new RegleMetierException("Le mot de passe est trop long");
        }
        return passwordEncoder.encode(motDePasse);
    }

    private boolean estVide(String texte) {
        return texte == null || texte.isBlank();
    }
}
