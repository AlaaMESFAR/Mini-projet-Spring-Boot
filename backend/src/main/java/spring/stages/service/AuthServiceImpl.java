package spring.stages.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import spring.stages.exception.IntrouvableException;
import spring.stages.model.Role;
import spring.stages.model.User;
import spring.stages.repository.UserRepository;
import spring.stages.security.JwtUtil;

@Service
@Transactional
public class AuthServiceImpl implements IAuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepos;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public User verifierLogin(String username, String motDePasse) {
        // The same check as the login page: password and "actived"
        Authentication resultat = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(username, motDePasse));
        // getName: the exact saved name, because MySQL also accepts "ADMIN" for "admin"
        return userRepos.findById(resultat.getName())
                .orElseThrow(() -> new IntrouvableException("Utilisateur introuvable"));
    }

    @Override
    public String creerToken(User user) {
        List<String> roles = new ArrayList<>();
        for (Role role : user.getRoles()) {
            roles.add(role.getRole());
        }
        return jwtUtil.generateToken(user.getUsername(), roles);
    }
}
