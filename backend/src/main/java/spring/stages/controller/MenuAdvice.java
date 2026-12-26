package spring.stages.controller;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpServletRequest;

// Gives the user's role to every page, so that layout.html can choose the menu
@ControllerAdvice
public class MenuAdvice {

    private static final String[] ROLES = { "ADMIN", "ENSEIGNANT", "ETUDIANT" };

    @ModelAttribute("role")
    public String ajouterRole(HttpServletRequest request) {
        for (String role : ROLES) {
            if (request.isUserInRole(role)) {
                return role;
            }
        }
        return "";
    }
}
