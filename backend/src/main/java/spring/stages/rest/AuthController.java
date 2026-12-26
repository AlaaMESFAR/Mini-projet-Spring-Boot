package spring.stages.rest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import spring.stages.dto.LoginDTO;
import spring.stages.dto.TokenDTO;
import spring.stages.model.User;
import spring.stages.service.IAuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private IAuthService authService;

    @PostMapping("/login")
    public TokenDTO login(@Valid @RequestBody LoginDTO login) {
        User user = authService.verifierLogin(login.getUsername(), login.getPassword());
        String token = authService.creerToken(user);
        // Each account has exactly one role
        String role = user.getRoles().iterator().next().getRole();
        return new TokenDTO(token, user.getUsername(), role);
    }
}
