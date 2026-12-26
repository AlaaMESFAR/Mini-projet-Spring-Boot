package spring.stages.service;

import spring.stages.model.User;

public interface IUserService {

    User creerCompte(String username, String motDePasse, String nomRole);

    // An email belongs to only one person, student or teacher
    void verifierEmailLibre(String email, String username);

    // These two do nothing if the role or the admin already exists
    void creerRole(String nomRole, String description);

    void creerAdmin(String username, String motDePasse);

    // An empty password keeps the old one
    void changerMotDePasse(User user, String motDePasse);
}
