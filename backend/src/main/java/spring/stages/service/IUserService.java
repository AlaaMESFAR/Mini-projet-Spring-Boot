package spring.stages.service;

import spring.stages.model.User;

public interface IUserService {

    User creerCompte(String username, String motDePasse, String nomRole);

    // An empty password keeps the old one
    void changerMotDePasse(User user, String motDePasse);
}
