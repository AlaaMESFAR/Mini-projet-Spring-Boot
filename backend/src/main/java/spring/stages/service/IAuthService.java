package spring.stages.service;

import spring.stages.model.User;

public interface IAuthService {

    // Refused with an AuthenticationException if the login is wrong or the account disabled
    User verifierLogin(String username, String motDePasse);

    String creerToken(User user);
}
