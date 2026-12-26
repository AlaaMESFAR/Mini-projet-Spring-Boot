package spring.stages;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import spring.stages.service.IUserService;

// Runs at each start: creates the roles and the first admin if they are missing
@Component
public class DonneesInitiales implements CommandLineRunner {

    @Autowired
    private IUserService userService;

    @Value("${ADMIN_PASSWORD}")
    private String motDePasseAdmin;

    @Override
    public void run(String... args) {
        userService.creerRole("ADMIN", "Administrateur pédagogique");
        userService.creerRole("ENSEIGNANT", "Enseignant encadrant");
        userService.creerRole("ETUDIANT", "Étudiant stagiaire");
        userService.creerAdmin("admin", motDePasseAdmin);
    }
}
